package com.masjidassunnah.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The single source of truth for colour — the `designmd/DESIGN.md` §3 palette,
 * verbatim. No value outside this file may appear in the UI.
 *
 * Roles per the document:
 * - `primary` (#0f4a36) — accents, secondary text accents, subtle backgrounds
 * - `primary-strong` (#06140f) — dark backgrounds, strong text, CTA text
 * - `accent-gold` (#c7a84b) — primary CTA backgrounds, active, highlight
 * - `surface` (#f7f9f6) — cards; `background` (#ffffff) — page
 * - `neutral-light` / `neutral-lighter` — subtle background variations
 */
object Brand {
    /** `#0f4a36` — primary. */
    val Green = Color(0xFF0F4A36)

    /** `#06140f` — primary-strong: dark sections, dark buttons, CTA text. */
    val GreenDeep = Color(0xFF06140F)

    /** `#e4efe9` — neutral-light: washes behind selected/tinted surfaces. */
    val Mist = Color(0xFFE4EFE9)

    /** `#eef1ee` — neutral-lighter. */
    val NeutralLighter = Color(0xFFEEF1EE)

    val Surface = Color.White
    /** `#f7f9f6` — surface: card backgrounds, section separators. */
    val Slab = Color(0xFFF7F9F6)

    /** `#0a0a0a` — main text. */
    val Ink = Color(0xFF0A0A0A)
    /** `#3a3f3c` — secondary text (doc §4: 10.74:1 on white). */
    val InkSoft = Color(0xFF3A3F3C)
    /** `#6b7d72` — descriptions and inactive states. */
    val Muted = Color(0xFF6B7D72)

    /** `#e5e7eb` — dividers and input borders. */
    val Line = Color(0xFFE5E7EB)

    /** `#c7a84b` — accent-gold: primary CTAs, active states, highlights. */
    val Gold = Color(0xFFC7A84B)

    /** The dark band: primary-strong, alias of [GreenDeep]. */
    val Deep = GreenDeep
    val DeepSoft = Green
    /** Warm alt-sections sit on surface, per the palette. */
    val Cream = Color(0xFFF7F9F6)
    val GoldSoft = NeutralLighter

    /** Text laid over dark or gold surfaces. */
    val OnGreen = Color.White
    val OnGreenDim = Color.White.copy(alpha = 0.72f)
}
