package com.catering.asparagus.app.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.usecases.GetAccountActionsUseCase
import com.catering.asparagus.app.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val getAccountActionsUseCase: GetAccountActionsUseCase
) : ViewModel() {

    var balanceKopiykas by mutableStateOf(0L)
        private set
    var transactions by mutableStateOf<List<Transaction>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isLoadingMore by mutableStateOf(false)
        private set
    var hasMore by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<UiText?>(null)
        private set

    private var currentPage = 1
    private val perPage = 20
    private var initialLoaded = false

    fun loadInitial() {
        if (initialLoaded || isLoading) return
        initialLoaded = true
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            refreshBalance()
            loadPage(page = 1, reset = true)
            isLoading = false
        }
    }

    fun loadNextPage() {
        if (!hasMore || isLoadingMore || isLoading) return
        isLoadingMore = true
        errorMessage = null
        viewModelScope.launch {
            loadPage(page = currentPage + 1, reset = false)
            isLoadingMore = false
        }
    }

    private suspend fun refreshBalance() {
        getParentsBalanceUseCase()
            .onSuccess { response ->
                val bal = response.data?.balance ?: return@onSuccess
                balanceKopiykas = bal.toLong()
            }
            .onFailure { error ->
                errorMessage = error.toUiText()
            }
    }

    private suspend fun loadPage(page: Int, reset: Boolean) {
        getAccountActionsUseCase(page, perPage)
            .onSuccess { response ->
                val pageData = response.data ?: return@onSuccess
                val mapped = pageData.items.map { item ->
                    Transaction(
                        description = item.description,
                        rawDateTime = item.datetime,
                        date = item.datetime.toLocalDateTimeOrNull(),
                        amountKop = item.amount.toLong()
                    )
                }.sortedByDescending { it.date ?: LocalDateTime.MIN }

                transactions = if (reset) mapped else transactions + mapped
                currentPage = pageData.pagination.page
                hasMore = pageData.pagination.hasMore
            }
            .onFailure { error ->
                errorMessage = error.toUiText()
            }
    }
}

private fun String.toLocalDateTimeOrNull(): LocalDateTime? {
    return runCatching {
        LocalDateTime.parse(this, TRANSACTION_HISTORY_DATETIME_FORMATTER)
    }.getOrNull()
}

private val TRANSACTION_HISTORY_DATETIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
