package com.masjidassunnah.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.masjidassunnah.app.ui.theme.LocalReduceMotion
import com.masjidassunnah.app.ui.theme.Motion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A gentle rise-and-fade entrance, staggered by [index] so a screen's sections
 * land one after another instead of appearing as a wall.
 *
 * Runs once per tab visit — `rememberSaveable` keeps it from replaying every
 * time the user flips back to a tab they have already seen. Collapses to a
 * no-op under the system reduce-motion setting.
 */
@Composable
fun Modifier.entrance(index: Int = 0): Modifier {
    val reduce = LocalReduceMotion.current
    var hasShown by rememberSaveable { mutableStateOf(reduce) }

    if (reduce) return this

    val alpha = remember { Animatable(if (hasShown) 1f else 0f) }
    val lift = remember { Animatable(if (hasShown) 0f else 20f) }
    LaunchedEffect(Unit) {
        if (hasShown) return@LaunchedEffect
        hasShown = true
        delay(index * 80L)
        launch { alpha.animateTo(1f, Motion.easeOut(420)) }
        launch { lift.animateTo(0f, Motion.spring(stiffness = 300f)) }
    }

    return graphicsLayer {
        this.alpha = alpha.value
        translationY = lift.value
    }
}
