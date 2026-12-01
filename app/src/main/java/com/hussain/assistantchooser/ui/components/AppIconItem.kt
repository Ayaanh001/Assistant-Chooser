package com.hussain.assistantchooser.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.layout.fillMaxWidth
import com.hussain.assistantchooser.core.AssistantApp
import com.hussain.assistantchooser.core.OverlayIconSize

@Composable
fun AppIconItem(
    app: AssistantApp,
    showAppName: Boolean,
    themedIcons: Boolean,
    haptic: HapticFeedback,
    gridColumns: Int = 4,
    iconSize: OverlayIconSize = OverlayIconSize.MEDIUM,
    textSizeSp: Float = 11f,
    onClick: () -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.primaryContainer.toArgb()
    val foregroundColor = MaterialTheme.colorScheme.onPrimaryContainer.toArgb()

    val bitmap = remember(app.packageName, themedIcons, backgroundColor, foregroundColor) {
        if (themedIcons) {
            app.getThemedIconBitmap(backgroundColor, foregroundColor) ?: app.iconBitmap
        } else {
            app.iconBitmap
        }
    }
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed         by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue   = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessHigh
        ),
        label = "appItemScale"
    )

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication        = ripple(bounded = false, radius = iconDp / 2 + 8.dp),
                onClick           = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(
                vertical   = if (showAppName) 4.dp else 8.dp,
                horizontal = 2.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            bitmap             = imageBitmap,
            contentDescription = app.name,
            modifier           = Modifier
                .size(iconDp)
                .clip(CircleShape)
        )
        if (showAppName) {
            Spacer(Modifier.height(4.dp))
            Text(
                text      = app.name,
                style     = MaterialTheme.typography.labelSmall.copy(
                    fontSize   = textSizeSp.sp,
                    lineHeight = (textSizeSp + 3f).sp
                ),
                color     = MaterialTheme.colorScheme.onSurface,
                maxLines  = 2,
                overflow  = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
            )
        }
    }
}
