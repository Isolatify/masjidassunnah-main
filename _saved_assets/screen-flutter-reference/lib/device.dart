import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'api.dart';
import 'theme.dart';

/// Kept in sync with pubspec.yaml (`version:`) — surfaced in the pairing
/// screen's footer so a device in the field can be identified over the phone.
const String kAppVersion = '1.0.0';

/// `flutter run --dart-define=PREVIEW=1` shows the board without a pairing —
/// a design check that needs no device row in the dashboard. Never set it in a
/// build you hand out: a previewed display never reports itself.
const bool kPreviewBoard = bool.fromEnvironment('PREVIEW');

/// Everything the screen remembers between launches. Identity (id + secret)
/// and the pairing itself are written the moment they exist, so relaunching
/// resumes on the display instead of asking for a code again.
class DeviceState extends ChangeNotifier {
  DeviceState._({
    required this.id,
    required this.deviceId,
    required this.secret,
    required this.status,
    required this.code,
    required this.name,
    required this.colorHex,
    required this.serverUrl,
  });

  /// Generated once per install; the dashboard row's primary key. Replaced
  /// only if the dashboard has no row for us any more ([reidentify]).
  String id;

  /// Human-readable install id ("WIN-8F3A2B") shown in the footer.
  final String deviceId;

  /// Proves ownership to the API — never leaves the device.
  String secret;

  String status; // pending | paired
  String? code;
  String? name;
  String colorHex;
  String serverUrl;

  bool get isPaired => status == 'paired';

  Color get brand => parseColor(colorHex, kDefaultBrand);

  Api get api => Api(serverUrl);

  static const _kId = 'screen.id';
  static const _kDeviceId = 'screen.deviceId';
  static const _kSecret = 'screen.secret';
  static const _kStatus = 'screen.status';
  static const _kCode = 'screen.code';
  static const _kName = 'screen.name';
  static const _kColor = 'screen.color';
  static const _kServer = 'screen.serverUrl';

  /// What the build is pointed at until someone overrides it on the device:
  /// the dev server here, the dashboard's LAN address in production (set with
  /// `flutter run --dart-define=SERVER_URL=http://192.168.1.20:3000`, or by
  /// long-pressing the pairing screen's footer).
  static const String kDefaultServer = String.fromEnvironment(
    'SERVER_URL',
    defaultValue: 'http://localhost:3000',
  );

  static String _hex(Random random, int bytes) {
    final sb = StringBuffer();
    for (var i = 0; i < bytes; i++) {
      sb.write((random.nextInt(256)).toRadixString(16).padLeft(2, '0'));
    }
    return sb.toString();
  }

  /// RFC-4122 shaped v4 uuid, made from [random] — no extra dependency.
  static String _uuid(Random random) {
    final b = List<int>.generate(16, (_) => random.nextInt(256));
    b[6] = (b[6] & 0x0f) | 0x40;
    b[8] = (b[8] & 0x3f) | 0x80;
    String slice(int start, int end) => b
        .sublist(start, end)
        .map((v) => v.toRadixString(16).padLeft(2, '0'))
        .join();
    return '${slice(0, 4)}-${slice(4, 6)}-${slice(6, 8)}-${slice(8, 10)}-${slice(10, 16)}';
  }

  static Future<DeviceState> load() async {
    final prefs = await SharedPreferences.getInstance();
    final random = Random.secure();

    var id = prefs.getString(_kId);
    var secret = prefs.getString(_kSecret);
    var deviceId = prefs.getString(_kDeviceId);

    if (id == null || secret == null) {
      id = _uuid(random);
      secret = _uuid(random);
      await prefs.setString(_kId, id);
      await prefs.setString(_kSecret, secret);
    }
    if (deviceId == null) {
      final platform = switch (defaultTargetPlatform) {
        TargetPlatform.android => 'AND',
        TargetPlatform.iOS => 'IOS',
        TargetPlatform.macOS => 'MAC',
        TargetPlatform.windows => 'WIN',
        TargetPlatform.linux => 'LNX',
        TargetPlatform.fuchsia => 'FUS',
      };
      deviceId = '$platform-${_hex(random, 3).toUpperCase()}';
      await prefs.setString(_kDeviceId, deviceId);
    }

    return DeviceState._(
      id: id,
      deviceId: deviceId,
      secret: secret,
      status: prefs.getString(_kStatus) ?? 'pending',
      code: prefs.getString(_kCode),
      name: prefs.getString(_kName),
      colorHex: prefs.getString(_kColor) ?? '#0f4a36',
      serverUrl: prefs.getString(_kServer) ?? kDefaultServer,
    );
  }

  Future<void> _set(String key, String? value) async {
    final prefs = await SharedPreferences.getInstance();
    if (value == null) {
      await prefs.remove(key);
    } else {
      await prefs.setString(key, value);
    }
  }

  /// First launch (or the row was deleted): mint the pairing code.
  Future<String> register() async {
    final code = await api.register(id: id, deviceId: deviceId, secret: secret);
    this.code = code;
    await _set(_kCode, code);
    notifyListeners();
    return code;
  }

  /// Poll result: picks up pairing, plus the latest name/color. A 404 wipes
  /// the identity so the next call starts a clean registration.
  Future<ScreenStatus> refreshStatus() async {
    final result = await api.status(id: id, secret: secret);
    status = result.status;
    code = result.code ?? code;
    name = result.name;
    colorHex = result.color ?? colorHex;
    await _set(_kStatus, status);
    await _set(_kCode, code);
    await _set(_kName, name);
    await _set(_kColor, colorHex);
    notifyListeners();
    return result;
  }

  /// The dashboard unlinked this display, or its row disappeared.
  Future<void> resetPairing() async {
    status = 'pending';
    await _set(_kStatus, 'pending');
    notifyListeners();
  }

  /// The dashboard has no row for us (fresh database, or a wiped secret): take
  /// a fresh identity so the next registration creates a new row instead of
  /// colliding with a primary key we no longer own.
  Future<void> reidentify() async {
    final random = Random.secure();
    id = _uuid(random);
    secret = _uuid(random);
    status = 'pending';
    code = null;
    name = null;
    await _set(_kId, id);
    await _set(_kSecret, secret);
    await _set(_kStatus, 'pending');
    await _set(_kCode, null);
    await _set(_kName, null);
    notifyListeners();
  }

  Future<void> setServerUrl(String url) async {
    serverUrl = url.trim();
    await _set(_kServer, serverUrl);
    notifyListeners();
  }

  /// Short form of the install id, same shape the dashboard prints: 3F2A-91C4.
  String get shortId {
    final hex = id.replaceAll('-', '').substring(0, 8).toUpperCase();
    return '${hex.substring(0, 4)}-${hex.substring(4)}';
  }
}
