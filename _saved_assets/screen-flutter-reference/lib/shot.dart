import 'dart:io';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/scheduler.dart';

/// `flutter build/run --dart-define=SHOT=C:\temp\board.png` writes one PNG of
/// the screen a few seconds in. It captures the app's own frame rather than
/// the desktop, which keeps design checks possible on a locked or headless
/// machine — and costs nothing when the define is absent (the default).
const String kShotPath = String.fromEnvironment('SHOT');

/// Captures the widget painted inside the [RepaintBoundary] keyed by [key]
/// after [delayMs] and writes it to [path]. Deliberately fire-and-forget: a
/// missing file is a debug convenience failing, never a crash.
Future<void> captureOnce(
  GlobalKey key,
  String path, {
  int delayMs = 4000,
}) async {
  if (path.isEmpty) return;
  try {
    await Future<void>.delayed(Duration(milliseconds: delayMs));
    final context = key.currentContext;
    final boundary = context?.findRenderObject();
    if (boundary is! RenderRepaintBoundary) return;

    // One repaint pass so the frame is guaranteed painted before reading it.
    await SchedulerBinding.instance.endOfFrame;
    final ui.Image image = await boundary.toImage(pixelRatio: 1.0);
    final bytes = await image.toByteData(format: ui.ImageByteFormat.png);
    image.dispose();
    if (bytes == null) return;

    final file = File(path);
    await file.parent.create(recursive: true);
    await file.writeAsBytes(bytes.buffer.asUint8List(), flush: true);
    debugPrint('screen capture written to $path');
  } catch (e) {
    debugPrint('screen capture failed: $e');
  }
}
