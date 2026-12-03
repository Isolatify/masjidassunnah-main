import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:masjid_screen/board_data.dart';
import 'package:masjid_screen/theme.dart';
import 'package:masjid_screen/widgets/board.dart';

/// Renders the board headlessly so its composition can be eyeballed (and
/// diffed) without a display, a server or a device row: `flutter test
/// --update-goldens test/board_golden_test.dart` writes test/goldens/board.png.
///
/// The clock is pinned so the countdown reads 03 : 03 : 22 against a 16:22
/// Asr â€” the reference board's exact figures.
final DateTime _pinned = DateTime(2026, 11, 8, 13, 18, 38);

final List<BoardDay> _days = [
  BoardDay(
    dateKey: '2026-11-08',
    timings: const {
      'Fajr': '04:04',
      'Sunrise': '05:49',
      'Dhuhr': '12:39',
      'Asr': '16:22',
      'Maghrib': '19:30',
      'Isha': '21:04',
    },
    iqamah: const {
      'fajr': '04:24',
      'dhuhr': '13:30',
      'asr': '16:42',
      'maghrib': '19:35',
      'isha': '21:14',
    },
  ),
  BoardDay(
    dateKey: '2026-11-09',
    timings: const {
      'Fajr': '04:05',
      'Sunrise': '05:50',
      'Dhuhr': '12:39',
      'Asr': '16:21',
      'Maghrib': '19:29',
      'Isha': '21:03',
    },
    iqamah: const {
      'fajr': '04:25',
      'dhuhr': '13:30',
      'asr': '16:42',
      'maghrib': '19:35',
      'isha': '21:14',
    },
  ),
];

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
  testWidgets('board composition', (tester) async {
    // File IO + the engine's font channel don't resolve inside the test's
    // fake-async zone â€” run them on the real event loop first.
    await tester.runAsync(() => _loadKorolev());

    tester.view.physicalSize = const Size(kDesignWidth, kDesignHeight);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.reset);

    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          // The real app paints this above BoardView (DisplayScreen's
          // ColoredBox) â€” the golden must show the same frame.
          backgroundColor: kDefaultBrand,
          body: SizedBox(
            width: kDesignWidth,
            height: kDesignHeight,
            child: BoardView(
              brand: kDefaultBrand,
              now: _pinned,
              days: _days,
            ),
          ),
        ),
      ),
    );
    await tester.pump();

    expect(find.text('THE CALL TO PRAYER OF ASR IS IN'), findsOneWidget);
    expect(find.text('03'), findsNWidgets(2));
    expect(find.text('SUNDAY NOV 8, 2026'), findsOneWidget);

    await expectLater(
      find.byType(BoardView),
      matchesGoldenFile('goldens/board.png'),
    );
  });
}
