package com.masjidassunnah.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.R
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics

/**
 * The green band every tab opens with. It runs edge-to-edge and behind the
 * status bar, so the light status-bar content always sits on brand green.
 */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    /** Small gold label above the title — the page hero's eyebrow. */
    eyebrow: String? = null,
    /** `true` only on Home, where logo **B** replaces the title. */
    showsLogo: Boolean = false,
    /** Drawn behind the header as a quiet texture. */
    textured: Boolean = false,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brand.Green),
    ) {
        if (textured) {
            Calligraphy(
                modifier = Modifier.matchParentSize(),
                tint = Color.White,
                opacity = 0.07f,
                spacing = 58f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .padding(start = Metrics.ScreenPadding, end = Metrics.ScreenPadding)
                .padding(top = topInset + 4.dp, bottom = 16.dp),
        ) {
            if (showsLogo) {
                LogoLockup()
            } else {
                // PageHero: gold eyebrow, wide-tracked, then the display title.
                if (eyebrow != null) {
                    Text(
                        text = eyebrow.uppercase(),
                        fontFamily = AppFonts.Inter,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 3.5.sp,
                        color = Brand.Gold,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                Text(
                    text = title,
                    fontSize = if (eyebrow == null) 27.sp else 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.75).sp,
                    color = Brand.OnGreen,
                    modifier = Modifier.semantics { heading() },
                )
            }

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Brand.OnGreenDim,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** Logo **B** — the white lockup, used nowhere else. */
@Composable
private fun LogoLockup() {
    val painter = painterResource(R.drawable.logo_lockup_white)
    val intrinsic = painter.intrinsicSize
    val ratio = if (intrinsic.width > 0f && intrinsic.height > 0f) {
        intrinsic.width / intrinsic.height
    } else {
        4.6f
    }

    Image(
        painter = painter,
        contentDescription = "Masjid As-Sunnah",
        modifier = Modifier
            .height(30.dp)
            .width((30.dp * ratio)),
        contentScale = ContentScale.Fit,
    )
}
