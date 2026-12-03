package com.masjidassunnah.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.R
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Motion

/**
 * Splash: brand green under the calligraphy texture, the white square-Kufic
 * monogram rising into place, and a slim gold progress hairline at the very
 * bottom. No body copy — the mark and the colour are the whole message.
 */
@Composable
fun LoadingScreen() {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = Motion.easeOut(700),
        label = "splashAlpha",
    )
    val lift by animateFloatAsState(
        targetValue = if (appeared) 0f else 14f,
        animationSpec = Motion.easeOut(700),
        label = "splashLift",
    )
    val grow by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.94f,
        animationSpec = Motion.easeOut(900),
        label = "splashGrow",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brand.Green),
    ) {
        // The calligraphy wash: white strokes from the masjid's own texture.
        Calligraphy(
            modifier = Modifier.fillMaxSize(),
            tint = Color.White,
            opacity = 0.10f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))

            Image(
                painter = painterResource(R.drawable.logo_mark),
                contentDescription = "Masjid As-Sunnah",
                modifier = Modifier
                    .size(118.dp)
                    .scale(grow)
                    .alpha(alpha)
                    .offset(y = lift.dp),
                contentScale = ContentScale.Fit,
            )

            Spacer(Modifier.height(26.dp))

            Text(
                text = "MASJID AS-SUNNAH",
                fontFamily = AppFonts.Inter,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.2.sp,
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.alpha(alpha),
            )

            Spacer(Modifier.weight(1f))

            // Static gold progress hairline, per the loading spec.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 40.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .alpha(0.25f)
                        .background(Color.White),
                )
                Box(
                    Modifier
                        .width(96.dp)
                        .height(2.dp)
                        .alpha(alpha)
                        .background(Brand.Gold),
                )
            }
        }
    }
}
