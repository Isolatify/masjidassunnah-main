import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

import 'board_data.dart';

/// Why the device talks to the dashboard's own API instead of Supabase: the
/// device holds only a per-install secret, every write stays behind the
/// dashboard's service role and the anon key never leaves the server.
class ApiException implements Exception {
  ApiException(this.message, {this.statusCode});

  final String message;
  final int? statusCode;

  /// The server has no row for this install (fresh device, or the table was
  /// reset) — the caller should register again.
  bool get notRegistered => statusCode == 404;

  bool get unreachable => statusCode == null;

  @override
  String toString() => message;
}

class ScreenStatus {
  const ScreenStatus({
    required this.status,
    this.name,
    this.color,
    this.code,
  });

  final String status; // pending | paired
  final String? name;
  final String? color;
  final String? code;

  bool get isPaired => status == 'paired';
}

class Api {
  Api(this.base);

  final String base;

  static const Duration _timeout = Duration(seconds: 10);

  Uri _uri(String path) => Uri.parse('$base$path');

  Future<http.Response> _post(String path, Map<String, Object?> body) async {
    try {
      return await http
          .post(
            _uri(path),
            headers: {'content-type': 'application/json'},
            body: jsonEncode(body),
          )
          .timeout(_timeout);
    } on Exception {
      throw ApiException('Could not reach the dashboard at $base');
    }
  }

  Map<String, dynamic> _decode(http.Response res) {
    try {
      final json = jsonDecode(res.body);
      if (json is Map<String, dynamic>) return json;
    } on FormatException {
      // fall through — a proxy error page, not JSON
    }
    throw ApiException(
      'Unexpected answer from the dashboard (HTTP ${res.statusCode})',
      statusCode: res.statusCode,
    );
  }

  /// Called once per install: mints the pairing code the screen displays and
  /// starts the heartbeat that reads as Online in the dashboard.
  Future<String> register({
    required String id,
    required String deviceId,
    required String secret,
  }) async {
    final res = await _post('/api/screens/register', {
      'id': id,
      'deviceId': deviceId,
      'secret': secret,
    });
    final json = _decode(res);
    if (res.statusCode != 200 || json['success'] != true) {
      throw ApiException(
        '${json['error'] ?? 'The dashboard refused to register this screen'}',
        statusCode: res.statusCode,
      );
    }
    return json['code'] as String;
  }

  /// Pairing check + heartbeat. 404 means the row is gone (or the secret no
  /// longer matches) — the caller re-registers.
  Future<ScreenStatus> status({
    required String id,
    required String secret,
  }) async {
    final res = await _post('/api/screens/status', {'id': id, 'secret': secret});
    final json = _decode(res);
    if (res.statusCode == 404) {
      throw ApiException('Screen not registered', statusCode: 404);
    }
    if (res.statusCode != 200 || json['success'] != true) {
      throw ApiException(
        '${json['error'] ?? 'Status check failed'}',
        statusCode: res.statusCode,
      );
    }
    return ScreenStatus(
      status: '${json['status'] ?? 'pending'}',
      name: json['name'] as String?,
      color: json['color'] as String?,
      code: json['code'] as String?,
    );
  }

  /// A week of times from [dateKey] (7 requests answered in parallel), the
  /// same payload the dashboard's board renders.
  Future<List<BoardDay>> timings({
    required String dateKey,
    int days = 7,
  }) async {
    final url = '/api/prayer/timings?date=$dateKey&days=$days';
    http.Response res;
    try {
      res = await http.get(_uri(url)).timeout(_timeout);
    } on Exception {
      throw ApiException('Could not reach the dashboard at $base');
    }
    final json = _decode(res);
    if (json['success'] != true) {
      throw ApiException('${json['error'] ?? 'Prayer times failed'}',
          statusCode: res.statusCode);
    }
    final list = json['days'];
    if (list is! List) return const [];
    return list
        .whereType<Map<String, dynamic>>()
        .map(BoardDay.fromJson)
        .toList();
  }
}

/// "#0f4a36" / "0f4a36" / anything unusable → the default colorway.
Color parseColor(Object? raw, Color fallback) {
  var value = raw is String ? raw.trim() : '';
  if (value.startsWith('#')) value = value.substring(1);
  if (value.length == 6 || value.length == 8) {
    final code = int.tryParse(value, radix: 16);
    if (code != null) {
      final rgb = value.length == 8 ? code : 0xFF000000 | code;
      return Color(rgb);
    }
  }
  return fallback;
}
