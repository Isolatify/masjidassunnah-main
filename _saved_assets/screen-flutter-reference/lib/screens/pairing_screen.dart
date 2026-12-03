import 'dart:async';
import 'dart:io' show Platform;
import 'dart:ui' as ui;

import 'package:flutter/material.dart';

import '../api.dart';
import '../device.dart';
import '../shot.dart';
import '../theme.dart';

/* ── The wireframe's background ────────────────────────────────────────────
   A single diagonal wash: green in the top-left corner, pure white by the
   time it reaches the bottom-right quarter. Measured off the reference at
   nine points along t = (x/w + y/h) / 2 — i.e. iso-lines running from the
   top-right corner down to the bottom-left one. */
const List<Color> _wash = <Color>[
  Color(0xFF448F6C),
  Color(0xFF63A184),
  Color(0xFF82B49D),
  Color(0xFFA1C7B5),
  Color(0xFFC0DACE),
  Color(0xFFDFECE6),
  Color(0xFFFEFEFE),
  Color(0xFFFEFEFE),
  Color(0xFFFEFEFE),
];

const List<double> _washStops = <double>[
  0,
  0.125,
  0.25,
  0.375,
  0.5,
  0.625,
  0.75,
  0.875,
  1,
];

/// Fills whatever window it is handed with that wash. Solving
/// `dot(p, b) / |b|² = (x/w + y/h) / 2` for the axis `b` gives
/// `b = (2wh², 2w²h) / (w² + h²)` — recomputed per size so the gradient
/// stays corner-to-corner on any aspect ratio instead of letterboxing.
class _WashPainter extends CustomPainter {
  const _WashPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    final denom = w * w + h * h;
    if (denom == 0) return;

    final axis = Offset(2 * w * h * h / denom, 2 * w * w * h / denom);
    final paint = Paint()
      ..shader = ui.Gradient.linear(Offset.zero, axis, _wash, _washStops);
    canvas.drawRect(Offset.zero & size, paint);
  }

  @override
  bool shouldRepaint(_WashPainter old) => false;
}

/// Pairing screen: the reference wireframe — logo, a wall-sized PIN, one
/// instruction line and a status footer, all on the diagonal wash. Polls
/// every few seconds, so the moment an admin finishes Link New Device this
/// screen swaps itself for the board.
///
/// The wash is painted over the whole window and the composition sits on a
/// fixed 1920×1080 canvas inside it, so there is no letterbox bar of any
/// colour on a panel that isn't exactly 16:9.
class PairingScreen extends StatefulWidget {
  const PairingScreen({
    super.key,
    required this.device,
    required this.onPaired,
  });

  final DeviceState device;
  final VoidCallback onPaired;

  @override
  State<PairingScreen> createState() => _PairingScreenState();
}

class _PairingScreenState extends State<PairingScreen> {
  final GlobalKey _shotKey = GlobalKey();

  Timer? _poll;

  bool _busy = true;
  bool _offline = false;
  String? _error;

  /// Read off the device's own clock so the footer never lies about "now"
  /// when the dashboard is unreachable.
  String get _osName {
    final raw = Platform.operatingSystem;
    return raw.isEmpty ? raw : raw[0].toUpperCase() + raw.substring(1);
  }

  @override
  void initState() {
    super.initState();
    _poll = Timer.periodic(const Duration(seconds: 5), (_) => _tick());
    _first();
    if (kShotPath.isNotEmpty) captureOnce(_shotKey, kShotPath, delayMs: 5000);
  }

  @override
  void dispose() {
    _poll?.cancel();
    super.dispose();
  }

  /// First contact: mint a code if this install has never had one, then check
  /// whether someone has already linked it.
  Future<void> _first() async {
    // Yield once so no setState below ever runs inside initState.
    await Future<void>.delayed(Duration.zero);
    if (!mounted) return;
    _busy = true;

    try {
      if (widget.device.code == null) {
        await widget.device.register();
      }
      if (!mounted) return;
      setState(() {
        _busy = false;
        _error = null;
        _offline = false;
      });
      await _tick();
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() {
        _busy = false;
        _offline = e.unreachable;
        _error = e.unreachable ? null : e.message;
      });
    }
  }

  Future<void> _tick() async {
    if (_busy) return;

    if (widget.device.code == null) {
      await _first();
      return;
    }

    try {
      final status = await widget.device.refreshStatus();
      if (status.isPaired) {
        if (mounted) widget.onPaired();
        return;
      }
      if (!mounted) return;
      setState(() {
        _offline = false;
        _error = null;
      });
    } on ApiException catch (e) {
      if (e.notRegistered) {
        // The dashboard has no row for us any more — start again cleanly.
        await widget.device.reidentify();
        if (mounted) setState(() => _busy = true);
        await _first();
        return;
      }
      if (!mounted) return;
      setState(() {
        _offline = e.unreachable;
        _error = e.unreachable ? null : e.message;
      });
    }
  }

  Future<void> _editServer() async {
    final controller = TextEditingController(text: widget.device.serverUrl);
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => Dialog(
        backgroundColor: Colors.white,
        surfaceTintColor: Colors.transparent,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(36),
        ),
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 560),
          child: Padding(
            padding: const EdgeInsets.fromLTRB(44, 40, 44, 32),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Dashboard address',
                  style: inter(
                    size: 30,
                    weight: FontWeight.w700,
                    letterSpacing: -0.4,
                    color: const Color(0xFF0B1210),
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  'Where this screen should reach the dashboard.',
                  style: inter(
                    size: 18,
                    weight: FontWeight.w400,
                    color: const Color(0xFF6B7570),
                  ),
                ),
                const SizedBox(height: 26),
                TextField(
                  controller: controller,
                  autofocus: true,
                  style: inter(size: 20, weight: FontWeight.w500),
                  decoration: InputDecoration(
                    hintText: 'http://192.168.1.20:3000',
                    hintStyle: inter(
                      size: 20,
                      color: const Color(0xFFA7B0AB),
                    ),
                    filled: true,
                    fillColor: const Color(0xFFF2F5F3),
                    isDense: true,
                    contentPadding: const EdgeInsets.symmetric(
                      horizontal: 24,
                      vertical: 22,
                    ),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(22),
                      borderSide: BorderSide.none,
                    ),
                    focusedBorder: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(22),
                      borderSide: BorderSide(
                        color: widget.device.brand.withValues(alpha: 0.5),
                        width: 2,
                      ),
                    ),
                  ),
                  onSubmitted: (value) => Navigator.of(context).pop(true),
                ),
                const SizedBox(height: 30),
                Row(
                  mainAxisAlignment: MainAxisAlignment.end,
                  children: [
                    TextButton(
                      onPressed: () => Navigator.of(context).pop(false),
                      style: TextButton.styleFrom(
                        foregroundColor: const Color(0xFF6B7570),
                        textStyle: inter(
                          size: 20,
                          weight: FontWeight.w600,
                          height: 1,
                        ),
                        padding: const EdgeInsets.symmetric(
                          horizontal: 26,
                          vertical: 18,
                        ),
                      ),
                      child: const Text('Cancel'),
                    ),
                    const SizedBox(width: 12),
                    FilledButton(
                      onPressed: () => Navigator.of(context).pop(true),
                      style: FilledButton.styleFrom(
                        backgroundColor: widget.device.brand,
                        foregroundColor: Colors.white,
                        textStyle: inter(
                          size: 20,
                          weight: FontWeight.w600,
                          height: 1,
                        ),
                        padding: const EdgeInsets.symmetric(
                          horizontal: 34,
                          vertical: 18,
                        ),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(100),
                        ),
                      ),
                      child: const Text('Save'),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ),
    );
    if (saved != true || !mounted) return;
    await widget.device.setServerUrl(controller.text);
    if (!mounted) return;
    setState(() => _busy = true);
    await _first();
  }

  /* ────────────────────────────── painting ────────────────────────────── */

  /// The instruction line. It carries a real problem when there is one —
  /// swapping in place keeps the escape hatch (long-press the footer) in the
  /// same spot the user is already reading.
  String get _note {
    if (_error != null) return _error!;
    if (_offline) {
      return "Can't reach the dashboard — long-press the footer to change "
          'the address';
    }
    return 'Go to the screens dashboard and enter this 6-digit PIN';
  }

  bool get _noteIsError => _error != null || _offline;

  @override
  Widget build(BuildContext context) {
    final code = widget.device.code;
    final digits = code != null && code.length == 6 ? code : null;

    return RepaintBoundary(
      key: _shotKey,
      child: Stack(
        fit: StackFit.expand,
        children: [
          /* The wash runs edge to edge of the actual window, so the area a
             non-16:9 panel would have letterboxed is just more background. */
          const Positioned.fill(child: CustomPaint(painter: _WashPainter())),

          Positioned.fill(
            child: FittedBox(
              fit: BoxFit.contain,
              child: SizedBox(
                width: kDesignWidth,
                height: kDesignHeight,
                child: _content(digits),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _content(String? digits) {
    return Stack(
      fit: StackFit.expand,
      children: [
        /* ── Logo ──
           The asset is 500×500 with its ink 5px shy of every edge, so a 180
           box lands the mark itself at 176 — the reference's measure. */
        Positioned(
          left: (kDesignWidth - 180) / 2,
          top: 126,
          width: 180,
          height: 180,
          child: Image.asset('assets/logo-color.png'),
        ),

        /* ── The PIN ──
           Reference ink: 1013.6×213 starting at y423 (the wireframe PNG
           measures 961×202 px, scaled by 1.0547). Inter 284 w700 paints the
           wireframe's own "123456" at 1012×211 — the same box — so there is
           deliberately no horizontal squeeze here: the figures are
           proportional (a run of 1s is far narrower than a run of 8s) and
           squashing every code to one fixed measure would distort whichever
           digits come up. */
        Positioned(
          left: 0,
          right: 0,
          top: 405,
          child: Text(
            digits ?? '------',
            textAlign: TextAlign.center,
            style: inter(
              size: 284,
              weight: FontWeight.w700,
              height: 1.0,
              color: digits == null
                  ? const Color(0xFF036839).withValues(alpha: 0.35)
                  : const Color(0xFF036839),
            ),
          ),
        ),

        /* ── Instruction line ──
           Ring icon 54 across with a 6px stroke, 18px of air, then the
           sentence; the row's centre sits at y705 like the reference. */
        Positioned(
          left: 521,
          right: 60,
          top: 679,
          height: 54,
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              _noteIcon(_noteIsError ? const Color(0xFF9E0000) : Colors.black),
              const SizedBox(width: 18),
              Expanded(
                child: Text(
                  _note,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: inter(
                    size: 36,
                    // The reference's line is 8% narrower than Inter at the
                    // same cap height — tighten the tracking to its measure.
                    letterSpacing: -1.7,
                    color: _noteIsError ? const Color(0xFF9E0000) : Colors.black,
                  ),
                ),
              ),
            ],
          ),
        ),

        /* ── Footer ──
           Tap re-polls; long-press opens the dashboard-address dialog, which
           is also what the offline note points people at. */
        Positioned(
          left: 0,
          right: 0,
          bottom: 0,
          child: GestureDetector(
            behavior: HitTestBehavior.opaque,
            onTap: _tick,
            onLongPress: _editServer,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                _foot('Device ID: ${widget.device.shortId}'),
                _sep(),
                _foot('Device Model: ${Platform.localHostname}'),
                _sep(),
                _foot('OS $_osName'),
                _sep(),
                _foot(
                  _offline || _error != null ? 'Offline' : 'Online',
                  color: _offline || _error != null
                      ? const Color(0xFF9E0000)
                      : const Color(0xFF036839),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }

  /// The reference's ⓘ: an outlined circle around a chunky dot-and-stem,
  /// drawn rather than set so the stroke stays 6px at any size.
  Widget _noteIcon(Color color) => Container(
        width: 54,
        height: 54,
        alignment: Alignment.center,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          border: Border.all(color: color, width: 6),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 7.4,
              height: 7.4,
              decoration: BoxDecoration(shape: BoxShape.circle, color: color),
            ),
            const SizedBox(height: 2.1),
            Container(
              width: 7.4,
              height: 15.8,
              decoration: BoxDecoration(
                color: color,
                borderRadius: BorderRadius.circular(1.5),
              ),
            ),
          ],
        ),
      );

  Widget _foot(String text, {Color color = Colors.black}) => Text(
        text,
        maxLines: 1,
        style: inter(
          size: 24,
          weight: FontWeight.w700,
          height: 1.0,
          color: color,
        ),
      );

  Widget _sep() => Padding(
        padding: const EdgeInsets.symmetric(horizontal: 9),
        child: Text(
          '|',
          style: inter(
            size: 24,
            weight: FontWeight.w700,
            height: 1.0,
            color: Colors.black,
          ),
        ),
      );
}
