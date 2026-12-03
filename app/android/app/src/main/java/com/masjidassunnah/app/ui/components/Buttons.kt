package com.masjidassunnah.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Elevation
import com.masjidassunnah.app.ui.theme.LocalReduceMotion
import com.masjidassunnah.app.ui.theme.Motion

private val Capsule = RoundedCornerShape(50)

/**
 * The document's two filled CTAs: `GOLD` is Button Primary (`accent-gold` bg,
 * `primary-strong` label, gold-md glow) and `GREEN` is Button Secondary
 * (`primary-strong` bg, white label). One or two prominent per view.
 */
enum class ButtonStyle { GREEN, GOLD }

/** Press-to-scale feedback, collapsed to nothing under reduce-motion. */
@Composable
private fun Modifier.pressScale(pressed: Boolean): Modifier {
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 0.97f else 1f,
        animationSpec = Motion.easeOut(200),
        label = "pressScale",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * The filled pill: Outfit 14/500, pill radius, `12×24` padding (compact
 * `10×16`), a visible press state — §9 Button Primary / Secondary.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    style: ButtonStyle = ButtonStyle.GREEN,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    contentDescription: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val isGold = style == ButtonStyle.GOLD

    Button(
        onClick = onClick,
        modifier = modifier
            .pressScale(pressed)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        interactionSource = interaction,
        shape = Capsule,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isGold) Brand.Gold else Brand.GreenDeep,
            contentColor = if (isGold) Brand.GreenDeep else Color.White,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isGold) Elevation.MD.dp else Elevation.SM.dp,
            pressedElevation = Elevation.MD.dp,
            disabledElevation = Elevation.SM.dp,
        ),
        contentPadding = PaddingValues(
            horizontal = if (compact) 16.dp else 24.dp,
            vertical = if (compact) 10.dp else 12.dp,
        ),
    ) {
        leading?.invoke()
        Text(
            text = text,
            fontFamily = AppFonts.Outfit,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
        trailing?.invoke()
    }
}

/** Outlined pill for secondary actions: `primary` border and label. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.pressScale(pressed),
        interactionSource = interaction,
        shape = Capsule,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.Green),
        border = BorderStroke(1.dp, Brand.Green),
        contentPadding = PaddingValues(
            horizontal = if (compact) 16.dp else 24.dp,
            vertical = if (compact) 10.dp else 12.dp,
        ),
    ) {
        Text(
            text = text,
            fontFamily = AppFonts.Outfit,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Brand.Green,
        )
    }
}

/** The ghost pill used on dark panels: white outline, gold when pressed. */
@Composable
fun GhostOnGreenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val tint = if (pressed) Brand.Gold else Color.White

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.pressScale(pressed),
        interactionSource = interaction,
        shape = Capsule,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tint),
        border = BorderStroke(1.dp, if (pressed) Brand.Gold else Color.White.copy(alpha = 0.5f)),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text(
            text = text,
            fontFamily = AppFonts.Outfit,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = tint,
        )
    }
}
