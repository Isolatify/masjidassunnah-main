package com.masjidassunnah.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.EventDisplay
import com.masjidassunnah.app.data.EventTime
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.PrimaryButton
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.components.SkeletonBlock
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.ui.theme.Brand

private const val HERO_HEIGHT = 232

/**
 * Full-screen host for [EventDetailScreen]: slides up over whatever tab opened
 * it and stays mounted through the exit so the dismissal animates.
 */
@Composable
fun DetailOverlay(
    display: EventDisplay?,
    onClose: () -> Unit,
    onRegister: (String) -> Unit,
    viewModel: AppViewModel? = null,
) {
    var retained by remember { mutableStateOf(display) }
    if (display != null) retained = display

    AnimatedVisibility(
        visible = display != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = Modifier.zIndex(10f),
    ) {
        retained?.let {
            EventDetailScreen(display = it, onClose = onClose, onRegister = onRegister)
        }
    }
}

/**
 * The native detail screen behind **View Details** / **View recap**.
 *
 * The website sends people to an event page; the app renders the same
 * information natively so that nothing but a **Register** tap ever leaves the
 * app. Register is the single outbound affordance, opened in the Custom Tab.
 */
@Composable
fun EventDetailScreen(
    display: EventDisplay,
    onClose: () -> Unit,
    onRegister: (String) -> Unit,
) {
    val registerUrl = registerUrlFor(display)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brand.Surface)
            .zIndex(10f),
    ) {
        topBar(onClose)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            hero(display)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                titleBlock(display)
                descriptionBlock(display)
                detailsCard(display)
            }

            Spacer(Modifier.height(28.dp))
        }

        if (registerUrl != null) {
            registerBar(display, registerUrl, onRegister)
        }
    }
}

// MARK: - Top bar

@Composable
private fun topBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brand.Surface)
            // Clears the status bar / camera cutout, so Close is always touchable.
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Brand.Slab, CircleShape)
                .semantics { contentDescription = "Close" }
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Lucide.X,
                contentDescription = null,
                tint = Brand.Ink,
                modifier = Modifier.size(16.dp),
            )
        }

        Spacer(Modifier.weight(1f))
        Text(
            text = "Event",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Brand.Ink,
        )
        Spacer(Modifier.weight(1f))

        // Balances the close button so the title sits optically centred.
        Spacer(Modifier.size(36.dp))
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Brand.Line),
    )
}

// MARK: - Hero

@Composable
private fun hero(display: EventDisplay) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HERO_HEIGHT.dp),
    ) {
        val url = display.imageUrl
        if (url.isNullOrBlank()) {
            HeroPlaceholder(Modifier.fillMaxSize())
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading ->
                        SkeletonBlock(height = HERO_HEIGHT.dp, radius = 0.dp)

                    is AsyncImagePainter.State.Error -> HeroPlaceholder(Modifier.fillMaxSize())
                    else -> Image(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }

        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 20.dp),
        ) { AudienceBadge(display.badge) }

        if (display.isPast) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 20.dp, top = 20.dp),
            ) { EndedBadge() }
        }
    }
}

@Composable
private fun HeroPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Brand.Slab)) {
        Calligraphy(
            modifier = Modifier.fillMaxSize(),
            tint = Brand.Green,
            opacity = 0.07f,
            spacing = 56f,
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Lucide.CalendarDays,
                contentDescription = null,
                tint = Brand.Muted,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

// MARK: - Text

@Composable
private fun titleBlock(display: EventDisplay) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = display.title,
            fontSize = 27.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.5).sp,
            color = Brand.Ink,
            lineHeight = 34.sp,
        )

        val recurring = EventTime.recurringLabel(
            display.event,
            display.event.datesJson?.firstOrNull(),
        )
        if (recurring != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Lucide.Repeat,
                    contentDescription = null,
                    tint = Brand.Green,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = recurring,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Brand.Green,
                )
            }
        }
    }
}

@Composable
private fun descriptionBlock(display: EventDisplay) {
    val description = display.description
    Text(
        text = if (!description.isNullOrBlank()) {
            description
        } else {
            "Details for this event will be published closer to the date. " +
                "Follow the masjid's social media for updates."
        },
        fontSize = 16.sp,
        color = if (!description.isNullOrBlank()) Brand.InkSoft else Brand.Muted,
        lineHeight = 25.sp,
    )
}

// MARK: - Details

@Composable
private fun detailsCard(display: EventDisplay) {
    Card(padding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionLabel(text = "Details")

            DetailRow(icon = Lucide.CalendarDays, label = "When", value = display.displayDate)

            val location = display.location
            if (!location.isNullOrBlank()) {
                DetailRow(icon = Lucide.MapPin, label = "Where", value = location)
            }

            DetailRow(icon = Lucide.Users, label = "Who", value = display.badge.label)

            DetailRow(
                icon = Lucide.Banknote,
                label = "Cost",
                value = if (display.isFree) "Free" else (display.event.cost ?: "Free"),
            )
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$label: $value" },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brand.Green,
            modifier = Modifier.size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
                color = Brand.Muted,
            )
            Text(
                text = value,
                fontSize = 15.sp,
                color = Brand.Ink,
                lineHeight = 21.sp,
            )
        }
    }
}

// MARK: - Register

/** The only reason the app ever opens a browser. */
private fun registerUrlFor(display: EventDisplay): String? {
    if (display.isPast || !display.hasRegisterOption) return null
    return display.registrationURL
}

@Composable
private fun registerBar(display: EventDisplay, url: String, onRegister: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brand.Surface),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brand.Line),
        )
        PrimaryButton(
            text = "Register",
            onClick = { onRegister(url) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentDescription = "Register for ${display.title}",
        )
        // Clears the gesture bar — with the tab bar hidden while the detail
        // screen is open, the Register control has the bottom edge to itself.
        Spacer(Modifier.navigationBarsPadding())
    }
}
