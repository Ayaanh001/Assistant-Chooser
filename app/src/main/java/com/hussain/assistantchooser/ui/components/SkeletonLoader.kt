package com.hussain.assistantchooser.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hussain.assistantchooser.core.OverlayIconSize

/**
 * A shimmer brush that sweeps left-to-right continuously.
 * Matches Material You surface tones so it blends with any dynamic colour scheme.
 */
@Composable
private fun shimmerBrush(): Brush {
    val base      = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateX by transition.animateFloat(
        initialValue   = -600f,
        targetValue    = 1200f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    return Brush.linearGradient(
        colors      = listOf(base, highlight, base),
        start       = Offset(translateX, 0f),
        end         = Offset(translateX + 600f, 0f)
    )
}

/**
 * A single skeleton row that mirrors AssistantAppRadioCard:
 *   [circle icon]  [name block]        [radio circle]
 *                  [package block]
 */
@Composable
private fun SkeletonCard(
    shape: RoundedCornerShape,
    shimmer: Brush,
    showPackageName: Boolean
) {
    Surface(
        modifier       = Modifier.fillMaxWidth(),
        shape          = shape,
        color          = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.padding(16.dp)
        ) {
            // App icon placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(shimmer, CircleShape)
            )

            Spacer(Modifier.width(16.dp))

            // Name + package placeholders
            Column(Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(14.dp)
                        .background(shimmer, RoundedCornerShape(7.dp))
                )
                if (showPackageName) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .height(10.dp)
                            .background(shimmer, RoundedCornerShape(5.dp))
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Radio button placeholder
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(shimmer, CircleShape)
            )
        }
    }
}

/**
 * Drop-in replacement for the real list while [AppCache] is loading.
 * Dynamically fills available height based on screen display metrics.
 */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    count: Int = -1,
    showPackageName: Boolean = true
) {
    val shimmer = shimmerBrush()
    val cardHeight = if (showPackageName) 82.dp else 68.dp

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableHeight = if (this.maxHeight > 0.dp && this.maxHeight < Dp.Unspecified) this.maxHeight else 500.dp
        val computedCount = ((availableHeight / cardHeight).toInt()).coerceIn(4, 12)
        val itemCount = if (count > 0) count else computedCount

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(itemCount) { i ->
                val shape = when {
                    itemCount == 1 -> RoundedCornerShape(24.dp)
                    i == 0     -> RoundedCornerShape(
                        topStart = 24.dp, topEnd = 24.dp,
                        bottomStart = 8.dp, bottomEnd = 8.dp
                    )
                    i == itemCount - 1 -> RoundedCornerShape(
                        topStart = 8.dp, topEnd = 8.dp,
                        bottomStart = 24.dp, bottomEnd = 24.dp
                    )
                    else -> RoundedCornerShape(8.dp)
                }
                SkeletonCard(
                    shape           = shape,
                    shimmer         = shimmer,
                    showPackageName = showPackageName
                )
            }
        }
    }
}

/**
 * A single grid cell skeleton that mirrors AppIconItem:
 *   [circle icon]
 *   [name block]   ← only when showAppName is true
 */
@Composable
private fun SkeletonGridCell(
    shimmer: Brush,
    showAppName: Boolean,
    gridColumns: Int = 4,
    iconSize: OverlayIconSize = OverlayIconSize.MEDIUM,
    textSizeSp: Float = 11f
) {
    val iconDp = if (gridColumns >= 5) {
        when (iconSize) {
            OverlayIconSize.SMALL -> if (showAppName) 36.dp else 42.dp
            OverlayIconSize.MEDIUM -> if (showAppName) 42.dp else 48.dp
            OverlayIconSize.LARGE -> if (showAppName) 48.dp else 54.dp
        }
    } else {
        when (iconSize) {
            OverlayIconSize.SMALL -> if (showAppName) 38.dp else 44.dp
            OverlayIconSize.MEDIUM -> if (showAppName) 46.dp else 52.dp
            OverlayIconSize.LARGE -> if (showAppName) 54.dp else 60.dp
        }
    }

    val textHeightDp = (textSizeSp * 0.85f).dp.coerceIn(8.dp, 13.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical   = if (showAppName) 4.dp else 8.dp,
                horizontal = 2.dp
            )
    ) {
        Box(
            modifier = Modifier
                .size(iconDp)
                .background(shimmer, CircleShape)
        )
        if (showAppName) {
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(textHeightDp)
                    .background(shimmer, RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(3.dp))
            // Second line to mimic two-line app names
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(textHeightDp)
                    .background(shimmer, RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * Drop-in replacement for the overlay grid while [AppCache] is loading.
 * Shows 2 rows of cells matching [gridColumns], [iconSize], and [textSizeSp].
 */
@Composable
fun SkeletonOverlayGrid(
    count: Int = -1,
    showAppName: Boolean = true,
    gridColumns: Int = 4,
    iconSize: OverlayIconSize = OverlayIconSize.MEDIUM,
    textSizeSp: Float = 11f
) {
    val shimmer = shimmerBrush()
    val gridHorizontalSpacing = if (gridColumns >= 5) 2.dp else 10.dp
    val itemCount = if (count > 0) count else (gridColumns * 2)

    LazyVerticalGrid(
        columns               = GridCells.Fixed(gridColumns),
        modifier              = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
        contentPadding        = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(gridHorizontalSpacing),
        verticalArrangement   = Arrangement.spacedBy(10.dp),
        userScrollEnabled     = false
    ) {
        items(itemCount) {
            SkeletonGridCell(
                shimmer     = shimmer,
                showAppName = showAppName,
                gridColumns = gridColumns,
                iconSize    = iconSize,
                textSizeSp  = textSizeSp
            )
        }
    }
}
