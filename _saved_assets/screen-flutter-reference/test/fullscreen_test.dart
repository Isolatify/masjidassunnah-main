import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:masjid_screen/device.dart';
import 'package:masjid_screen/main.dart';
import 'package:masjid_screen/screens/pairing_screen.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Every screen scales a fixed 1920×1080 canvas with FittedBox. Under the
/// *loose* constraints the AnimatedSwitcher's default layout builder hands
/// down, FittedBox sizes itself to that scaled canvas instead of the window —
/// so anything outside it stayed unpainted and showed as black bars on any
/// display that isn't exactly 16:9.
///
/// This pumps the real app on a 3:2 window and asserts the screen still covers
/// all of it. Before the `StackFit.expand` layout builder it measured
/// 1500×843.75 and the test failed.
void main() {
  testWidgets('the screen fills a window that is not 16:9', (tester) async {
    SharedPreferences.setMockInitialValues({
      'screen.id': '3f2a91c4-0000-4000-8000-000000000001',
      'screen.deviceId': 'WIN-TEST',
      'screen.secret': '3f2a91c4-0000-4000-8000-000000000002',
      'screen.status': 'pending',
      'screen.serverUrl': 'http://localhost:3000',
    });
    final device = await DeviceState.load();

    // 3:2 — deliberately not 16:9, so a letterboxed canvas cannot pass.
    tester.view.physicalSize = const Size(1500, 1000);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.reset);

    await tester.pumpWidget(ScreenApp(device: device));
    // Past the 2.2s intro and its crossfade, onto the pairing screen.
    await tester.pump(const Duration(seconds: 3));

    final pairing = find.byType(PairingScreen);
    expect(pairing, findsOneWidget);

    final size = tester.getSize(pairing);
    expect(
      size,
      const Size(1500, 1000),
      reason: 'the screen must cover the whole window, not just the '
          '1920×1080 canvas scaled inside it',
    );

    // Unmount so the poll timer and the status-dot ticker are disposed, then
    // let anything still in flight (the API call's 10s timeout) run out — the
    // harness asserts that no timer outlives the test.
    await tester.pumpWidget(const SizedBox());
    await tester.pump(const Duration(seconds: 15));
  });
}
