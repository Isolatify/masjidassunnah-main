import 'dart:async';

import 'package:flutter/material.dart';

import '../api.dart';
import '../board_data.dart';
import '../device.dart';
import '../shot.dart';
import '../theme.dart';
import '../widgets/board.dart';

/// The live display: owns the clock, the polling and the fetching, and paints
/// [BoardView] scaled to whatever screen it is on. Everything visual lives in
/// `widgets/board.dart`, so this file is only behaviour.
class DisplayScreen extends StatefulWidget {
  const DisplayScreen({
    super.key,
    required this.device,
    required this.onUnpaired,
  });

  final DeviceState device;

  /// The dashboard dropped this device (or its row vanished) — root switches
  /// back to the pairing screen.
  final VoidCallback onUnpaired;

  @override
  State<DisplayScreen> createState() => _DisplayScreenState();
}

class _DisplayScreenState extends State<DisplayScreen> {
  final GlobalKey _shotKey = GlobalKey();

  List<BoardDay> _days = const [];
  DateTime _now = DateTime.now();

  Timer? _second;
  Timer? _statusTimer;
  Timer? _timingsTimer;

  @override
  void initState() {
    super.initState();
    _now = DateTime.now();
    _loadTimings();
    if (kShotPath.isNotEmpty) captureOnce(_shotKey, kShotPath, delayMs: 6000);

    /* One tick a second drives the countdown and the clock; the day rollover
       is checked here too, so a screen left up overnight fetches the new day. */
    _second = Timer.periodic(const Duration(seconds: 1), (_) {
      final now = DateTime.now();
      final rollover = _days.isNotEmpty && _days.first.dateKey != _dateKey(now);
      if (rollover) _loadTimings();
      if (!mounted) return;
      setState(() => _now = now);
    });

    /* Heartbeat / colour changes — 30s matches the dashboard's Online window. */
    _statusTimer = Timer.periodic(
      const Duration(seconds: 30),
      (_) => _pollStatus(),
    );

    _timingsTimer = Timer.periodic(
      const Duration(minutes: 15),
      (_) => _loadTimings(),
    );
  }

  @override
  void dispose() {
    _second?.cancel();
    _statusTimer?.cancel();
    _timingsTimer?.cancel();
    super.dispose();
  }

  String _dateKey(DateTime t) =>
      '${t.year.toString().padLeft(4, '0')}-${t.month.toString().padLeft(2, '0')}-${t.day.toString().padLeft(2, '0')}';

  Future<void> _loadTimings() async {
    try {
      final days = await widget.device.api.timings(dateKey: _dateKey(_now));
      if (!mounted || days.isEmpty) return;
      setState(() => _days = days);
    } on ApiException {
      /* Keep whatever is already on the board — a dropped network must never
         blank a live display. */
    }
  }

  Future<void> _pollStatus() async {
    if (kPreviewBoard) return;
    try {
      final status = await widget.device.refreshStatus();
      if (!status.isPaired) {
        if (mounted) widget.onUnpaired();
        return;
      }
      if (mounted) setState(() {});
    } on ApiException catch (e) {
      if (e.notRegistered) {
        await widget.device.reidentify();
        if (mounted) widget.onUnpaired();
      }
      /* Unreachable: carry on displaying the last known state. */
    }
  }

  @override
  Widget build(BuildContext context) {
    final brand = widget.device.brand;

    return RepaintBoundary(
      key: _shotKey,
      child: LayoutBuilder(
        builder: (context, constraints) {
          final w = constraints.maxWidth;
          final h = constraints.maxHeight;

          /* Letterbox the 1920×1080 canvas, then paint the bars in the two
             colours the board itself would have drawn there: brand above the
             strip line, strip white below it. Without this the whole window
             was brand colour and every non-16:9 display grew a green border. */
          final scale = (w / kDesignWidth < h / kDesignHeight)
              ? w / kDesignWidth
              : h / kDesignHeight;
          final offsetY = (h - kDesignHeight * scale) / 2;
          final stripTop = offsetY + (kDesignHeight - kStripHeight) * scale;

          return Stack(
            fit: StackFit.expand,
            children: [
              Positioned(
                left: 0,
                right: 0,
                top: 0,
                height: stripTop < 0 ? 0 : stripTop,
                child: ColoredBox(color: brand),
              ),
              Positioned(
                left: 0,
                right: 0,
                top: stripTop < 0 ? 0 : stripTop,
                bottom: 0,
                child: ColoredBox(color: kStrip),
              ),
              Positioned.fill(
                child: FittedBox(
                  fit: BoxFit.contain,
                  child: SizedBox(
                    width: kDesignWidth,
                    height: kDesignHeight,
                    child: BoardView(
                      brand: brand,
                      now: _now,
                      days: _days,
                    ),
                  ),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
