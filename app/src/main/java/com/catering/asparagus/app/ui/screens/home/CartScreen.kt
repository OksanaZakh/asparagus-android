package com.catering.asparagus.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.screens.splash.SessionViewModel
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.theme.GreenMid
import com.catering.asparagus.app.ui.theme.LightBackground
import com.catering.asparagus.app.ui.util.MenuLocaleFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    padding: PaddingValues,
    onTopUpBalance: () -> Unit = {}
) {
    val viewModel: CartViewModel = hiltViewModel()
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val isAdmin = sessionState.isAdmin

    LaunchedEffect(isAdmin) {
        if (!isAdmin) {
            viewModel.loadBalance()
        }
    }

    LaunchedEffect(uiState.orderSuccess) {
        if (uiState.orderSuccess) {
            if (!isAdmin) {
                viewModel.loadBalance()
            }
            viewModel.resetSuccessState()
        }
    }

    val totalSumKopiykas = cartEntries.sumOf { it.totalKopiykas }
    val entriesByEater = cartEntries.groupBy { it.eaterName }
    val moneyFormatter = remember { MenuLocaleFormatter() }
    val currencySuffix = stringResource(R.string.menu_currency)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = padding.calculateBottomPadding()),
        containerColor = LightBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_cart),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr)
                )
        ) {
            if (!isAdmin) {
                CartBalanceSummary(
                    balanceKopiykas = uiState.balanceKopiykas,
                    totalSumKopiykas = totalSumKopiykas,
                    formatMoney = { amount -> moneyFormatter.formatMoneyUah(amount, currencySuffix) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            uiState.errorMessage?.let { error ->
                Text(
                    text = error.asString(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (cartEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = Color(0xFF2D7A32),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.cart_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 0.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    entriesByEater.forEach { (eaterName, entries) ->
                        val headerKey = "cart_header_${entries.first().eaterId}_$eaterName"
                        item(key = headerKey) {
                            Text(
                                text = eaterName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        items(entries, key = { it.lineId }) { entry ->
                            CartEntryCard(
                                entry = entry,
                                dateLabel = viewModel.formatCartDateLine(entry.date),
                                formatMoney = { amount -> moneyFormatter.formatMoneyUah(amount, currencySuffix) },
                                onRemove = { viewModel.removeCartEntry(entry.lineId) }
                            )
                        }
                    }
                }
            }

            if (cartEntries.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (isAdmin || uiState.balanceKopiykas >= totalSumKopiykas) {
                        Button(
                            onClick = {
                                viewModel.placeOrder(
                                    isAdmin = isAdmin,
                                    onOrderSuccess = { }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading
                        ) {
                            Text(text = stringResource(R.string.menu_order_create_button))
                        }
                    } else {
                        Button(
                            onClick = onTopUpBalance,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(text = stringResource(R.string.cart_top_up_balance))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartBalanceSummary(
    balanceKopiykas: Long,
    totalSumKopiykas: Long,
    formatMoney: (Long) -> String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(GreenMid, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.welcome_balance, formatMoney(balanceKopiykas)),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.cart_total_to_pay, formatMoney(totalSumKopiykas)),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun CartEntryCard(
    entry: CartEntry,
    dateLabel: String,
    formatMoney: (Long) -> String,
    onRemove: () -> Unit
) {
    val dateStr = dateLabel
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.cart_entry_date_meal, dateStr, entry.eatingName),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                entry.adminMenuTypeLabel?.takeIf { it.isNotBlank() }?.let { label ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.cart_entry_menu_type, label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                entry.adminAgeGroupLabel?.takeIf { it.isNotBlank() }?.let { label ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.cart_entry_age_group, label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                entry.dishNames.forEach { name ->
                    Text(
                        text = stringResource(R.string.cart_list_bullet, name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (entry.tablewareNames.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    entry.tablewareNames.forEach { name ->
                        Text(
                            text = stringResource(R.string.cart_list_bullet, name),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.cart_total, formatMoney(entry.totalKopiykas)),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.cart_remove_line_content_desc),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    AsparagusTheme {
        CartScreen(padding = PaddingValues(0.dp))
    }
}
