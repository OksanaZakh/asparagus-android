package com.catering.asparagus.app.ui.screens.menu

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import kotlin.math.min
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.util.dishImageAbsoluteUrl

data class EnlargedDishImage(
    val imgUrl: String?,
    val dishName: String,
)

@Composable
fun DishImagePreviewOverlay(
    enlargedImage: EnlargedDishImage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageUrl = remember(enlargedImage) {
        enlargedImage?.let { dishImageAbsoluteUrl(it.imgUrl) }
    }
    val visible = enlargedImage != null && imageUrl != null

    BackHandler(enabled = visible, onBack = onDismiss)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)),
        exit = fadeOut(animationSpec = tween(200)),
        modifier = modifier.fillMaxSize(),
    ) {
        val dishName = enlargedImage?.dishName.orEmpty()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            imageUrl?.let { url ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val density = LocalDensity.current
                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    SubcomposeAsyncImage(
                        model = url,
                        contentDescription = stringResource(
                            R.string.menu_dish_image_a11y,
                            dishName,
                        ),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        loading = {
                            Text("\uD83C\uDF72", style = MaterialTheme.typography.displayMedium)
                        },
                        error = {
                            Text("\uD83C\uDF72", style = MaterialTheme.typography.displayMedium)
                        },
                        success = { state ->
                            val painter = state.painter
                            val srcWidth = painter.intrinsicSize.width
                            val srcHeight = painter.intrinsicSize.height
                            val fittedSize = with(density) {
                                if (srcWidth > 0f && srcHeight > 0f) {
                                    val scale = min(
                                        availableWidth.toPx() / srcWidth,
                                        availableHeight.toPx() / srcHeight,
                                    )
                                    DpSize(
                                        width = (srcWidth * scale).toDp(),
                                        height = (srcHeight * scale).toDp(),
                                    )
                                } else {
                                    DpSize(availableWidth, availableHeight)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(fittedSize)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                            ) {
                                Image(
                                    painter = painter,
                                    contentDescription = stringResource(
                                        R.string.menu_dish_image_a11y,
                                        dishName,
                                    ),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit,
                                )
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .background(Color.Black.copy(alpha = 0.4f), CircleShape),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(
                                            R.string.menu_dish_image_close_a11y,
                                        ),
                                        tint = Color.White,
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DishImagePreviewOverlayPreview() {
    AsparagusTheme {
        DishImagePreviewOverlay(
            enlargedImage = EnlargedDishImage(
                imgUrl = "/storage/obolon/dishes/sample.png",
                dishName = "Борщ український",
            ),
            onDismiss = {},
        )
    }
}
