#!/usr/bin/env python3
"""Writes the colour tables the game reads from app/src/main/assets/art/grade_<slot>.png.

Each table is a strip of 32 squares of 32x32 (1024x32). The game re-colours its whole-day place
paintings through it for that part of the day (after the daylight grade in the morning and at noon).

  python3 tools/make_grade_tables.py           # the current washes, baked in (pagi, siang, malam)
  python3 tools/make_grade_tables.py --blank   # untouched strips, to paint from scratch

To paint one: open the strip next to a screenshot of a place, apply the same adjustments to both
(curves, warmth, a wash), keep the strip's size, and save it as PNG under the same name. Delete a
file to fall back to the built-in look for that part of the day.
"""
import struct, sys, zlib

N = 32
TINTS = {'pagi': 0x22FFF6E0, 'siang': 0x1AFFFFFF, 'malam': 0x66080A20}  # Art.placeTint

def png(path, w, h, px):
    raw = b''.join(b'\x00' + bytes(c for p in px[y * w:(y + 1) * w] for c in (p >> 16 & 255, p >> 8 & 255, p & 255)) for y in range(h))
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    with open(path, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))

def strip(tint):
    a = (tint >> 24 & 255) / 255
    tr, tg, tb = tint >> 16 & 255, tint >> 8 & 255, tint & 255
    s = 255 / (N - 1); px = []
    for g in range(N):
        for x in range(N * N):
            b, r = divmod(x, N)
            R, G, B = r * s, g * s, b * s
            px.append((round(R + (tr - R) * a) << 16) | (round(G + (tg - G) * a) << 8) | round(B + (tb - B) * a))
    return px

if __name__ == '__main__':
    blank = '--blank' in sys.argv
    for name, tint in TINTS.items():
        png(f'app/src/main/assets/art/grade_{name}.png', N * N, N, strip(0 if blank else tint))
        print('wrote', name)
