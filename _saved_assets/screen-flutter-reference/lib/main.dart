import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'device.dart';
import 'screens/display_screen.dart';
import 'screens/intro_screen.dart';
import 'screens/pairing_screen.dart';
import 'theme.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  /* A display board never rotates and never shows a status bar. */
  await SystemChrome.setPreferredOrientations(const [
    DeviceOrientation.landscapeLeft,
    DeviceOrientation.landscapeRight,
  ]);
  await SystemChrome.setEnabledSystemUIMode(SystemUiMode.immersiveSticky);

  /* Identity, pairing and colorway are loaded before the first frame, so a
     relaunch lands straight back on the board it left. */
  final device = await DeviceState.load();

  runApp(ScreenApp(device: device));
}

class ScreenApp extends StatelessWidget {
  const ScreenApp({super.key, required this.device});

  final DeviceState device;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Masjid As-Sunnah Screens',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(seedColor: kDefaultBrand),
        fontFamily: kFont,
      ),
      home: _Root(device: device),
    );
  }
}

/// Intro splash → pairing or board, whichever this device was left on. The
/// choice re-evaluates whenever [DeviceState] notifies (pairing completed,
/// device unlinked, color changed).
class _Root extends StatefulWidget {
  const _Root({required this.device});

  final DeviceState device;

  @override
  State<_Root> createState() => _RootState();
}

class _RootState extends State<_Root> {
  bool _intro = true;

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: widget.device,
      builder: (context, _) {
        final Widget child;
        if (_intro) {
          child = IntroScreen(
            key: const ValueKey('intro'),
            brand: widget.device.brand,
            onDone: () => setState(() => _intro = false),
          );
        } else if (kPreviewBoard || widget.device.isPaired) {
          child = DisplayScreen(
            key: const ValueKey('display'),
            device: widget.device,
            onUnpaired: () => widget.device.resetPairing(),
          );
        } else {
          /* Pairing flips the state itself (refreshStatus notifies), so the
             callback only needs to exist for the contract. */
          child = PairingScreen(
            key: const ValueKey('pairing'),
            device: widget.device,
            onPaired: () {},
          );
        }

        return AnimatedSwitcher(
          duration: const Duration(milliseconds: 420),
          switchInCurve: Curves.easeOut,
          switchOutCurve: Curves.easeIn,
          /* Tight, window-sized constraints for every screen. The default
             layout builder hands children *loose* constraints, and each screen
             scales a fixed 1920×1080 canvas with FittedBox — under loose
             constraints FittedBox shrinks to that scaled canvas instead of
             filling the window, leaving whatever is around it unpainted
             (black bars on any display that isn't exactly 16:9). Expand makes
             each screen's own background cover the whole window while the
             canvas still scales uniformly inside it. */
          layoutBuilder: (currentChild, previousChildren) => Stack(
            alignment: Alignment.center,
            fit: StackFit.expand,
            children: <Widget>[...previousChildren, ?currentChild],
          ),
          transitionBuilder: (child, animation) => FadeTransition(
            opacity: animation,
            child: child,
          ),
          child: child,
        );
      },
    );
  }
}
