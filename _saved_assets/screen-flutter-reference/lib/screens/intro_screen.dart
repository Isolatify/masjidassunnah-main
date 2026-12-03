import 'dart:async';

import 'package:flutter/material.dart';

import '../theme.dart';

/// Launch: the small color logo rises from the bottom to the middle and
/// "Screens" settles in under it. Short — it is a splash, not a gate; the
/// routing decision (pairing vs. the display) happens behind it.
class IntroScreen extends StatefulWidget {
  const IntroScreen({super.key, required this.brand, required this.onDone});

  final Color brand;
  final VoidCallback onDone;

  @override
  State<IntroScreen> createState() => _IntroScreenState();
}

class _IntroScreenState extends State<IntroScreen>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 1600),
  );

  Timer? _done;

  @override
  void initState() {
    super.initState();
    _controller.forward();
    _done = Timer(const Duration(milliseconds: 2200), () {
      if (mounted) widget.onDone();
    });
  }

  @override
  void dispose() {
    _done?.cancel();
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final rise = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0.0, 0.62, curve: Curves.easeOutCubic),
    );
    final settle = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0.4, 0.85, curve: Curves.easeOut),
    );

    return ColoredBox(
      color: Colors.white,
      child: LayoutBuilder(
        builder: (context, constraints) {
          return FittedBox(
            fit: BoxFit.contain,
            child: SizedBox(
              width: kDesignWidth,
              height: kDesignHeight,
              child: Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Transform.translate(
                      offset: Offset(0, (1 - rise.value) * 320),
                      child: Opacity(
                        opacity: rise.value,
                        child: Image.asset(
                          'assets/logo-color.png',
                          height: 150,
                        ),
                      ),
                    ),
                    const SizedBox(height: 48),
                    Transform.translate(
                      offset: Offset(0, (1 - settle.value) * 40),
                      child: Opacity(
                        opacity: settle.value,
                        child: Text(
                          'Screens',
                          style: korolev(
                            size: 64,
                            weight: FontWeight.w700,
                            color: widget.brand,
                            letterSpacing: 8,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          );
        },
      ),
    );
  }
}
