package com.catering.asparagus.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.ui.components.ProfileMenuItem
import com.catering.asparagus.ui.theme.GreenPrimary
import com.catering.asparagus.ui.viewmodel.ProfileViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.catering.asparagus.R
import com.catering.asparagus.ui.theme.AsparagusTheme

@Composable
fun ProfileScreen(padding: PaddingValues) {
    val viewModel: ProfileViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            viewModel.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
        viewModel.userProfile?.let { profile ->
            item { ProfileInfoCard(profile) }
        }
        item { TransactionsCard(viewModel.transactions) }
        if (viewModel.eaters.isNotEmpty()) {
            item {
                EatersCard(
                    eaters = viewModel.eaters,
                    groupNameProvider = { viewModel.groupName(it) }
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            ) {
                ProfileMenuItem(title = stringResource(R.string.profile_menu_title), textColor = MaterialTheme.colorScheme.onSurface) {}
            }
        }

        if (viewModel.isAdmin) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                ) {
                    ProfileMenuItem(title = stringResource(R.string.profile_invoices), textColor = MaterialTheme.colorScheme.onSurface) {}
                    Divider()
                    ProfileMenuItem(title = stringResource(R.string.profile_acts), textColor = MaterialTheme.colorScheme.onSurface) {}
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            ) {
                ProfileMenuItem(title = stringResource(R.string.profile_messages), textColor = MaterialTheme.colorScheme.onSurface) {}
                Divider()
                ProfileMenuItem(title = stringResource(R.string.profile_contact_us), textColor = MaterialTheme.colorScheme.onSurface) {}
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            ) {
                ProfileMenuItem(title = stringResource(R.string.profile_change_password), textColor = MaterialTheme.colorScheme.onSurface) {}
                Divider()
                ProfileMenuItem(title = stringResource(R.string.profile_terms_of_service), textColor = MaterialTheme.colorScheme.onSurface) {}
                Divider()
                ProfileMenuItem(title = stringResource(R.string.profile_notifications), textColor = MaterialTheme.colorScheme.onSurface) {}
                Divider()
                ProfileMenuItem(
                    title = stringResource(R.string.profile_logout),
                    textColor = MaterialTheme.colorScheme.error,
                    isLoading = viewModel.isLogoutLoading
                ) { viewModel.logout() }
            }
        }
    }
}

@Composable
private fun ProfileInfoCard(profile: UserProfile) {
    val initials = remember(profile) {
        "${profile.name.firstOrNull() ?: ' '}${profile.surname.firstOrNull() ?: ' '}".uppercase()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(GreenPrimary, MaterialTheme.shapes.small)
        ) {
            Text(
                text = initials,
                modifier = Modifier.padding(12.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text("${profile.name} ${profile.surname}", style = MaterialTheme.typography.titleSmall)
            Text(profile.email, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TransactionsCard(transactions: List<com.catering.asparagus.ui.viewmodel.Transaction>) {
    val formatter = remember {
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale("uk", "UA"))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.profile_current_balance), style = MaterialTheme.typography.bodyMedium)
        Text("250.00 грн", style = MaterialTheme.typography.headlineSmall, color = GreenPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text(stringResource(R.string.profile_transactions_title), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        transactions.forEach { tx ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(tx.title, style = MaterialTheme.typography.bodyMedium)
                    Text(tx.date.format(formatter), style = MaterialTheme.typography.bodySmall)
                }
                Text(tx.amountText, style = MaterialTheme.typography.bodyMedium)
            }
            Divider()
        }
    }
}

@Composable
private fun EatersCard(
    eaters: List<Eater>,
    groupNameProvider: (Int) -> String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.profile_who_is_eating), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        eaters.forEach { eater ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(eater.name, style = MaterialTheme.typography.bodyMedium)
                Text(groupNameProvider(eater.eaterGroupId), style = MaterialTheme.typography.bodySmall)
                Divider()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AsparagusTheme {
        // Mocking ViewModel is hard, so we just preview components
        Column(modifier = Modifier.padding(16.dp)) {
            ProfileInfoCard(
                profile = UserProfile(
                    id = 1,
                    name = "Оксана",
                    surname = "Захарченко",
                    patronymic = "Іванівна",
                    phone = "0931234567",
                    emailCode = "1234",
                    email = "oksana@example.com",
                    schoolId = 1
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            ProfileMenuItem(title = "Меню", textColor = MaterialTheme.colorScheme.onSurface) {}
        }
    }
}
