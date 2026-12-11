package com.example.android_custom_toast.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android_custom_toast.R

/**
 * Draws [CustomToast] inside the calling window.
 *
 * Place this once, above the screen content, so the card sits on top and still receives
 * the navigation bar, display cutout, and IME insets. The card keeps the old measurements:
 * 10dp padding, 200dp minimum width, and a maximum of the window width minus 100dp.
 * Large windows stop at 440dp so a tablet does not stretch one line across the panel.
 */
@Composable
fun CustomToastHost(modifier: Modifier = Modifier) {
    val message by CustomToast.current.collectAsStateWithLifecycle()
    var displayed by remember { mutableStateOf("") }
    SideEffect {
        val visible = message
        if (visible != null) displayed = visible.text
    }
    val text = message?.text ?: displayed

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(bottom = 64.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val maxCard = toastMaxWidth(maxWidth)
        val minCard = minOf(200.dp, maxCard)
        AnimatedVisibility(
            visible = message != null && text.isNotEmpty(),
            enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 3 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 3 },
        ) {
            CustomToastCard(
                text = text,
                minWidth = minCard,
                maxWidth = maxCard,
                onDismiss = CustomToast::dismiss,
            )
        }
    }
}

private fun toastMaxWidth(windowWidth: Dp): Dp {
    val proposed = windowWidth - 100.dp
    return if (proposed < 160.dp) {
        (windowWidth - 32.dp).coerceAtLeast(120.dp)
    } else {
        minOf(proposed, 440.dp)
    }
}

@Composable
private fun CustomToastCard(
    text: String,
    minWidth: Dp,
    maxWidth: Dp,
    onDismiss: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val container = if (dark) Color(0xFF2C2C2C) else Color(0xFFE4E4E4)
    val border = if (dark) Color(0xFF6E6E6E) else Color(0xFFB5B5B5)
    val content = if (dark) Color(0xFFF3F3F3) else Color(0xFF111111)

    Surface(
        modifier = Modifier
            .widthIn(min = minWidth, max = maxWidth)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.dismiss_toast),
                onClick = onDismiss,
            ),
        shape = RoundedCornerShape(8.dp),
        color = container,
        contentColor = content,
        tonalElevation = 0.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, border),
    ) {
        Text(
            text = text,
            modifier = Modifier
                .widthIn(min = minWidth, max = maxWidth)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
