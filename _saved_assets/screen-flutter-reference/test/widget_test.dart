import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:masjid_screen/board_data.dart';
import 'package:masjid_screen/screens/intro_screen.dart';
import 'package:masjid_screen/theme.dart';
import 'package:masjid_screen/widgets/board.dart';
import 'package:masjid_screen/widgets/strip.dart';

BoardDay _day(String dateKey, Map<String, String> timings,
        Map<String, String> iqamah) =>
    BoardDay(dateKey: dateKey, timings: timings, iqamah: iqamah);

void main() {
  group('nextAthan', () {
    final days = [
      _day('2026-11-08', {
        'Fajr': '04:04',
        'Sunrise': '05:49',
        'Dhuhr': '12:39',
        'Asr': '16:22',
        'Maghrib': '19:30',
        'Isha': '21:04',
      }, {
        'fajr': '04:24',
        'dhuhr': '13:30',
        'asr': '16:42',
        'maghrib': '19:35',
        'isha': '21:14',
      }),
      _day('2026-11-09', {
        'Fajr': '04:05',
        'Dhuhr': '12:39',
        'Asr': '16:21',
        'Maghrib': '19:29',
        'Isha': '21:03',
      }, {
        'fajr': '04:25',
      }),
    ];

    test('picks the prayer after now', () {
      final next = nextAthan(days, DateTime(2026, 11, 8, 15, 0));
      expect(next?.key, 'Asr');
      expect(next?.at, DateTime(2026, 11, 8, 16, 22));
    });

    test('skips sunrise — it is not a prayer', () {
      final next = nextAthan(days, DateTime(2026, 11, 8, 4, 30));
      expect(next?.key, 'Dhuhr');
    });

    test('rolls into tomorrow\'s Fajr after Isha', () {
      final next = nextAthan(days, DateTime(2026, 11, 8, 22, 0));
      expect(next?.key, 'Fajr');
      expect(next?.at, DateTime(2026, 11, 9, 4, 5));
    });

    test('splits the countdown into pill-sized parts', () {
      expect(
        countdownParts(const Duration(hours: 3, minutes: 3, seconds: 22)),
        ['03', '03', '22'],
      );
      expect(countdownParts(const Duration(minutes: 65)), ['01', '05', '00']);
      expect(countdownParts(const Duration(minutes: 5)), ['00', '05', '00']);
    });
  });

  test('board date matches the reference line', () {
    expect(boardDate(DateTime(2026, 6, 4)), 'THURSDAY JUN 4, 2026');
  });

  testWidgets('intro rises the logo and shows the wordmark', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: IntroScreen(brand: kDefaultBrand, onDone: () {}),
      ),
    );
    await tester.pump(const Duration(milliseconds: 1200));
    expect(find.text('Screens'), findsOneWidget);
    expect(find.byType(Image), findsOneWidget);
  });

  testWidgets('strip renders the clock panel and six prayer columns',
      (tester) async {
    const cells = [
      StripCell(label: 'FAJR', time: '03:49', iqamah: '03:50'),
      StripCell(label: 'SHURUQ', time: '05:48', iqamah: '--'),
      StripCell(label: 'DHUHR', time: '13:49', iqamah: '13:50'),
      StripCell(label: 'ASR', time: '18:05', iqamah: '18:06', isNext: true),
      StripCell(label: 'MAGHRIB', time: '21:50', iqamah: '21:51'),
      StripCell(label: 'ISHA', time: '23:29', iqamah: '23:30'),
    ];

    await tester.pumpWidget(
      const MaterialApp(
        home: Scaffold(
          body: SizedBox(
            width: kDesignWidth,
            height: kStripHeight,
            child: BoardStrip(
              brand: kDefaultBrand,
              clock: '15:01',
              date: 'THURSDAY JUN 4, 2026',
              cells: cells,
            ),
          ),
        ),
      ),
    );

    expect(find.text('15 : 01'), findsOneWidget);
    expect(find.text('THURSDAY JUN 4, 2026'), findsOneWidget);
    expect(find.text('FAJR'), findsOneWidget);
    expect(find.text('SHURUQ'), findsOneWidget);
    expect(find.text('MAGHRIB'), findsOneWidget);
    expect(find.text('ISHA'), findsOneWidget);
    expect(find.text('18:05'), findsOneWidget);
    expect(find.text('18:06'), findsOneWidget);
  });
}
