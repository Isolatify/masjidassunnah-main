import 'package:flutter/material.dart';

import '../board_data.dart';
import '../theme.dart';
import 'strip.dart';

const List<String> _weekdays = [
  'SUNDAY',
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
];

const List<String> _months = [
  'JAN',
  'FEB',
  'MAR',
  'APR',
  'MAY',
  'JUN',
  'JUL',
  'AUG',
  'SEP',
  'OCT',
  'NOV',
  'DEC',
];

/// "THURSDAY JUN 4, 2026" — the reference's date line, built without pulling in
/// `intl` for one format.
String boardDate(DateTime t) =>
    '${_weekdays[t.weekday % 7]} ${_months[t.month - 1]} ${t.day}, ${t.year}';

/// The board itself, laid out in the fixed 1920×1080 design space: headline +
/// countdown + pills over the white strip. Pure presentation — everything it
/// renders comes from [now] and [days], which is what makes it testable and
/// what keeps the ticking in one place upstream.
class BoardView extends StatelessWidget {
  const BoardView({
    super.key,
    required this.brand,
    required this.now,
    required this.days,
  });

  final Color brand;
  final DateTime now;
  final List<BoardDay> days;

  @override
  Widget build(BuildContext context) {
    final next = nextAthan(days, now);
    final parts = next == null
        ? const ['--', '--', '--']
        : countdownParts(next.at.difference(now));

    final today = days.isEmpty ? null : days.first;
    final cells = <StripCell>[
      for (var i = 0; i < kColumnKeys.length; i++)
        StripCell(
          label: kColumnLabels[i],
          time: today?.time(kColumnKeys[i]) ?? '',
          iqamah: kColumnKeys[i] == 'Sunrise'
              ? '--'
              : today?.iqamahFor(kColumnKeys[i].toLowerCase()) ?? '--',
          isNext: next != null && next.key == kColumnKeys[i],
        ),
    ];

    /* The reference sets this line wide-tracked: measured ink 906×35 at
       y234..269, so 49px with ~11.4px of air between the letters. */
    final headlineStyle = korolev(
      size: 49,
      weight: FontWeight.w700,
      color: Colors.white,
      letterSpacing: 11.4,
    );

    return Stack(
      fit: StackFit.expand,
      children: [
        /* ── Headline ── */
        Positioned(
          left: 0,
          right: 0,
          // Ink center must land at 251.5 (reference: y61..70 of 281).
          top: 250 - 38,
          height: 80,
          child: Center(
            child: Text.rich(
              next == null
                  ? TextSpan(
                      text: 'THE CALL TO PRAYER IS IN',
                      style: headlineStyle,
                    )
                  : TextSpan(
                      text: 'THE CALL TO PRAYER OF ',
                      style: headlineStyle,
                      children: [
                        TextSpan(
                          text: '${next.name.toUpperCase()} ',
                          style: korolev(
                            size: 49,
                            weight: FontWeight.w700,
                            color: paleOf(brand),
                            letterSpacing: 11.4,
                          ),
                        ),
                        const TextSpan(text: 'IS IN'),
                      ],
                    ),
              textAlign: TextAlign.center,
            ),
          ),
        ),

        /* ── Countdown ── */
        Positioned(
          left: 0,
          right: 0,
          // Ink center must land at 407 (reference: y89..123 of 281).
          top: 412 - 120,
          height: 240,
          child: Center(
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                _countdownText(parts[0]),
                _separator(),
                _countdownText(parts[1]),
                _separator(),
                _countdownText(parts[2]),
              ],
            ),
          ),
        ),

        /* ── Unit pills ──
           Reference: three *equal* white boxes 40×10 of the 500×281 frame
           (154×42 design px), 20px apart (77), centred on y137 (526). */
        Positioned(
          left: 0,
          right: 0,
          top: 526 - 21,
          height: 42,
          child: Center(
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                _pill('HOURS', brand),
                const SizedBox(width: 77),
                _pill('MINUTES', brand),
                const SizedBox(width: 77),
                _pill('SECONDS', brand),
              ],
            ),
          ),
        ),

        /* ── The strip ── */
        Positioned(
          left: 0,
          right: 0,
          bottom: 0,
          height: kStripHeight,
          child: BoardStrip(
            brand: brand,
            clock: hhmm(now),
            date: boardDate(now),
            cells: cells,
          ),
        ),
      ],
    );
  }

  Widget _countdownText(String value) => Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4),
        child: Transform(
          // The reference's digits are ~20% narrower than Korolev renders
          // them (ink aspect 0.457 vs 0.576): squeeze horizontally so each
          // pair matches the reference's 134px measure at equal height.
          transform: Matrix4.diagonal3Values(0.78, 1, 1),
          alignment: Alignment.center,
          child: Text(
            value,
            style: korolev(
              size: 190,
              weight: FontWeight.w900,
              color: Colors.white,
              letterSpacing: 2,
            ),
          ),
        ),
      );

  Widget _separator() => Padding(
        padding: const EdgeInsets.symmetric(horizontal: 10),
        child: Text(
          ':',
          style: korolev(
            // The reference's colons sit well below the digit height.
            size: 120,
            weight: FontWeight.w900,
            color: Colors.white,
            height: 1.0,
          ),
        ),
      );

  Widget _pill(String label, Color brand) => Container(
        width: 154,
        height: 42,
        alignment: Alignment.center,
        decoration: BoxDecoration(
          // Reference fill is pure white, not a tint of the board.
          color: Colors.white,
          borderRadius: BorderRadius.circular(10),
        ),
        child: Transform(
          // Reference pill ink is 65×23 vs Korolev's 70×17 at equal height:
          // squeeze horizontally to the reference's narrower measure.
          transform: Matrix4.diagonal3Values(0.82, 1, 1),
          alignment: Alignment.center,
          child: Text(
            label,
            maxLines: 1,
            style: korolev(
              size: 28,
              weight: FontWeight.w700,
              // Reference label ink — a slate blue, not the board colour.
              color: const Color(0xFF647785),
              letterSpacing: 3,
            ),
          ),
        ),
      );
}
