package com.catering.asparagus.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.OrderRequest
import com.catering.asparagus.domain.models.OrderRequestItem
import com.catering.asparagus.domain.models.SchoolOrderItem
import com.catering.asparagus.domain.usecases.CreateOrderUseCase
import com.catering.asparagus.domain.usecases.CreateSchoolOrderUseCase
import com.catering.asparagus.domain.usecases.GetParentsBalanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val isLoading: Boolean = false,
    val balance: Double = 0.0,
    val errorMessage: String? = null,
    val orderSuccess: Boolean = false
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val createOrderUseCase: CreateOrderUseCase,
    private val createSchoolOrderUseCase: CreateSchoolOrderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    fun loadBalance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            getParentsBalanceUseCase()
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        balance = response.data.balance / 100.0
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun placeOrder(cartEntries: List<CartEntry>, isAdmin: Boolean, onOrderSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            if (isAdmin) {
                val schoolOrderItems = cartEntries
                    .flatMap { it.menuPointIds }
                    .groupingBy { it }
                    .eachCount()
                    .map { (menuPointId, count) ->
                        SchoolOrderItem(menuPointId = menuPointId, count = count)
                    }
                val result = createSchoolOrderUseCase(schoolOrderItems)
                if (result.isFailure) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to place order"
                    )
                    return@launch
                }
                _uiState.value = _uiState.value.copy(isLoading = false, orderSuccess = true)
                onOrderSuccess()
                return@launch
            }

            // Parent flow: unchanged
            val entriesByEater = cartEntries.groupBy { it.eaterId }
            var hasError = false
            for ((eaterId, entries) in entriesByEater) {
                val menuPointIds = entries.flatMap { it.menuPointIds }
                val request = OrderRequest(
                    eaterId = eaterId,
                    items = menuPointIds.map { OrderRequestItem(menuPointId = it) }
                )
                val result = createOrderUseCase(request)
                if (result.isFailure) {
                    hasError = true
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to place order"
                    )
                    break
                }
            }
            if (!hasError) {
                _uiState.value = _uiState.value.copy(isLoading = false, orderSuccess = true)
                onOrderSuccess()
            }
        }
    }
    
    fun resetSuccessState() {
        _uiState.value = _uiState.value.copy(orderSuccess = false)
    }
}
