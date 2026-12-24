#!/usr/bin/env bash
# Crashes of this game only, from a logcat dump: the emulator's own apps (Gmail, Play services) sometimes
# die on a slow runner, and that says nothing about the game. Usage: app_crashes.sh LOGCAT OUT [PACKAGE]
log="$1"; out="$2"; pkg="${3:-com.rudi.game}"
awk -v pkg="$pkg" '
  /FATAL EXCEPTION/ { if (n > 0 && ours) for (i = 1; i <= n; i++) print buf[i]; n = 0; ours = 0; keep = 31 }
  keep > 0 { buf[++n] = $0; keep--; if ($0 ~ ("Process: " pkg "([^.a-zA-Z_]|$)")) ours = 1 }
  END { if (n > 0 && ours) for (i = 1; i <= n; i++) print buf[i] }
' "$log" > "$out"
grep -A 3 "FATAL EXCEPTION" "$log" | grep "Process:" | grep -v "Process: $pkg\b" | sort -u | sed 's/^.*Process:/Other app crashed (ignored):/' || true
