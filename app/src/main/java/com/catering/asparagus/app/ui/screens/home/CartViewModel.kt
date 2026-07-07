package com.catering.asparagus.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.OrderRequest
import com.catering.asparagus.app.domain.models.OrderRequestItem
import com.catering.asparagus.app.domain.models.SchoolOrderItem
import com.catering.asparagus.app.domain.usecases.CreateOrderUseCase
import com.catering.asparagus.app.domain.usecases.CreateSchoolOrderUseCase
import com.catering.asparagus.app.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.app.ui.util.MenuLocaleFormatter
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val isLoading: Boolean = false,
    val balanceKopiykas: Long = 0L,
    val errorMessage: UiText? = null,
    val orderSuccess: Boolean = false
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val menuLocaleFormatter: MenuLocaleFormatter,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val createOrderUseCase: CreateOrderUseCase,
    private val createSchoolOrderUseCase: CreateSchoolOrderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    val cartEntries: StateFlow<List<CartEntry>> = cartRepository.entries

    fun clearCart() = cartRepository.clear()

    fun removeCartEntry(lineId: String) = cartRepository.remove(lineId)

    fun formatCartDateLine(date: LocalDate): String = menuLocaleFormatter.formatCartDateLine(date)

    fun loadBalance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            getParentsBalanceUseCase()
                .onSuccess { response ->
                    val bal = response.data?.balance
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        balanceKopiykas = bal?.toLong() ?: _uiState.value.balanceKopiykas
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.toUiText()
                    )
                }
        }
    }

    fun placeOrder(isAdmin: Boolean, onOrderSuccess: () -> Unit) {
        val cartEntries = cartRepository.snapshot()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            if (isAdmin) {
                for (entry in cartEntries) {
                    val schoolOrderItems = entry.schoolOrderItems
                        ?: entry.menuPointIds
                            .groupingBy { it }
                            .eachCount()
                            .map { (menuPointId, count) ->
                                SchoolOrderItem(menuPointId = menuPointId, count = count)
                            }
                    val result = createSchoolOrderUseCase(schoolOrderItems)
                    if (result.isFailure) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.toUiText()
                                ?: UiText.StringResource(R.string.error_unknown)
                        )
                        return@launch
                    }
                }
                _uiState.value = _uiState.value.copy(isLoading = false, orderSuccess = true)
                cartRepository.clear()
                onOrderSuccess()
                return@launch
            }

            for (entry in cartEntries) {
                val request = OrderRequest(
                    eaterId = entry.eaterId,
                    items = entry.menuPointIds.map { OrderRequestItem(menuPointId = it) }
                )
                val result = createOrderUseCase(request)
                if (result.isFailure) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.toUiText()
                            ?: UiText.StringResource(R.string.error_unknown)
                    )
                    return@launch
                }
            }
            _uiState.value = _uiState.value.copy(isLoading = false, orderSuccess = true)
            cartRepository.clear()
            onOrderSuccess()
        }
    }
    
    fun resetSuccessState() {
        _uiState.value = _uiState.value.copy(orderSuccess = false)
    }
}
