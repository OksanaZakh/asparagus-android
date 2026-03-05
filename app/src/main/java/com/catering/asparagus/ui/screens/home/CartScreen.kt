package com.catering.asparagus.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.catering.asparagus.R
import com.catering.asparagus.ui.theme.AsparagusTheme
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("d MMM", Locale("uk", "UA"))

@Composable
fun CartScreen(
    padding: PaddingValues,
    cartEntries: List<CartEntry>
) {
    if (cartEntries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.cart_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cartEntries, key = { "${it.date}_${it.eatingName}" }) { entry ->
            CartEntryCard(entry = entry)
        }
    }
}

@Composable
private fun CartEntryCard(entry: CartEntry) {
    val dateStr = entry.date.format(dateFormat)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.cart_entry_date_meal, dateStr, entry.eatingName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            entry.dishNames.forEach { name ->
                Text(
                    text = "• $name",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (entry.tablewareNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                entry.tablewareNames.forEach { name ->
                    Text(
                        text = "• $name",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.cart_total, entry.totalUah),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    AsparagusTheme {
        CartScreen(
            padding = PaddingValues(0.dp),
            cartEntries = listOf(
                CartEntry(
                    date = java.time.LocalDate.of(2026, 3, 2),
                    eatingName = "Сніданок",
                    dishNames = listOf("Каша рисова", "Чай"),
                    tablewareNames = listOf("виделка", "ложка"),
                    totalUah = 72.50
                )
            )
        )
    }
}
