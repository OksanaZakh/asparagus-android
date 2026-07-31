package com.catering.asparagus.app.ui.screens.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.catering.asparagus.app.R
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.LiqPayInitRequest
import com.catering.asparagus.app.domain.models.isInstitutionStaffEater
import com.catering.asparagus.app.domain.models.UserProfile
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.app.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.app.domain.usecases.GetLiqPayPaymentStatusUseCase
import com.catering.asparagus.app.domain.usecases.GetNotificationsUseCase
import com.catering.asparagus.app.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.domain.usecases.InitLiqPayPaymentUseCase
import com.catering.asparagus.app.domain.usecases.LogoutUseCase
import com.catering.asparagus.app.domain.usecases.UnregisterUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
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
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val initLiqPayPaymentUseCase: InitLiqPayPaymentUseCase,
    private val getLiqPayPaymentStatusUseCase: GetLiqPayPaymentStatusUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val unregisterUseCase: UnregisterUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balanceKopiykas by mutableStateOf(0L)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isLogoutLoading by mutableStateOf(false)
    var isUnregisterLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<UiText?>(null)
    var hasUnreadNotifications by mutableStateOf(false)
    var transactions by mutableStateOf<List<Transaction>>(emptyList())

    var showTopUpAmountDialog by mutableStateOf(false)
    var topUpAmountInput by mutableStateOf("")
    var topUpAmountError by mutableStateOf<String?>(null)
    var isLiqPayInitLoading by mutableStateOf(false)
    var liqPayCheckout by mutableStateOf<LiqPayCheckoutUi?>(null)
    var liqPayInfoMessage by mutableStateOf<String?>(null)

    val liqPayResultUrlPrefix: String
        get() = context.getString(R.string.profile_liqpay_result_url_prefix)

    val isAdmin: Boolean
        get() = asparagusRepository.sessionFlow.value.isAdmin

    val schoolName: String
        get() = asparagusRepository.sessionFlow.value.schoolName.orEmpty()

    val isInstitutionStaff: Boolean
        get() = eaters.any { it.isInstitutionStaffEater(groups) }

    private val isParent: Boolean
        get() = asparagusRepository.sessionFlow.value.isParent

    fun refreshNotificationBadge() {
        viewModelScope.launch {
            hasUnreadNotifications = computeHasAnyUnreadNotification()
        }
    }

    private suspend fun computeHasAnyUnreadNotification(): Boolean {
        var page = 1
        val perPage = 50
        repeat(40) {
            val response = getNotificationsUseCase(page, perPage).getOrNull() ?: return false
            val data = response.data ?: return false
            if (data.items.any { !it.read }) return true
            if (!data.pagination.hasMore) return false
            page++
        }
        return false
    }

    fun loadProfile() {
        viewModelScope.launch {
            if (isLoading) return@launch
            isLoading = true
            errorMessage = null

            getProfileUseCase()
                .onSuccess { response ->
                    val profile = response.data ?: return@onSuccess
                    userProfile = profile
                    balanceKopiykas = profile.balance.toLong()
                    transactions = profile.accountActivity
                        .map { item ->
                            Transaction(
                                description = item.description,
                                rawDateTime = item.datetime,
                                date = item.datetime.toLocalDateTimeOrNull(),
                                amountKop = item.amount.toLong()
                            )
                        }
                        .sortedByDescending { it.date ?: LocalDateTime.MIN }

                    launch {
                        getEaterGroupsUseCase()
                            .onSuccess { groupsResponse -> groups = groupsResponse.data }
                            .onFailure { error -> errorMessage = error.toUiText() }
                        getEatersListUseCase()
                            .onSuccess { eatersResponse -> eaters = eatersResponse.data }
                            .onFailure { error -> errorMessage = error.toUiText() }
                    }
                }
                .onFailure { error ->
                    errorMessage = error.toUiText()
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
        val amount = normalized.toBigDecimalOrNull()
        if (amount == null || amount < BigDecimal.ONE) {
            topUpAmountError = context.getString(R.string.profile_liqpay_amount_error)
            return
        }
        topUpAmountError = null
        val amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString()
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
                val bal = response.data?.balance ?: return@onSuccess
                balanceKopiykas = bal.toLong()
            }
    }

    fun logout() {
        viewModelScope.launch {
            if (isLogoutLoading) return@launch
            isLogoutLoading = true
            errorMessage = null
            logoutUseCase()
                .onFailure { error -> errorMessage = error.toUiText() }
            isLogoutLoading = false
        }
    }

    fun unregister() {
        viewModelScope.launch {
            if (isUnregisterLoading) return@launch
            isUnregisterLoading = true
            errorMessage = null
            unregisterUseCase()
                .onFailure { error -> errorMessage = error.toUiText() }
            isUnregisterLoading = false
        }
    }

    fun groupName(groupId: Int): String {
        return groups.firstOrNull { it.id == groupId }?.name.orEmpty()
    }
}

data class Transaction(
    val description: String,
    val rawDateTime: String,
    val date: LocalDateTime?,
    val amountKop: Long
)

private fun String.toLocalDateTimeOrNull(): LocalDateTime? {
    return runCatching {
        LocalDateTime.parse(this, PROFILE_DATETIME_FORMATTER)
    }.getOrNull()
}

private val PROFILE_DATETIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
