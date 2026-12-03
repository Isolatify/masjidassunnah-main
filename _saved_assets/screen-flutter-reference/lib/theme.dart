import 'package:flutter/material.dart';

/// The display is composed on a fixed 1920×1080 canvas and scaled to whatever
/// screen it lands on, so every proportion is identical on a phone, a kiosk TV
/// or a Raspberry Pi panel.
const double kDesignWidth = 1920;
const double kDesignHeight = 1080;

/// Geometry measured off the reference board (500×281 → ×3.84):
/// strip body starts at 73.3% of the height, the clock panel takes the left
/// 20% of the width and six equal prayer columns fill the rest.
const double kStripHeight = 288;
const double kLeftPanelWidth = 384;
const double kColumnWidth = 256;

/// The scallop is a run of white circles sitting exactly on the strip's top
/// edge — tangent to each other, half of each poking into the color.
const double kScallopRadius = 14.6;

/// Korolev Condensed — the family the board is set in.
const String kFont = 'Korolev Condensed';

/// Neutrals measured off the reference: the strip is a hair off-white, the
/// clock panel one step darker, the dividers a pale gray.
const Color kStrip = Color(0xFFF9F9F9);
const Color kLeftPanel = Color(0xFFEEEEEE);
const Color kDivider = Color(0xFFE4E4E4);

/// Default colorway — Masjid green. Overwritten by the `color` stored on this
/// screen's row in the dashboard, so every display can be recoloured.
const Color kDefaultBrand = Color(0xFF0F4A36);

/// Labels, dates and footers: the brand mixed toward gray so they read as the
/// same family in any colorway.
Color mutedOf(Color brand) =>
    Color.lerp(brand, const Color(0xFF9BA4AB), 0.55)!;

/// The pale prayer name inside the headline ("THE CALL TO PRAYER OF **ASR**")
/// — white pulled part-way back toward the colorway.
Color paleOf(Color brand) => Color.lerp(Colors.white, brand, 0.48)!;

TextStyle korolev({
  required double size,
  FontWeight weight = FontWeight.w700,
  Color color = Colors.black,
  double letterSpacing = 0,
  double height = 1.0,
}) =>
    TextStyle(
      fontFamily: kFont,
      fontSize: size,
      fontWeight: weight,
      color: color,
      letterSpacing: letterSpacing,
      height: height,
      // Korolev is drawn tight; without this the fallback metrics let lines
      // drift a couple of pixels off the reference.
      decoration: TextDecoration.none,
    );

/// Inter — the UI face for the chrome *around* the board (pairing, dialogs).
/// The board itself never touches it: this exists only so the setup screens
/// read like a native app instead of like a poster.
const String kUiFont = 'Inter';

TextStyle inter({
  required double size,
  FontWeight weight = FontWeight.w400,
  Color color = Colors.black,
  double letterSpacing = 0,
  double height = 1.25,
}) =>
    TextStyle(
      fontFamily: kUiFont,
      fontSize: size,
      fontWeight: weight,
      color: color,
      letterSpacing: letterSpacing,
      height: height,
      decoration: TextDecoration.none,
    );
