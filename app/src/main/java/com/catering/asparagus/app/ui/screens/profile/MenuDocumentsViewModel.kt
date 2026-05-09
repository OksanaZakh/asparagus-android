package com.catering.asparagus.app.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.MenuDocumentItem
import com.catering.asparagus.app.domain.usecases.GetMenuDocumentsUseCase
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuDocumentsViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val getMenuDocumentsUseCase: GetMenuDocumentsUseCase
) : ViewModel() {

    var documents by mutableStateOf<List<MenuDocumentItem>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isLoadingMore by mutableStateOf(false)
        private set
    var hasMore by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<UiText?>(null)
        private set

    private var schoolId: Int? = null
    private var currentPage = 1
    private val perPage = 20
    private var initialLoaded = false

    fun loadInitial() {
        if (initialLoaded || isLoading) return
        initialLoaded = true
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            val resolvedSchoolId = resolveSchoolId()
            if (resolvedSchoolId != null) {
                loadPage(schoolId = resolvedSchoolId, page = 1, reset = true)
            }
            isLoading = false
        }
    }

    fun loadNextPage() {
        val currentSchoolId = schoolId ?: return
        if (!hasMore || isLoadingMore || isLoading) return
        isLoadingMore = true
        errorMessage = null

        viewModelScope.launch {
            loadPage(schoolId = currentSchoolId, page = currentPage + 1, reset = false)
            isLoadingMore = false
        }
    }

    private suspend fun resolveSchoolId(): Int? {
        schoolId?.let { return it }
        getProfileUseCase()
            .onSuccess { response ->
                schoolId = response.data?.schoolId
            }
            .onFailure { error ->
                errorMessage = error.toUiText()
            }
        return schoolId
    }

    private suspend fun loadPage(schoolId: Int, page: Int, reset: Boolean) {
        getMenuDocumentsUseCase(schoolId = schoolId, page = page, perPage = perPage)
            .onSuccess { response ->
                val pageData = response.data ?: return@onSuccess
                val loadedItems = pageData.items
                documents = if (reset) loadedItems else documents + loadedItems
                currentPage = pageData.pagination.page
                hasMore = pageData.pagination.hasMore
            }
            .onFailure { error ->
                errorMessage = error.toUiText()
            }
    }
}
