package com.catering.asparagus.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.UserProfile
import com.catering.asparagus.app.domain.models.isInstitutionStaffEater
import com.catering.asparagus.app.ui.components.ProfileMenuItem
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.theme.GreenPrimary
import com.catering.asparagus.app.ui.components.LegalTextDialog
import com.catering.asparagus.app.ui.screens.auth.TERMS_OF_SERVICE_TEXT
import com.catering.asparagus.app.ui.screens.auth.PRIVACY_POLICY_TEXT
import com.catering.asparagus.app.ui.screens.auth.REFUND_POLICY_TEXT
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

import com.catering.asparagus.app.ui.components.LiqPayCheckoutDialog
import com.catering.asparagus.app.ui.util.MenuLocaleFormatter

/** Тимчасово вимкнено лише «Налаштування сповіщень». */
private const val SHOW_PROFILE_NOTIFICATION_SETTINGS = false

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    onAddChild: () -> Unit,
    onEditChild: (Int) -> Unit,
    onTransactionHistoryClick: () -> Unit,
    onMenuDocumentsClick: () -> Unit,
    onInvoicesClick: () -> Unit,
    onServiceActsClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onMessagesClick: () -> Unit,
    onContactUsClick: () -> Unit,
    onChangePasswordClick: () -> Unit
) {
    val viewModel: ProfileViewModel = hiltViewModel()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshNotificationBadge()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.refreshNotificationBadge()
        }
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    var showTerms by remember { mutableStateOf(false) }
    var showPolicy by remember { mutableStateOf(false) }
    var showRefundPolicy by remember { mutableStateOf(false) }
    var showUnregisterConfirm by remember { mutableStateOf(false) }

    if (showTerms) {
        LegalTextDialog(
            title = stringResource(R.string.auth_terms_title),
            text = TERMS_OF_SERVICE_TEXT,
            onDismiss = { showTerms = false }
        )
    }

    if (showPolicy) {
        LegalTextDialog(
            title = stringResource(R.string.auth_policy_title),
            text = PRIVACY_POLICY_TEXT,
            onDismiss = { showPolicy = false }
        )
    }

    if (showRefundPolicy) {
        LegalTextDialog(
            title = stringResource(R.string.profile_refund_policy),
            text = REFUND_POLICY_TEXT,
            onDismiss = { showRefundPolicy = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        item {
            viewModel.errorMessage?.let {
                Text(it.asString(), color = MaterialTheme.colorScheme.error)
            }
        }

        viewModel.userProfile?.let { profile ->
            item { ProfileInfoCard(profile, viewModel.schoolName) }
        }

        if (!viewModel.isAdmin) {
            item {
                val moneyFormatter = remember { MenuLocaleFormatter() }
                val currencySuffix = stringResource(R.string.menu_currency)
                TransactionsCard(
                    balanceKopiykas = viewModel.balanceKopiykas,
                    transactions = viewModel.transactions,
                    formatMoney = { amount -> moneyFormatter.formatMoneyUah(amount, currencySuffix) },
                    onTopUpBalance = viewModel::onTopUpBalanceClick,
                    onOpenTransactionHistory = onTransactionHistoryClick
                )
            }
        }

        if (!viewModel.isAdmin && viewModel.eaters.isNotEmpty()) {
            item {
                EatersCard(
                    eaters = viewModel.eaters,
                    eaterGroups = viewModel.groups,
                    groupNameProvider = { viewModel.groupName(it) },
                    showAddChild = !viewModel.isInstitutionStaff,
                    onAddChild = onAddChild,
                    onEditChild = onEditChild
                )
            }
        }

        // Menu Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column {
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_menu_title),
                        textColor = MaterialTheme.colorScheme.onSurface
                    ) { onMenuDocumentsClick() }
                }
            }
        }

        // Documents Block (Admin only)
        if (viewModel.isAdmin) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column {
                        ProfileMenuItem(
                            title = stringResource(R.string.profile_invoices),
                            textColor = MaterialTheme.colorScheme.onSurface
                        ) { onInvoicesClick() }
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        ProfileMenuItem(
                            title = stringResource(R.string.profile_acts),
                            textColor = MaterialTheme.colorScheme.onSurface
                        ) { onServiceActsClick() }
                    }
                }
            }
        }

        // Messages & Contact Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column {
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_messages),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        showUnreadDot = viewModel.hasUnreadNotifications
                    ) { onMessagesClick() }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_contact_us),
                        textColor = MaterialTheme.colorScheme.onSurface
                    ) { onContactUsClick() }
                }
            }
        }

        // Settings & Logout Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column {
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_delete_account),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        isLoading = viewModel.isUnregisterLoading
                    ) { showUnregisterConfirm = true }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_change_password),
                        textColor = MaterialTheme.colorScheme.onSurface
                    ) { onChangePasswordClick() }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_terms_of_service),
                        textColor = MaterialTheme.colorScheme.onSurface
                    ) { showTerms = true }
                    if (!viewModel.isAdmin) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        ProfileMenuItem(
                            title = stringResource(R.string.profile_refund_policy),
                            textColor = MaterialTheme.colorScheme.onSurface
                        ) { showRefundPolicy = true }
                    }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ProfileMenuItem(
                        title = stringResource(R.string.auth_policy_title),
                        textColor = MaterialTheme.colorScheme.onSurface
                    ) { showPolicy = true }
                    if (SHOW_PROFILE_NOTIFICATION_SETTINGS) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        ProfileMenuItem(
                            title = stringResource(R.string.profile_notifications),
                            textColor = MaterialTheme.colorScheme.onSurface
                        ) {}
                    }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ProfileMenuItem(
                        title = stringResource(R.string.profile_logout),
                        textColor = MaterialTheme.colorScheme.error,
                        isLoading = viewModel.isLogoutLoading
                    ) { viewModel.logout() }
                }
            }
        }
    }

    if (viewModel.showTopUpAmountDialog) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.isLiqPayInitLoading) viewModel.dismissTopUpAmountDialog() },
            title = { Text(stringResource(R.string.profile_liqpay_amount_dialog_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = viewModel.topUpAmountInput,
                        onValueChange = {
                            viewModel.topUpAmountInput = it
                            viewModel.topUpAmountError = null
                        },
                        label = { Text(stringResource(R.string.profile_liqpay_amount_hint)) },
                        isError = viewModel.topUpAmountError != null,
                        supportingText = {
                            viewModel.topUpAmountError?.let { err ->
                                Text(err, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmTopUpAmount() },
                    enabled = !viewModel.isLiqPayInitLoading
                ) {
                    if (viewModel.isLiqPayInitLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Text(stringResource(R.string.common_ok))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissTopUpAmountDialog() },
                    enabled = !viewModel.isLiqPayInitLoading
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    viewModel.liqPayCheckout?.let { checkout ->
        LiqPayCheckoutDialog(
            checkoutUrl = checkout.checkoutUrl,
            data = checkout.data,
            signature = checkout.signature,
            resultUrlPrefix = viewModel.liqPayResultUrlPrefix,
            onDismiss = { viewModel.dismissLiqPayCheckout() },
            onReturnedToApp = { viewModel.onLiqPayReturnedFromGateway() }
        )
    }

    viewModel.liqPayInfoMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearLiqPayInfoMessage() },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearLiqPayInfoMessage() }) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }

    if (showUnregisterConfirm) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.isUnregisterLoading) showUnregisterConfirm = false },
            title = { Text(stringResource(R.string.profile_delete_account_confirm_title)) },
            text = { Text(stringResource(R.string.profile_delete_account_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.unregister()
                        showUnregisterConfirm = false
                    }
                ) {
                    Text(stringResource(R.string.profile_delete_account), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnregisterConfirm = false }) {
                    Text(stringResource(R.string.common_cancel), color = GreenPrimary)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoCard(profile: UserProfile, schoolName: String = "") {
    val initials = remember(profile) {
        "${profile.name.firstOrNull() ?: ' '}${profile.surname.firstOrNull() ?: ' '}".uppercase()
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    "${profile.name} ${profile.surname}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    profile.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (schoolName.isNotBlank()) {
                    Text(
                        schoolName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionsCard(
    balanceKopiykas: Long,
    transactions: List<Transaction>,
    formatMoney: (Long) -> String,
    onTopUpBalance: () -> Unit,
    onOpenTransactionHistory: () -> Unit
) {
    val formatter = remember {
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.forLanguageTag("uk-UA"))
    }
    val sortedTransactions = remember(transactions) { transactions.sortedByDescending { it.date ?: LocalDateTime.MIN } }
    val latestTransactions = remember(sortedTransactions) { sortedTransactions.take(2) }
    val showHistoryShortcut = sortedTransactions.size > 2
    val transactionsBottomPadding =
        if (sortedTransactions.size == 1 || sortedTransactions.size == 2) 16.dp else 0.dp
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 16.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = transactionsBottomPadding
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.profile_current_balance),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        stringResource(R.string.profile_balance_format, formatMoney(balanceKopiykas)),
                        style = MaterialTheme.typography.headlineMedium,
                        color = GreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onTopUpBalance,
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = MaterialTheme.shapes.extraLarge,
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Text(stringResource(R.string.menu_top_up))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                stringResource(R.string.profile_transactions_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            latestTransactions.forEachIndexed { index, tx ->
                TransactionRow(
                    transaction = tx,
                    formatter = formatter,
                    formatMoney = formatMoney
                )
                if (index < latestTransactions.lastIndex || showHistoryShortcut) {
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
            if (showHistoryShortcut) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(onClick = onOpenTransactionHistory) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.profile_open_transaction_history),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: Transaction,
    formatter: DateTimeFormatter,
    formatMoney: (Long) -> String
) {
    val amountStr = stringResource(
        R.string.profile_transaction_amount,
        if (transaction.amountKop >= 0) "+" else "-",
        formatMoney(kotlin.math.abs(transaction.amountKop))
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = transaction.description.substringBefore(" ").ifBlank { transaction.description },
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                transaction.date?.format(formatter) ?: transaction.rawDateTime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            amountStr,
            style = MaterialTheme.typography.bodyLarge,
            color = if (transaction.amountKop > 0) GreenPrimary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EatersCard(
    eaters: List<Eater>,
    eaterGroups: List<EaterGroup>,
    groupNameProvider: (Int) -> String,
    showAddChild: Boolean,
    onAddChild: () -> Unit,
    onEditChild: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.profile_who_is_eating),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (showAddChild) {
                    IconButton(onClick = onAddChild) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.profile_add_child_content_description))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            eaters.forEachIndexed { index, eater ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = eater.name.firstOrNull()?.toString()?.uppercase() ?: "",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(eater.name, style = MaterialTheme.typography.bodyLarge)
                            if (!eater.active) {
                                Text(
                                    stringResource(R.string.menu_eater_inactive),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Text(
                            groupNameProvider(eater.eaterGroupId),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    if (!eater.isInstitutionStaffEater(eaterGroups)) {
                        IconButton(onClick = { onEditChild(eater.id) }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.common_edit),
                                tint = GreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                if (index < eaters.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AsparagusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ProfileInfoCard(
                profile = UserProfile(
                    id = 1,
                    name = "Оксана",
                    surname = "Кузнець",
                    patronymic = "Іванівна",
                    phone = "0931234567",
                    emailCode = "1234",
                    email = "test4@gmail.com",
                    schoolId = 1
                )
            )
        }
    }
}
