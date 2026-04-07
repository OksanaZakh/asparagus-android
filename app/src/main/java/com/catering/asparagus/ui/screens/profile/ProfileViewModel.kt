package com.catering.asparagus.ui.screens.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.catering.asparagus.R
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.LiqPayInitRequest
import com.catering.asparagus.domain.models.isInstitutionStaffEater
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.repository.AsparagusRepository
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetLiqPayPaymentStatusUseCase
import com.catering.asparagus.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.domain.usecases.GetProfileUseCase
import com.catering.asparagus.domain.usecases.InitLiqPayPaymentUseCase
import com.catering.asparagus.domain.usecases.LogoutUseCase
import com.catering.asparagus.domain.usecases.UnregisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Locale
import javax.inject.Inject

data class LiqPayCheckoutUi(
    val paymentId: Int,
    val checkoutUrl: String,
    val data: String,
    val signature: String
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val initLiqPayPaymentUseCase: InitLiqPayPaymentUseCase,
    private val getLiqPayPaymentStatusUseCase: GetLiqPayPaymentStatusUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val unregisterUseCase: UnregisterUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balanceUah by mutableStateOf(0.0)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isLogoutLoading by mutableStateOf(false)
    var isUnregisterLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var unreadMessagesCount by mutableStateOf(2)

    var showTopUpAmountDialog by mutableStateOf(false)
    var topUpAmountInput by mutableStateOf("")
    var topUpAmountError by mutableStateOf<String?>(null)
    var isLiqPayInitLoading by mutableStateOf(false)
    var liqPayCheckout by mutableStateOf<LiqPayCheckoutUi?>(null)
    var liqPayInfoMessage by mutableStateOf<String?>(null)

    val liqPayResultUrlPrefix: String
        get() = context.getString(R.string.profile_liqpay_result_url_prefix)

    val isAdmin: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "admin"

    val isInstitutionStaff: Boolean
        get() = eaters.any { it.isInstitutionStaffEater(groups) }

    private val isParent: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "parent"

    val transactions: List<Transaction>
        get() = listOf(
            Transaction(
                titleResId = R.string.profile_balance_top_up,
                date = LocalDateTime.of(2026, 1, 21, 14, 46),
                amount = 500.0
            ),
            Transaction(
                titleResId = R.string.profile_order_payment,
                date = LocalDateTime.of(2026, 1, 24, 14, 46),
                amount = -120.0
            )
        )

    fun loadProfile() {
        viewModelScope.launch {
            if (isLoading) return@launch
            isLoading = true
            errorMessage = null

            getProfileUseCase()
                .onSuccess { response ->
                    userProfile = response.data

                    launch {
                        getEaterGroupsUseCase()
                            .onSuccess { groupsResponse -> groups = groupsResponse.data }
                            .onFailure { error -> errorMessage = error.message }
                        getEatersListUseCase()
                            .onSuccess { eatersResponse -> eaters = eatersResponse.data }
                            .onFailure { error -> errorMessage = error.message }
                    }
                    if (isParent) {
                        launch {
                            refreshBalance()
                        }
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            isLoading = false
        }
    }

    fun onTopUpBalanceClick() {
        if (!isParent) return
        topUpAmountInput = ""
        topUpAmountError = null
        showTopUpAmountDialog = true
    }

    fun dismissTopUpAmountDialog() {
        showTopUpAmountDialog = false
    }

    fun confirmTopUpAmount() {
        val normalized = topUpAmountInput.trim().replace(',', '.')
        val amount = normalized.toDoubleOrNull()
        if (amount == null || amount < 1.0) {
            topUpAmountError = context.getString(R.string.profile_liqpay_amount_error)
            return
        }
        topUpAmountError = null
        val amountStr = String.format(Locale.US, "%.2f", amount)
        viewModelScope.launch {
            isLiqPayInitLoading = true
            try {
                val request = LiqPayInitRequest(
                    amount = amountStr,
                    description = context.getString(R.string.profile_liqpay_description),
                    resultUrl = context.getString(R.string.profile_liqpay_result_url)
                )
                initLiqPayPaymentUseCase(request)
                    .onSuccess { resp ->
                        val d = resp.data!!
                        liqPayCheckout = LiqPayCheckoutUi(
                            paymentId = d.id,
                            checkoutUrl = d.checkout.checkoutUrl,
                            data = d.checkout.data,
                            signature = d.checkout.signature
                        )
                        showTopUpAmountDialog = false
                    }
                    .onFailure { e ->
                        liqPayInfoMessage = e.message
                            ?: context.getString(R.string.profile_liqpay_error_init)
                    }
            } finally {
                isLiqPayInitLoading = false
            }
        }
    }

    fun dismissLiqPayCheckout() {
        liqPayCheckout = null
    }

    fun onLiqPayReturnedFromGateway() {
        val checkout = liqPayCheckout ?: return
        liqPayCheckout = null
        val id = checkout.paymentId
        viewModelScope.launch {
            pollLiqPayStatus(id)
        }
    }

    fun clearLiqPayInfoMessage() {
        liqPayInfoMessage = null
    }

    private suspend fun pollLiqPayStatus(paymentId: Int) {
        repeat(45) {
            delay(2000)
            getLiqPayPaymentStatusUseCase(paymentId)
                .onSuccess { resp ->
                    val status = resp.data?.status?.lowercase(Locale.US) ?: return@onSuccess
                    when (status) {
                        "success" -> {
                            refreshBalance()
                            liqPayInfoMessage = context.getString(R.string.profile_liqpay_success)
                            return
                        }
                        "failure", "failed", "cancelled", "canceled", "declined", "error" -> {
                            liqPayInfoMessage = context.getString(R.string.profile_liqpay_failed_status, status)
                            return
                        }
                    }
                }
        }
        liqPayInfoMessage = context.getString(R.string.profile_liqpay_still_pending)
    }

    private suspend fun refreshBalance() {
        getParentsBalanceUseCase()
            .onSuccess { response ->
                balanceUah = response.data.balance / 100.0
            }
    }

    fun logout() {
        viewModelScope.launch {
            if (isLogoutLoading) return@launch
            isLogoutLoading = true
            errorMessage = null
            logoutUseCase()
                .onFailure { error -> errorMessage = error.message }
            isLogoutLoading = false
        }
    }

    fun unregister() {
        viewModelScope.launch {
            if (isUnregisterLoading) return@launch
            isUnregisterLoading = true
            errorMessage = null
            unregisterUseCase()
                .onFailure { error -> errorMessage = error.message }
            isUnregisterLoading = false
        }
    }

    fun groupName(groupId: Int): String {
        return groups.firstOrNull { it.id == groupId }?.name.orEmpty()
    }
}

data class Transaction(
    @androidx.annotation.StringRes val titleResId: Int,
    val date: LocalDateTime,
    val amount: Double
)
