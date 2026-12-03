import 'dart:io';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:masjid_screen/theme.dart';

/// The PIN's type spec, checked headlessly against `Wireframe - 1.png`.
///
/// The wireframe's own code ("123456") measures 961×202 px inside the
/// 1440×1024 PNG — 1013.6×213 in design space at ×1.0547, cap top y423.
/// Inter 284 w700 paints that same box (1012×211), which is how the
/// reference was made: the wireframe *is* Inter at this size. A horizontal
/// squeeze that fits some other code would mis-fit the reference's own
/// digits, so the production widget must carry none.

Future<void> _loadInter() async {
  const files = [
    'assets/fonts/Inter-400.ttf',
    'assets/fonts/Inter-500.ttf',
    'assets/fonts/Inter-600.ttf',
    'assets/fonts/Inter-700.ttf',
  ];
  final loader = FontLoader(kUiFont);
  for (final path in files) {
    final bytes = await File(path).readAsBytes();
    loader.addFont(Future<ByteData>.value(ByteData.sublistView(bytes)));
  }
  await loader.load();
}

/// The production PIN widget, verbatim from PairingScreen._content.
Widget _pin(String text, {bool tnum = false}) {
  var style = inter(
    size: 284,
    weight: FontWeight.w700,
    height: 1.0,
    color: const Color(0xFF036839),
  );
  if (tnum) {
    style =
        style.copyWith(fontFeatures: const [ui.FontFeature.tabularFigures()]);
  }
  return Text(text, textAlign: TextAlign.center, style: style);
}

({int x0, int x1, int y0, int y1}) _inkBox(
  ui.Image image,
  ByteData bytes, {
  required int yTop,
  required int yBottom,
}) {
  var x0 = 1 << 30, x1 = -1, y0 = 1 << 30, y1 = -1;
  final w = image.width;
  final u8 = bytes.buffer.asUint8List(bytes.offsetInBytes, bytes.lengthInBytes);
  for (var y = yTop; y < yBottom && y < image.height; y++) {
    for (var x = 0; x < w; x++) {
      final i = (y * w + x) * 4;
      if (u8[i + 3] < 128) continue;
      final r = u8[i], g = u8[i + 1], b = u8[i + 2];
      if (r < 60 && g < 145 && b < 125) {
        if (x < x0) x0 = x;
        if (x > x1) x1 = x;
        if (y < y0) y0 = y;
        if (y > y1) y1 = y;
      }
    }
  }
  return (x0: x0, x1: x1, y0: y0, y1: y1);
}

Future<({int x0, int x1, int y0, int y1})?> _capture(
  WidgetTester tester,
  GlobalKey key, {
  required int yTop,
  required int yBottom,
}) =>
    tester.runAsync(() async {
      final boundary =
          key.currentContext!.findRenderObject() as RenderRepaintBoundary;
      final image = await boundary.toImage(pixelRatio: 1);
      final bytes =
          await image.toByteData(format: ui.ImageByteFormat.rawRgba) as ByteData;
      final box = _inkBox(image, bytes, yTop: yTop, yBottom: yBottom);
      image.dispose();
      return box;
    });

Future<void> _frame(WidgetTester tester, GlobalKey key, List<Widget> pins) {
  return tester.pumpWidget(MaterialApp(
    debugShowCheckedModeBanner: false,
    home: RepaintBoundary(
      key: key,
      child: SizedBox(
        width: kDesignWidth,
        height: kDesignHeight,
        child: ColoredBox(
          color: Colors.white,
          child: Stack(
            fit: StackFit.expand,
            children: pins,
          ),
        ),
      ),
    ),
  ));
}

void main() {
  testWidgets('PIN ink matches Wireframe - 1', (tester) async {
    await tester.runAsync(() => _loadInter());

    tester.view.physicalSize = const Size(kDesignWidth, kDesignHeight);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.reset);

    final key = GlobalKey();
    // Production placement: full-width box at top 405, centred text.
    await _frame(tester, key, [
      Positioned(left: 0, right: 0, top: 405, child: _pin('123456')),
    ]);
    await tester.pump();

    final box =
        await _capture(tester, key, yTop: 0, yBottom: kDesignHeight.toInt());
    expect(box, isNotNull, reason: 'rasterisation did not complete');
    final b = box!;
    final w = b.x1 - b.x0 + 1;
    final h = b.y1 - b.y0 + 1;
    final cx = (b.x0 + b.x1) / 2;
    debugPrint('PIN ink: x${b.x0}..${b.x1} y${b.y0}..${b.y1} '
        'w=$w h=$h cx=$cx  [wireframe 1014×213 @ y423 cx960]');

    // Wireframe (design): 1013.6×213, y422.9..634.9, centred on x960.
    expect(w, inInclusiveRange(1009, 1019), reason: 'width vs 1014');
    expect(h, inInclusiveRange(208, 218), reason: 'height vs 213');
    expect(b.y0, inInclusiveRange(419, 427), reason: 'cap top vs 423');
    expect(cx, inInclusiveRange(957, 963), reason: 'centred on 960');
  });

  testWidgets('PIN figures are proportional, not tabular', (tester) async {
    await tester.runAsync(() => _loadInter());

    tester.view.physicalSize = const Size(kDesignWidth, kDesignHeight);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.reset);

    // Four raw copies at four heights. Proportional figures make these
    // widths differ wildly; tabular would make the first two identical —
    // and tabular's "123456" (≈1064) misses the wireframe's 1014, so the
    // production widget must stay on the default figures.
    final key = GlobalKey();
    await _frame(tester, key, [
      Positioned(
          left: 0, right: 0, top: 100, child: _pin('123456', tnum: true)),
      Positioned(left: 0, right: 0, top: 350, child: _pin('111111')),
      Positioned(left: 0, right: 0, top: 600, child: _pin('888888')),
      Positioned(left: 0, right: 0, top: 850, child: _pin('860036')),
    ]);
    await tester.pump();

    final a = await _capture(tester, key, yTop: 0, yBottom: 350);
    final b = await _capture(tester, key, yTop: 350, yBottom: 600);
    final c = await _capture(tester, key, yTop: 600, yBottom: 850);
    final d = await _capture(tester,
        key, yTop: 850, yBottom: kDesignHeight.toInt());
    for (final box in [a, b, c, d]) {
      expect(box, isNotNull, reason: 'rasterisation did not complete');
    }
    int w(({int x0, int x1, int y0, int y1}) r) => r.x1 - r.x0 + 1;

    debugPrint("'123456' tnum: w=${w(a!)} (wireframe 1014 — tabular misses)");
    debugPrint("'111111'      : w=${w(b!)}");
    debugPrint("'888888'      : w=${w(c!)}");
    debugPrint("'860036'      : w=${w(d!)} (live capture code)");

    // Tabular "123456" is not the wireframe's measure.
    expect(w(a), isNot(inInclusiveRange(1009, 1019)));
    // Proportional: a run of 1s is far narrower than a run of 8s.
    expect(w(b) + 200, lessThan(w(c)));
    // The live code's natural width — content variance, not a defect.
    expect(w(d), inInclusiveRange(1070, 1120));
  });
}
