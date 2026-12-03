/// The slice of `/api/prayer/timings` the board renders, plus the rule that
/// picks the prayer the headline is counting down to.
library;

/// One day as the API returns it: `HH:MM` wall-clock times.
class BoardDay {
  const BoardDay({
    required this.dateKey,
    required this.timings,
    required this.iqamah,
  });

  final String dateKey; // YYYY-MM-DD
  final Map<String, String> timings; // Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha
  final Map<String, String> iqamah; // fajr, dhuhr, asr, maghrib, isha

  factory BoardDay.fromJson(Map<String, dynamic> json) {
    String str(Object? v) => v is String ? v : '';

    final timings = <String, String>{};
    final rawTimings = json['timings'];
    if (rawTimings is Map) {
      rawTimings.forEach((k, v) => timings['$k'] = str(v));
    }
    final iqamah = <String, String>{};
    final rawIqamah = json['iqamah'];
    if (rawIqamah is Map) {
      rawIqamah.forEach((k, v) => iqamah['$k'] = str(v));
    }
    return BoardDay(
      dateKey: str(json['dateKey']),
      timings: timings,
      iqamah: iqamah,
    );
  }

  /// "04:04" on this day, or "" when the API hasn't sent it.
  String time(String key) {
    final raw = timings[key] ?? '';
    return raw.length >= 5 ? raw.substring(0, 5) : '';
  }

  /// The iqamah box under a prayer; sunrise has none, so it reads "--".
  String iqamahFor(String key) => iqamah[key] ?? '--';
}

/// The six columns the strip shows, in board order. Sunrise is the odd one out
/// (no iqamah), which is why it sits between Fajr and Dhuhr.
const List<String> kColumnKeys = [
  'Fajr',
  'Sunrise',
  'Dhuhr',
  'Asr',
  'Maghrib',
  'Isha',
];

const List<String> kColumnLabels = [
  'FAJR',
  'SHURUQ',
  'DHUHR',
  'ASR',
  'MAGHRIB',
  'ISHA',
];

/// The five prayers the call to prayer counts down to — sunrise is not a
/// prayer, so it never becomes the target.
const List<String> kAthanKeys = ['Fajr', 'Dhuhr', 'Asr', 'Maghrib', 'Isha'];

class NextPrayer {
  const NextPrayer({required this.name, required this.key, required this.at});

  final String name; // display label, e.g. "Asr"
  final String key; // timing key, e.g. "Asr"
  final DateTime at; // the athan moment
}

DateTime? _athanAt(BoardDay day, String key) {
  final time = day.time(key);
  if (time.isEmpty) return null;
  final at = DateTime.tryParse('${day.dateKey}T$time:00');
  return at;
}

/// The next athan after [now], looking through the preloaded week so the
/// countdown rolls over into tomorrow's Fajr after Isha.
NextPrayer? nextAthan(List<BoardDay> days, DateTime now) {
  NextPrayer? best;
  for (final day in days) {
    for (final key in kAthanKeys) {
      final at = _athanAt(day, key);
      if (at == null || !at.isAfter(now)) continue;
      if (best == null || at.isBefore(best.at)) {
        best = NextPrayer(name: _label(key), key: key, at: at);
      }
    }
  }
  return best;
}

String _label(String key) => switch (key) {
      'Fajr' => 'Fajr',
      'Dhuhr' => 'Dhuhr',
      'Asr' => 'Asr',
      'Maghrib' => 'Maghrib',
      _ => 'Isha',
    };

String two(int value) => value.toString().padLeft(2, '0');

/// 24-hour clock, "15:01".
String hhmm(DateTime t) => '${two(t.hour)}:${two(t.minute)}';

/// The countdown split into its three pill-sized pieces.
List<String> countdownParts(Duration d) => [
      two(d.inHours),
      two(d.inMinutes % 60),
      two(d.inSeconds % 60),
    ];
