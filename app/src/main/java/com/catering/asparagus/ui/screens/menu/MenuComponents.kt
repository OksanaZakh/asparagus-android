package com.catering.asparagus.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.catering.asparagus.R
import com.catering.asparagus.domain.models.DishType
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.MenuItem
import com.catering.asparagus.domain.models.TablewareItem
import com.catering.asparagus.ui.theme.AsparagusTheme
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun EaterCard(
    eater: Eater,
    schoolName: String,
    onClick: () -> Unit
) {
    val isInactive = !eater.active
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (isInactive) Modifier.alpha(0.85f) else Modifier),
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
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isInactive) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.primary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = eater.name.firstOrNull()?.toString()?.uppercase() ?: "",
                    color = if (isInactive) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = eater.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isInactive) {
                        Text(
                            text = "— ${stringResource(R.string.menu_eater_inactive)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.menu_group_prefix)} ${eater.eaterGroupId}${if (schoolName.isNotBlank()) ", $schoolName" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.menu_order_today_prefix)} ${stringResource(R.string.menu_order_today_none)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Chevron
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun OrderSummaryBar(
    totalAmount: Double,
    selectedItemsCount: Int,
    canConfirm: Boolean,
    onConfirm: () -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 12.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.menu_order_summary_selected, selectedItemsCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "%.2f ${stringResource(R.string.menu_currency)}".format(totalAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.menu_next_button))
                }
                Button(
                    onClick = onConfirm,
                    enabled = canConfirm,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(stringResource(R.string.menu_select_button))
                }
            }
        }
    }
}

@Composable
fun TablewareCard(
    tablewareItem: TablewareItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val priceText = when {
        tablewareItem.priceG > 0 -> "%.2f ${stringResource(R.string.menu_currency)}".format(
            tablewareItem.priceG / 100
        )
        tablewareItem.priceT > 0 -> "%.2f ${stringResource(R.string.menu_currency)}".format(
            tablewareItem.priceT / 100
        )
        else -> stringResource(R.string.menu_tableware_included)
    }
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else Color.White
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tablewareItem.name.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(
                        Locale.getDefault()
                    ) else it.toString()
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                RadioButton(
                    selected = isSelected,
                    onClick = null
                )
            }
        }
    }
}

@Composable
fun DishTypeSectionHeader(section: DishTypeSection) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = section.dishType.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (section.dishType.required == 1) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "(${stringResource(R.string.menu_required)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (section.items.size > 1) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "— ${stringResource(R.string.menu_choose_one)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DishCard(
    menuItem: MenuItem,
    measureDisplay: String,
    isSelectable: Boolean,
    isSelected: Boolean,
    isPricePerComplex: Boolean,
    onClick: () -> Unit
) {
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else Color.White
    val displayPrice = if (menuItem.priceG > 0) menuItem.priceG else menuItem.priceT

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelectable) Modifier
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onClick() }
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(80.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\uD83C\uDF72", style = MaterialTheme.typography.headlineMedium)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menuItem.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (measureDisplay.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = measureDisplay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!menuItem.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = menuItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                if (!isPricePerComplex) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "%.2f ${stringResource(R.string.menu_currency)}".format(displayPrice / 100),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (isSelectable) {
                RadioButton(
                    selected = isSelected,
                    onClick = null
                )
            }
        }
    }
}

@Composable
fun DateChip(
    date: LocalDate,
    isActive: Boolean,
    isSelected: Boolean,
    locale: Locale,
    onClick: () -> Unit
) {
    val dayOfWeekText = remember(date, locale) {
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() }
    }

    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        else -> Color.LightGray.copy(alpha = 0.3f)
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isActive -> MaterialTheme.colorScheme.primary
        else -> Color.Gray
    }

    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(
                if (isActive) Modifier.clickable { onClick() } else Modifier
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dayOfWeekText,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun EaterCardPreview() {
    AsparagusTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            EaterCard(
                eater = Eater(1, "Anna", "Doe", "J", 3, 1, true),
                schoolName = "Ліцей Ольгинський",
                onClick = {}
            )
            EaterCard(
                eater = Eater(2, "Ivan", "Doe", "J", 3, 1, false),
                schoolName = "Ліцей Ольгинський",
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderSummaryBarPreview() {
    AsparagusTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OrderSummaryBar(
                totalAmount = 150.50,
                selectedItemsCount = 3,
                canConfirm = true,
                onConfirm = {},
                onSkip = {}
            )
            OrderSummaryBar(
                totalAmount = 0.0,
                selectedItemsCount = 0,
                canConfirm = false,
                onConfirm = {},
                onSkip = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TablewareCardPreview() {
    AsparagusTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TablewareCard(
                tablewareItem = TablewareItem(1, "Ланч-бокс", 1500.0, 0.0),
                isSelected = true,
                onClick = {}
            )
            TablewareCard(
                tablewareItem = TablewareItem(2, "Без пакування", 0.0, 0.0),
                isSelected = false,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DishCardPreview() {
    AsparagusTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            DishCard(
                menuItem = MenuItem(1, "Борщ український", "Зі сметаною та пампушками", 1, 1, 1, 0.0, 4500.0, null, "250 мл"),
                measureDisplay = "250 мл",
                isSelectable = true,
                isSelected = true,
                isPricePerComplex = false,
                onClick = {}
            )
            DishCard(
                menuItem = MenuItem(2, "Каша гречана", null, 2, 1, 1, 0.0, 2000.0, null, "150 г"),
                measureDisplay = "150 г",
                isSelectable = true,
                isSelected = false,
                isPricePerComplex = false,
                onClick = {}
            )
            DishCard(
                menuItem = MenuItem(3, "Комплексний обід", "Борщ, каша, котлета, компот", 3, 1, 1, 12000.0, 0.0, null, "1 порція"),
                measureDisplay = "1 порція",
                isSelectable = false,
                isSelected = true,
                isPricePerComplex = true,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DateChipPreview() {
    val locale = Locale("uk", "UA")
    val date = LocalDate.of(2026, 3, 18) // Wednesday
    AsparagusTheme {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateChip(date = date, isActive = true, isSelected = true, locale = locale, onClick = {})
            DateChip(date = date.plusDays(1), isActive = true, isSelected = false, locale = locale, onClick = {})
            DateChip(date = date.plusDays(2), isActive = false, isSelected = false, locale = locale, onClick = {})
        }
    }
}