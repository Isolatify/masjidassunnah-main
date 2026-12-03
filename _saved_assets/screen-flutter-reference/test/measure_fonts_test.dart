import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:masjid_screen/theme.dart';

/// Measures real Korolev glyph widths per weight so the countdown can pick
/// the weight matching the reference board's digit aspect
/// (reference "0" = 16w x 35h at 500px â†’ 0.457; design "0" target â‰ˆ 61w x 134h).
Future<void> _loadKorolev() async {
  const files = [
    'assets/fonts/Korolev Light Condensed-DFg1w-id.otf',
    'assets/fonts/Korolev Medium Condensed-BPBupSOY.otf',
    'assets/fonts/Korolev Bold Condensed-CE5wzIHB.otf',
    'assets/fonts/Korolev Heavy Condensed-Bh4ln_4h.otf',
  ];
  final loader = FontLoader(kFont);
  for (final path in files) {
    final bytes = await File(path).readAsBytes();
    loader.addFont(Future<ByteData>.value(ByteData.sublistView(bytes)));
  }
  await loader.load();
}

void main() {
  test('korolev digit widths per weight', () async {
    // File IO + font channel need the real event loop.
    await _loadKorolev();

    double widthOf(String text, FontWeight w, double size, {double ls = 0}) {
      final painter = TextPainter(
        text: TextSpan(
          text: text,
          style: korolev(size: size, weight: w, letterSpacing: ls),
        ),
        textDirection: TextDirection.ltr,
      )..layout();
      return painter.width;
    }

    const weights = {
      '300': FontWeight.w300,
      '500': FontWeight.w500,
      '700': FontWeight.w700,
      '900': FontWeight.w900,
    };

    for (final entry in weights.entries) {
      final zero = widthOf('0', entry.value, 134);
      final line = widthOf('03 : 03 : 22', entry.value, 134, ls: 2);
      debugPrint(
        'w${entry.key}: "0"=${zero.toStringAsFixed(1)} (ref 61.4) '
        'aspect=${(zero / 134).toStringAsFixed(3)} (ref 0.457) '
        'line=${line.toStringAsFixed(1)} (ref 587)',
      );
    }

    for (final entry in weights.entries) {
      final hours = widthOf('HOURS', entry.value, 26, ls: 3);
      final hoursLs0 = widthOf('HOURS', entry.value, 26);
      debugPrint(
        'w${entry.key}: HOURS@26 ls3=${hours.toStringAsFixed(1)} '
        'ls0=${hoursLs0.toStringAsFixed(1)} (ref ~54)',
      );
    }

    // Headline: reference "THE CALL TO PRAYER OF ASR IS IN" â‰ˆ 46.8% of 1920 = 899.
    for (final entry in weights.entries) {
      for (final ls in [2.0, 6.0, 9.0]) {
        final head = widthOf(
          'THE CALL TO PRAYER OF ASR IS IN',
          entry.value,
          54,
          ls: ls,
        );
        debugPrint(
          'w${entry.key}: head@54 ls$ls=${head.toStringAsFixed(1)} (ref 899)',
        );
      }
    }
  });
}
