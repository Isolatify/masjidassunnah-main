package com.masjidassunnah.app.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.state.Tab
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.ScreenHeader
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics
import com.masjidassunnah.app.ui.theme.Motion

/**
 * Settings — profile, working preferences and the roadmap below them. The
 * greeting name, reduce-motion and haptics switches are all live: they change
 * the app immediately and persist.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AppViewModel, bottomPadding: Dp) {
    val context = LocalContext.current
    val version = remember {
        runCatching {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val name = info.versionName ?: "1.0"
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            "$name ($code)"
        }.getOrDefault("1.0 (1)")
    }

    var editingName by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = Tab.SETTINGS.title,
            subtitle = "Personalise the app and manage what it shows you.",
        )

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Metrics.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Metrics.SectionGap),
            ) {
                Spacer(Modifier.height(10.dp))

                profileSection(
                    greeting = viewModel.greeting,
                    firstName = viewModel.firstName,
                    onEditName = { editingName = true },
                )

                preferencesSection()

                upcomingSection()

                aboutSection(version = version)

                Spacer(Modifier.height(bottomPadding))
            }
        }
    }

    if (editingName) {
        NameDialog(
            initial = viewModel.firstName,
            onDismiss = { editingName = false },
            onSave = { value ->
                viewModel.saveDisplayName(value)
                editingName = false
            },
        )
    }
}

// MARK: - Name editor

@Composable
private fun NameDialog(
    initial: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .clip(shape)
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Greeting name",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
            )
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.take(24) },
                singleLine = true,
                label = { Text("Name shown on Home") },
                placeholder = { Text("e.g. Yusuf") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSave(value.trim()) }),
                textStyle = TextStyle(fontFamily = AppFonts.Outfit, fontSize = 17.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Brand.Green,
                    focusedLabelColor = Brand.Green,
                    cursorColor = Brand.Green,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "Home greets you as “Salaam, $value”.",
                fontSize = 13.sp,
                color = Brand.Muted,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Brand.InkSoft, fontSize = 15.sp)
                }
                TextButton(onClick = { onSave(value.trim()) }) {
                    Text(
                        text = "Save",
                        color = Brand.Green,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// MARK: - Profile

@Composable
private fun profileSection(
    greeting: String,
    firstName: String,
    onEditName: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Profile")

        Card(padding = 0.dp) {
            SettingsRow(
                icon = Lucide.UserRound,
                title = "Greeting name",
                subtitle = "Home opens with “$greeting”",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = firstName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Brand.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 96.dp),
                        )
                        Icon(
                            imageVector = Lucide.ChevronRight,
                            contentDescription = null,
                            tint = Brand.Muted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
                onClick = onEditName,
            )
        }
    }
}

// MARK: - Preferences (live)

@Composable
private fun preferencesSection() {
    // Local mirrors so the switches flip instantly; Motion persists them.
    var reduceOn by remember { mutableStateOf(Motion.userReduce) }
    var hapticsOn by remember { mutableStateOf(Motion.haptics) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Preferences")

        Card(padding = 0.dp) {
            SettingsRow(
                icon = Lucide.RefreshCw,
                title = "Reduce animations",
                subtitle = "Entrances snaps, no roll or bounce — still honours the system setting",
                trailing = {
                    AppSwitch(
                        checked = reduceOn,
                        onCheckedChange = {
                            reduceOn = it
                            Motion.setUserReduceMotion(it)
                        },
                    )
                },
                onClick = {
                    val next = !reduceOn
                    reduceOn = next
                    Motion.setUserReduceMotion(next)
                },
            )

            RowDivider()

            SettingsRow(
                icon = Lucide.Hand,
                title = "Haptic feedback",
                subtitle = "Gentle ticks when you switch tabs",
                trailing = {
                    AppSwitch(
                        checked = hapticsOn,
                        onCheckedChange = {
                            hapticsOn = it
                            Motion.setHapticsEnabled(it)
                        },
                    )
                },
                onClick = {
                    val next = !hapticsOn
                    hapticsOn = next
                    Motion.setHapticsEnabled(next)
                },
            )
        }
    }
}

@Composable
private fun AppSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = Brand.Green,
            checkedThumbColor = Color.White,
            uncheckedTrackColor = Brand.Slab,
            uncheckedBorderColor = Brand.Line,
        ),
        modifier = Modifier.size(width = 46.dp, height = 28.dp),
    )
}

// MARK: - Upcoming settings

@Composable
private fun upcomingSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "More settings")

        Card(padding = 0.dp) {
            SettingsRow(
                icon = Lucide.BellRing,
                title = "Prayer reminders",
                subtitle = "A gentle nudge before Athan and Iqama",
                trailing = { SoonTag() },
            )

            RowDivider()

            SettingsRow(
                icon = Lucide.MoonStar,
                title = "Appearance",
                subtitle = "Light and dark themes",
                trailing = { SoonTag() },
            )

            RowDivider()

            SettingsRow(
                icon = Lucide.Type,
                title = "Text size",
                subtitle = "Larger, easier-to-read prayer times",
                trailing = { SoonTag() },
            )

            RowDivider()

            SettingsRow(
                icon = Lucide.WifiOff,
                title = "Offline & data",
                subtitle = "Manage cached prayer times and events",
                trailing = { SoonTag() },
            )
        }
    }
}

// MARK: - About

@Composable
private fun aboutSection(version: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "About")

        Card(padding = 0.dp) {
            SettingsRow(
                icon = Lucide.Landmark,
                title = "Masjid As-Sunnah",
                subtitle = "Lakemba NSW 2195, Australia",
                trailing = { Spacer(Modifier.size(1.dp)) },
            )

            RowDivider()

            SettingsRow(
                icon = Lucide.Info,
                title = "Version",
                subtitle = "Prayer times by Masjidbox · Events by the masjid",
                trailing = {
                    Text(
                        text = version,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Brand.Muted,
                    )
                },
            )
        }
    }
}

// MARK: - Pieces

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null,
) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick,
                )
            } else Modifier,
        )
        .padding(horizontal = 16.dp, vertical = 16.dp)
        .semantics { contentDescription = "$title. $subtitle" }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brand.Mist),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Brand.Green,
                modifier = Modifier.size(18.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = Brand.Muted,
                lineHeight = 18.sp,
            )
        }

        trailing()
    }
}

@Composable
private fun SoonTag() {
    Text(
        text = "SOON",
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        color = Brand.Green,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Brand.Mist)
            .border(1.dp, Brand.Green.copy(alpha = 0.25f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
private fun RowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Brand.Line),
    )
}
