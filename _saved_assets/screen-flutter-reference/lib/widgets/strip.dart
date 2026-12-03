import 'package:flutter/material.dart';

import '../theme.dart';

/// The white band along the bottom: scalloped top edge, the clock panel on the
/// left, six prayer columns on the right, the next prayer inverted.
///
/// Everything is painted/positioned in the 1920×1080 design space — the whole
/// board is scaled by its parent, so the scallop radius, dividers and box
/// metrics all hold their proportions on any screen.

class StripCell {
  const StripCell({
    required this.label,
    required this.time,
    required this.iqamah,
    this.isNext = false,
  });

  final String label; // "FAJR"
  final String time; // "03:49"
  final String iqamah; // "03:50" / "--"
  final bool isNext;
}

class StripPainter extends CustomPainter {
  const StripPainter({required this.brand});

  final Color brand;

  /// Where the diamond node sits on each divider (the time row's centre).
  static const double _dividerTop = 30;
  static const double _dividerBottom = 253;
  static const double _nodeY = 122;

  @override
  void paint(Canvas canvas, Size size) {
    final body = Paint()..color = kStrip;
    canvas.drawRect(Offset.zero & size, body);

    final panel = Paint()..color = kLeftPanel;
    canvas.drawRect(Rect.fromLTWH(0, 0, kLeftPanelWidth, size.height), panel);

    /* The scallop: circles sitting exactly on the strip's top edge, tangent
       to one another, each half buried in the white below. */
    final scallop = Paint()..color = kStrip;
    var x = kScallopRadius;
    while (x - kScallopRadius < size.width) {
      canvas.drawCircle(Offset(x, 0), kScallopRadius, scallop);
      x += kScallopRadius * 2;
    }

    /* Dividers between the prayer columns, each with a small diamond node at
       the height of the times. */
    final line = Paint()
      ..color = kDivider
      ..strokeWidth = 2.5;
    for (var i = 1; i < 6; i++) {
      final dx = kLeftPanelWidth + kColumnWidth * i;
      canvas.drawLine(
        Offset(dx, _dividerTop),
        Offset(dx, _dividerBottom),
        line,
      );

      const halfW = 6.5;
      const halfH = 8.5;
      final path = Path()
        ..moveTo(dx, _nodeY - halfH)
        ..lineTo(dx + halfW, _nodeY)
        ..lineTo(dx, _nodeY + halfH)
        ..lineTo(dx - halfW, _nodeY)
        ..close();
      canvas.drawPath(
        path,
        Paint()
          ..color = kDivider
          ..style = PaintingStyle.fill,
      );
    }
  }

  @override
  bool shouldRepaint(StripPainter old) => old.brand != brand;
}

class BoardStrip extends StatelessWidget {
  const BoardStrip({
    super.key,
    required this.brand,
    required this.clock,
    required this.date,
    required this.cells,
  });

  final Color brand;
  final String clock; // "15:01"
  final String date; // "THURSDAY JUN 4, 2026"
  final List<StripCell> cells;

  static const double _boxWidth = 159;
  static const double _boxHeight = 72;

  @override
  Widget build(BuildContext context) {
    final muted = mutedOf(brand);

    return Stack(
      children: [
        Positioned.fill(child: CustomPaint(painter: StripPainter(brand: brand))),

        /* ── Clock panel ── */
        Positioned(
          left: 0,
          top: 47,
          width: kLeftPanelWidth,
          height: 148,
          child: Center(
            child: Transform(
              // Reference clock ink is 253×104 vs Korolev's 308×100: the
              // digits are narrower, so squeeze horizontally at equal height.
              transform: Matrix4.diagonal3Values(0.785, 1, 1),
              alignment: Alignment.center,
              child: Text(
                clock.replaceAll(':', ' : '),
                style: korolev(
                  size: 148,
                  weight: FontWeight.w900,
                  color: brand,
                  letterSpacing: 4,
                ),
              ),
            ),
          ),
        ),
        Positioned(
          left: 0,
          top: 202,
          width: kLeftPanelWidth,
          height: 32,
          child: Center(
            child: Transform(
              // Reference date ink is 330×23 for 20 chars — wider tracked and
              // a touch narrower per glyph than Korolev at the same size.
              transform: Matrix4.diagonal3Values(0.82, 1, 1),
              alignment: Alignment.center,
              child: Text(
                date,
                // Long dates ("WEDNESDAY SEP 30, 2026") are wider than the
                // 384 panel at this tracking: wrapping would drop the year
                // onto a clipped second line, so keep one centered line and
                // let the squeeze below pull it back inside the panel.
                softWrap: false,
                maxLines: 1,
                textAlign: TextAlign.center,
                style: korolev(
                  size: 30,
                  weight: FontWeight.w500,
                  color: muted,
                  letterSpacing: 8,
                ),
              ),
            ),
          ),
        ),

        /* ── Prayer columns ── */
        for (var i = 0; i < cells.length && i < 6; i++)
          Positioned(
            left: kLeftPanelWidth + kColumnWidth * i,
            top: 0,
            width: kColumnWidth,
            height: kStripHeight,
            child: _PrayerColumn(
              cell: cells[i],
              brand: brand,
              muted: muted,
            ),
          ),
      ],
    );
  }
}

class _PrayerColumn extends StatelessWidget {
  const _PrayerColumn({
    required this.cell,
    required this.brand,
    required this.muted,
  });

  final StripCell cell;
  final Color brand;
  final Color muted;

  @override
  Widget build(BuildContext context) {
    final on = cell.isNext;
    final labelColor = on ? Colors.white : muted;
    final timeColor = on ? Colors.white : brand;
    final boxFill = on ? kStrip : brand;
    final boxText = on ? brand : Colors.white;

    return Stack(
      children: [
        /* The next prayer is inverted — a solid block behind its own column. */
        if (on)
          Positioned(
            left: 32,
            right: 32,
            top: 11,
            bottom: 6,
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: brand,
                borderRadius: BorderRadius.circular(20),
              ),
            ),
          ),
        Positioned(
          left: 0,
          top: 31,
          width: kColumnWidth,
          height: 48,
          child: Center(
            child: Transform(
              // Reference label ink is 58 wide vs Korolev's 71 at equal
              // height — same narrower measure as the rest of the strip.
              transform: Matrix4.diagonal3Values(0.82, 1, 1),
              alignment: Alignment.center,
              child: Text(
                cell.label,
                style: korolev(
                  size: 40,
                  weight: FontWeight.w700,
                  color: labelColor,
                  letterSpacing: 2,
                ),
              ),
            ),
          ),
        ),
        Positioned(
          left: 0,
          top: 82,
          width: kColumnWidth,
          height: 96,
          child: Center(
            child: Transform(
              // Reference time ink is 150×61 vs Korolev's 164×53.
              transform: Matrix4.diagonal3Values(0.85, 1, 1),
              alignment: Alignment.center,
              child: Text(
                cell.time,
                style: korolev(
                  size: 88,
                  weight: FontWeight.w900,
                  color: timeColor,
                  letterSpacing: 1,
                ),
              ),
            ),
          ),
        ),
        Positioned(
          left: (kColumnWidth - BoardStrip._boxWidth) / 2,
          top: 185,
          width: BoardStrip._boxWidth,
          height: BoardStrip._boxHeight,
          child: DecoratedBox(
            decoration: BoxDecoration(
              color: boxFill,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Center(
              child: Text(
                cell.iqamah,
                style: korolev(
                  size: 46,
                  weight: FontWeight.w700,
                  color: boxText,
                  letterSpacing: 1,
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}
