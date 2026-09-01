package com.catering.asparagus.app.ui.screens.menu

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Density
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.MenuItem
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.util.dishImageAbsoluteUrl
import coil.compose.SubcomposeAsyncImage
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun EaterCard(
    eater: Eater,
    /** Group name from GET eater-groups; if blank, falls back to «Група» + id. */
    groupNameFromApi: String,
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
                        if (isInactive) Color(0xFFE0E0E0)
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
                val groupLine = groupNameFromApi.trim().ifBlank {
                    "${stringResource(R.string.menu_group_prefix)} ${eater.eaterGroupId}"
                }
                Text(
                    text = buildString {
                        append(groupLine)
                        if (schoolName.isNotBlank()) {
                            append(", ")
                            append(schoolName)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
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
    totalAmountText: String,
    selectedItemsCount: Int,
    canConfirm: Boolean,
    isOrdered: Boolean,
    canModifyOrder: Boolean,
    /** When false, primary and "next" actions are disabled (e.g. meal already ordered or already in cart). */
    canPlaceOrder: Boolean,
    /** True if this date/meal/eater is already represented in the cart (for button label). */
    isMealAlreadyInCart: Boolean = false,
    /** Ordered meal, deadline not passed — show cancel+reorder flow (parent only). */
    canEditOrder: Boolean = false,
    /**
     * School admin: when this meal is already ordered, use "change order" on the primary button
     * in the two-button row (e.g. deadline passed — [canEditOrder] is false but label must not be "Order").
     */
    showChangeOrderLabelWhenOrdered: Boolean = false,
    isCancellingOrder: Boolean = false,
    onEditOrder: () -> Unit = {},
    onConfirm: () -> Unit,
    onSkip: () -> Unit
) {
    val confirmText = when {
        isOrdered && showChangeOrderLabelWhenOrdered ->
            stringResource(R.string.menu_order_modify_button)
        !canModifyOrder -> stringResource(R.string.menu_next_button)
        isOrdered -> stringResource(R.string.menu_status_ordered)
        isMealAlreadyInCart -> stringResource(R.string.cart_meal_already_in_cart)
        else -> stringResource(R.string.menu_order_create_button)
    }

    val currentDensity = LocalDensity.current
    val cappedDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceAtMost(1.3f)
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 12.dp,
        color = Color.White
    ) {
        CompositionLocalProvider(LocalDensity provides cappedDensity) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.menu_order_summary_selected, selectedItemsCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = totalAmountText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val actionsEnabled = canConfirm && canModifyOrder && canPlaceOrder
            if (canEditOrder) {
                Button(
                    onClick = onEditOrder,
                    enabled = canModifyOrder && !isCancellingOrder,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    if (isCancellingOrder) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.menu_order_modify_button))
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onSkip,
                        enabled = actionsEnabled,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.menu_next_button))
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = actionsEnabled,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(confirmText)
                    }
                }
            }
        }
        }
    }
}

@Composable
fun TablewareCard(
    tablewareItem: TablewareItem,
    isSelected: Boolean,
    /** Pre-formatted price or included label (use [MenuLocaleFormatter] at the call site). */
    priceText: String,
    /** When false (e.g. serving included in meal price), no radio and no selection tap. */
    showRadio: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else Color.White
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (showRadio) Modifier.clickable(enabled = enabled) { onClick() } else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = borderColor
        )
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
                if (showRadio) {
                    Spacer(modifier = Modifier.width(8.dp))
                    RadioButton(
                        selected = isSelected,
                        onClick = null,
                        enabled = enabled
                    )
                }
            }
        }
    }
}

@Composable
fun DishTypeSectionHeader(
    section: DishTypeSection,
    showChooseOneHint: Boolean = true
) {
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
        if (showChooseOneHint && section.items.size > 1) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "— ${stringResource(R.string.menu_choose_one)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Caps manual quantity input so a long paste can never overflow [Int]. */
private const val MAX_ADMIN_QUANTITY_DIGITS = 4

/** The field never narrows below two digits, so the stepper does not jump while typing. */
private const val MIN_ADMIN_QUANTITY_DIGITS = 2

@Composable
fun DishCard(
    menuItem: MenuItem,
    measureDisplay: String,
    isSelectable: Boolean,
    isSelected: Boolean,
    isPricePerComplex: Boolean,
    /** Shown when [isPricePerComplex] is false; pre-formatted UAH (e.g. via [MenuLocaleFormatter]). */
    dishPriceText: String,
    adminQuantity: Int? = null,
    adminQuantityControlsEnabled: Boolean = true,
    onIncreaseAdminQuantity: () -> Unit = {},
    onDecreaseAdminQuantity: () -> Unit = {},
    /** Manual quantity typed into the stepper field; already parsed and never negative. */
    onAdminQuantityChange: (Int) -> Unit = {},
    onClick: () -> Unit,
    onDishImageClick: (() -> Unit)? = null,
) {
    val isRequiredFixed = !isSelectable && isSelected
    
    val borderColor = when {
        isRequiredFixed -> Color(0xFF90CAF9) // Blue accent
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    
    val containerColor = when {
        isRequiredFixed -> Color(0xFFF0F7FF) // Very light blue
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
        else -> Color.White
    }
    
    val borderWidth = if (isSelected && !isRequiredFixed) 2.dp else 1.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelectable) Modifier.clickable { onClick() }
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(80.dp)) {
                val imageUrl = remember(menuItem.imgUrl) { dishImageAbsoluteUrl(menuItem.imgUrl) }
                val enlargeHint = stringResource(R.string.menu_dish_image_enlarge_hint_a11y)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF5F5F5))
                        .then(
                            if (imageUrl != null && onDishImageClick != null) {
                                Modifier.clickable(
                                    onClickLabel = enlargeHint,
                                    onClick = onDishImageClick,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUrl != null) {
                        SubcomposeAsyncImage(
                            model = imageUrl,
                            contentDescription = stringResource(
                                R.string.menu_dish_image_a11y,
                                menuItem.name
                            ),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loading = {
                                Text("\uD83C\uDF72", style = MaterialTheme.typography.headlineMedium)
                            },
                            error = {
                                Text("\uD83C\uDF72", style = MaterialTheme.typography.headlineMedium)
                            }
                        )
                    } else {
                        Text("\uD83C\uDF72", style = MaterialTheme.typography.headlineMedium)
                    }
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
                if (!isPricePerComplex && dishPriceText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dishPriceText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (adminQuantity != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onDecreaseAdminQuantity,
                        enabled = adminQuantityControlsEnabled && adminQuantity > 0
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = stringResource(R.string.menu_decrease_quantity)
                        )
                    }
                    if (adminQuantityControlsEnabled) {
                        AdminQuantityField(
                            quantity = adminQuantity,
                            onQuantityChange = onAdminQuantityChange
                        )
                    } else {
                        // Read-only meal (ordered / past deadline): plain text, nothing to edit.
                        Text(
                            text = adminQuantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onIncreaseAdminQuantity,
                        enabled = adminQuantityControlsEnabled
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.menu_increase_quantity)
                        )
                    }
                }
            } else if (isSelectable) {
                RadioButton(
                    selected = isSelected,
                    onClick = null
                )
            }
        }
    }
}

/**
 * Centered numeric input for the dish stepper. Styled like the plain number it replaced:
 * no Material underline, container or placeholder.
 *
 * [quantity] stays the single source of truth — the field holds text only while the user is
 * actually typing, so +/- taps, reloads and order placement show up in the same composition
 * instead of a frame later.
 */
@Composable
private fun AdminQuantityField(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var typedText by remember { mutableStateOf<String?>(null) }
    val text = typedText ?: quantity.toString()

    val commitTypedQuantity = {
        val pending = typedText
        typedText = null
        if (pending != null) {
            // An empty field commits as 0; the text is digits-only, so this never throws.
            val committed = pending.toIntOrNull() ?: 0
            if (committed != quantity) onQuantityChange(committed)
        }
    }

    val quantityTextStyle = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )

    Box(contentAlignment = Alignment.Center) {
        // Invisible sizer: the field is exactly as wide as its digits (plus cursor room), so long
        // values stay fully visible at any font scale, the way the plain number was.
        Text(
            text = text.padStart(MIN_ADMIN_QUANTITY_DIGITS, '0'),
            style = quantityTextStyle,
            maxLines = 1,
            modifier = Modifier
                .alpha(0f)
                .padding(horizontal = 4.dp)
        )
        BasicTextField(
            value = text,
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }.take(MAX_ADMIN_QUANTITY_DIGITS)
                typedText = digits
                digits.toIntOrNull()?.let { typed ->
                    if (typed != quantity) onQuantityChange(typed)
                }
            },
            modifier = Modifier
                .matchParentSize()
                .onFocusChanged { focusState -> if (!focusState.isFocused) commitTypedQuantity() },
            textStyle = quantityTextStyle,
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    commitTypedQuantity()
                    focusManager.clearFocus()
                }
            ),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.Center) { innerTextField() }
            }
        )
    }
}

enum class EatingStatus {
    ORDERED_EDITABLE,
    NOT_ORDERED_OPEN,
    ORDERED_LOCKED,
    NOT_ORDERED_LOCKED,
    NO_DEADLINE
}

@Composable
private fun formatDeadlineWhenPhrase(deadlineAt: LocalDateTime): String {
    val timeStr = remember(deadlineAt) {
        deadlineAt.format(DateTimeFormatter.ofPattern("HH:mm"))
    }
    val deadlineDate = deadlineAt.toLocalDate()
    val today = LocalDate.now()
    val tomorrow = today.plusDays(1)
    val dateStr = remember(deadlineDate) {
        deadlineDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }
    return when (deadlineDate) {
        today -> stringResource(R.string.menu_deadline_when_today, timeStr)
        tomorrow -> stringResource(R.string.menu_deadline_when_tomorrow, timeStr)
        else -> stringResource(R.string.menu_deadline_when_other, dateStr, timeStr)
    }
}

@Composable
fun EatingStatusBanner(
    isOrdered: Boolean,
    isDeadlinePassed: Boolean,
    deadlineAt: LocalDateTime?,
    modifier: Modifier = Modifier
) {
    val status = when {
        deadlineAt == null -> EatingStatus.NO_DEADLINE
        isDeadlinePassed && isOrdered -> EatingStatus.ORDERED_LOCKED
        isDeadlinePassed && !isOrdered -> EatingStatus.NOT_ORDERED_LOCKED
        isOrdered -> EatingStatus.ORDERED_EDITABLE
        else -> EatingStatus.NOT_ORDERED_OPEN
    }

    val whenPhrase = if (deadlineAt != null) {
        formatDeadlineWhenPhrase(deadlineAt)
    } else {
        ""
    }

    val containerColor: Color
    val contentColor: Color
    val icon: ImageVector
    val text: String

    when (status) {
        EatingStatus.ORDERED_EDITABLE -> {
            containerColor = Color(0xFFE8F5E9)
            contentColor = Color(0xFF2E7D32)
            icon = Icons.Default.EditNote
            text = stringResource(R.string.menu_deadline_ordered_editable, whenPhrase)
        }
        EatingStatus.NOT_ORDERED_OPEN -> {
            containerColor = Color(0xFFFFF8E1)
            contentColor = Color(0xFFF57F17)
            icon = Icons.Default.Schedule
            text = stringResource(R.string.menu_deadline_not_ordered, whenPhrase)
        }
        EatingStatus.ORDERED_LOCKED -> {
            containerColor = Color(0xFFE8F5E9)
            contentColor = Color(0xFF558B2F)
            icon = Icons.Default.Lock
            text = stringResource(R.string.menu_deadline_ordered_locked)
        }
        EatingStatus.NOT_ORDERED_LOCKED -> {
            containerColor = Color(0xFFFFEBEE)
            contentColor = Color(0xFFC62828)
            icon = Icons.Outlined.ErrorOutline
            text = stringResource(R.string.menu_deadline_not_ordered_locked)
        }
        EatingStatus.NO_DEADLINE -> {
            containerColor = Color(0xFFE8F5E9)
            contentColor = Color(0xFF2E7D32)
            icon = Icons.Default.CheckCircle
            text = stringResource(R.string.menu_deadline_no_limit)
        }
    }

    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(300),
        label = "bannerBg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = animatedContainerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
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
                groupNameFromApi = "1-А",
                schoolName = "Ліцей Ольгинський",
                onClick = {}
            )
            EaterCard(
                eater = Eater(2, "Ivan", "Doe", "J", 3, 1, false),
                groupNameFromApi = "1-Б",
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
                totalAmountText = "150,50 грн",
                selectedItemsCount = 3,
                canConfirm = true,
                isOrdered = false,
                canModifyOrder = true,
                canPlaceOrder = true,
                onConfirm = {},
                onSkip = {}
            )
            OrderSummaryBar(
                totalAmountText = "150,50 грн",
                selectedItemsCount = 3,
                canConfirm = true,
                isOrdered = true,
                canModifyOrder = true,
                canPlaceOrder = false,
                canEditOrder = true,
                onEditOrder = {},
                onConfirm = {},
                onSkip = {}
            )
            OrderSummaryBar(
                totalAmountText = "0,00 грн",
                selectedItemsCount = 0,
                canConfirm = false,
                isOrdered = false,
                canModifyOrder = false,
                canPlaceOrder = false,
                onConfirm = {},
                onSkip = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EatingStatusBannerPreview() {
    val todayAt10 = LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 0))
    AsparagusTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EatingStatusBanner(isOrdered = true, isDeadlinePassed = false, deadlineAt = todayAt10)
            EatingStatusBanner(isOrdered = false, isDeadlinePassed = false, deadlineAt = todayAt10)
            EatingStatusBanner(isOrdered = true, isDeadlinePassed = true, deadlineAt = todayAt10)
            EatingStatusBanner(isOrdered = false, isDeadlinePassed = true, deadlineAt = todayAt10)
            EatingStatusBanner(isOrdered = false, isDeadlinePassed = false, deadlineAt = null)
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
                priceText = "15,00 грн",
                onClick = {}
            )
            TablewareCard(
                tablewareItem = TablewareItem(2, "Без пакування", 0.0, 0.0),
                isSelected = false,
                priceText = stringResource(R.string.menu_tableware_included),
                showRadio = false,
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
                dishPriceText = "45,00 грн",
                onClick = {}
            )
            DishCard(
                menuItem = MenuItem(2, "Каша гречана", null, 2, 1, 1, 0.0, 2000.0, null, "150 г"),
                measureDisplay = "150 г",
                isSelectable = true,
                isSelected = false,
                isPricePerComplex = false,
                dishPriceText = "20,00 грн",
                onClick = {}
            )
            DishCard(
                menuItem = MenuItem(3, "Комплексний обід", "Борщ, каша, котлета, компот", 3, 1, 1, 12000.0, 0.0, null, "1 порція"),
                measureDisplay = "1 порція",
                isSelectable = false,
                isSelected = true,
                isPricePerComplex = true,
                dishPriceText = "",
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