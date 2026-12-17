# Connected Main Lobby walls

The existing `main-lobby-tiles.tsx` contains 40 tiles in 8 columns. Floor/decor IDs
0–15 retain their original pixels, including the outside walls and corners.
The outside wall profile stays edge-aligned; the interior walls stay centred.
IDs 20–23 connect these two profiles without a diagonal or a cyan end cap. The
diagonal adapter IDs 40–55 were removed. IDs 16–19 are opposite-facing corners, 20–23 join an
outer border to an interior wall, and 24–39 form the full four-direction interior
wall set. Their `wallPart` property uses N (up), E (right), S (down), W (left) to
describe the connected directions. ID 24 is an isolated pillar, 29 is a vertical
interior wall, 34 a horizontal interior wall, and 39 a four-way crossing. The
passage preview labels every tile. All 144 compatible passage joins are checked
pixel by pixel. The original eight-wall-only strip below remains available.

Generated with the built-in imagegen tool, then normalized with the Java tool `tools/CreateLobbyWalls.java` so every orientation shares the same profile. The cyan rail is preserved as two logical pixels. All tiles are 32×32. The source corner and assembled preview are kept here.

Import `assets/maps/space/main-lobby-walls.tsx` into Tiled as an external tileset. All eight tiles are consecutive in one row:

| ID | Part |
|---|---|
| 0 | Top wall |
| 1 | Right wall |
| 2 | Bottom wall |
| 3 | Left wall |
| 4 | Top-left corner |
| 5 | Top-right corner |
| 6 | Bottom-left corner |
| 7 | Bottom-right corner |

For a 30×20 room perimeter, use tile 4 at (0,0), 5 at (29,0), 6 at (0,19), 7 at (29,19); repeat top tile 0 across x=1…28 at y=0, bottom tile 2 across x=1…28 at y=19, left tile 3 down x=0 at y=1…18, right tile 1 down x=29 at y=1…18. Coordinates start at zero. Place these on `Walls`; the floor stays on `ground`. Entry/exit openings may be left unpainted as needed. The original floor/statue assets remain available.

The Java tool checks 24 joins around a sample rectangular frame, comparing all 32 pixels at every shared edge. Individual images also exist under `assets/maps/space/main-lobby-walls/`.

## Imagegen prompt

Precise pixel-art asset edit using the attached existing 4x4 spaceship lobby tileset as STYLE REFERENCE only. Create ONE square TOP-LEFT WALL CORNER tile, not a sheet, no margins. This is a modular orthographic overhead 32x32 logical pixel tile enlarged with crisp hard square pixels. Outside of room is above and to the left; room interior is bottom-right. An L-shaped continuous sci-fi bulkhead turns 90 degrees from the horizontal top edge to the vertical left edge. Match pearl silver metal, dark purple/indigo outer trim and narrow bright cyan inner conduit of the reference. Both wall legs have IDENTICAL width and mirror-symmetric cross-sections, the horizontal leg reaches the right image edge, the vertical leg reaches the bottom image edge, no end caps. Trim about 6 logical pixels, silver structural panels about 16 pixels, cyan inner light 2 pixels, remaining inner area silver floor. A clean small 45-degree beveled join at the inside corner. Full opaque square, edge-to-edge. Uniform light, no unique decorative objects, no bolts clipped at borders, no writing, no grid, no transparent padding, no soft blur or gradients. It must be a simple mechanically consistent building block for a seamless wall kit.

