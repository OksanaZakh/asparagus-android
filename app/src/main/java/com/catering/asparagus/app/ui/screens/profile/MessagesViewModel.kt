package com.catering.asparagus.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.NotificationItem
import com.catering.asparagus.app.domain.usecases.GetNotificationsUseCase
import com.catering.asparagus.app.domain.usecases.MarkNotificationsReadUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationsReadUseCase: MarkNotificationsReadUseCase
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _selected = MutableStateFlow<NotificationItem?>(null)
    val selectedNotification: StateFlow<NotificationItem?> = _selected.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isMarkingAllRead = MutableStateFlow(false)
    val isMarkingAllRead: StateFlow<Boolean> = _isMarkingAllRead.asStateFlow()

    private val _listError = MutableStateFlow<UiText?>(null)
    val listError: StateFlow<UiText?> = _listError.asStateFlow()

    private val _markAllError = MutableStateFlow<UiText?>(null)
    val markAllError: StateFlow<UiText?> = _markAllError.asStateFlow()

    fun loadNotifications() {
        viewModelScope.launch {
            _isLoading.value = true
            _listError.value = null
            val merged = mutableListOf<NotificationItem>()
            var page = 1
            val perPage = 50
            var loadError: Throwable? = null
            while (page <= 40) {
                val result = getNotificationsUseCase(page, perPage)
                val response = result.getOrNull()
                if (response == null) {
                    loadError = result.exceptionOrNull()
                    break
                }
                val data = response.data ?: break
                merged.addAll(data.items)
                if (!data.pagination.hasMore) break
                page++
            }
            _notifications.value = merged
            _listError.value =
                if (merged.isEmpty() && loadError != null) loadError.toUiText() else null
            _isLoading.value = false
        }
    }

    fun openNotification(item: NotificationItem) {
        _selected.value = item
        viewModelScope.launch {
            markNotificationsReadUseCase(listOf(item.id))
                .onSuccess {
                    _notifications.update { list ->
                        list.map { n -> if (n.id == item.id) n.copy(read = true) else n }
                    }
                    _selected.update { current ->
                        current?.takeIf { it.id == item.id }?.copy(read = true) ?: current
                    }
                }
        }
    }

    fun closeDetail() {
        _selected.value = null
    }

    fun markAllAsRead() {
        val unreadIds = _notifications.value.filter { !it.read }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            _isMarkingAllRead.value = true
            _markAllError.value = null
            markNotificationsReadUseCase(unreadIds)
                .onSuccess {
                    _notifications.update { list -> list.map { it.copy(read = true) } }
                }
                .onFailure { e ->
                    _markAllError.value = e.toUiText()
                }
            _isMarkingAllRead.value = false
        }
    }

    fun clearMarkAllError() {
        _markAllError.value = null
    }

    fun clearListError() {
        _listError.value = null
    }
}
