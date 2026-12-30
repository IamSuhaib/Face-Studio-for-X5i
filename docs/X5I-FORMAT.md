# HONOR Watch X5i face files

Read in two faces downloaded by HONOR Health, and confirmed on 2026-12-30 by sending faces made by this app to a real watch: digits, hands and pictures chosen by a value. HONOR's own files are not in this repository. Numbers are little-endian unless noted.

The file starts with `5AA53412`, like those of the Choice Watch 2i. Its header, tables and rules are described in [Windch](https://github.com/Aidem12/Windch#watch-face-format). This is what changes or was added here.

## Version

Faces for the X5i have versions that start with `qxzhzn.4.0.`; those for the 2i, `qxzhzn.2.0.`.

## Header and tables

- `0x20` and `0xAC`: where the preview starts, just after the tables. `0x68`: the name, 32 bytes.
- `0xB0`: ten pairs (how many, where), one for each type: 0 elements, 2 single pictures, 3 picture sets, 4 animations, 7 rules, 9 groups.
- Each entry has 16 bytes: `id, 0, where, size`. The id of anything but an element is `type << 24 | number`.
- An element has 16 bytes: id of what it shows, `y << 16 | x`, `0`, and its size as `height << 16 | width` (0 for numbers).

## Pictures

Each has a head of 12 bytes: `0x28` for one picture or `0x00020028 | how many << 8` for a set; `height << 16 | width`; and the size of what follows. In a set, the size of each picture comes first.

**Big ones**, 256 colors: the 12-byte LVGL 9 header (`0x19`, type `0x0A`, two bytes of flags, width, height, bytes per row rounded up to 64, two zeros), then 256 colors of 4 bytes (blue, green, red, opacity) and one byte per point, uncompressed.

**Small ones**, `AJPG`:

| Bytes | What it is |
|---|---|
| 0–3 | `AJPG` |
| 4–7 | width and height, 2 bytes each, multiples of 16 |
| 8–11 | size of the opacity |
| 12–13 | `1`: 4 bits of opacity per point, the low half first. `0x0101`: 8 bits, used for the hands |
| 14, 15 | how much of the right and of the bottom is padding |
| 16… | opacity in pairs (value, times), then a baseline JPEG without subsampling |

A background can also be a plain JPEG, with `0x0C28` as its head.

## Preview and background

The preview is 242 × 280, with 256 colors. The background is six big pictures, overlapping by two points, that a group (type 9) puts together.

## Rules

- **Hands**: the same words as on the 2i. The picture is 40 × 390 and turns around (20, 195).
- **Pictures chosen by steps**: the second word is 0 (`0x03E80000` on the 2i).
- Sources seen for lines around a corner: `0x4108` battery, `0x2310` percentage of the calorie goal, each with 11 pictures.

## Not known

- What the value 12 at `0x1E` means.
- Whether type 4 animations work. Neither of the two faces has them, so the app doesn't send any.
