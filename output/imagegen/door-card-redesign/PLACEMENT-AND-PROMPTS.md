# Door and keycard redesign

Generated with the built-in imagegen tool and packaged with Java ImageIO using nearest-neighbour sampling. Existing PNG paths and TSX tile counts are preserved. Door: 96×32, split into 3 adjacent 32-pixel tiles; the current runtime slides these tiles during opening. Keycards: seven copies of the same gold design, preserving all 7 local IDs, plus the same artwork in the legacy single-card PNG. Original PNG backups are kept here.

## Door prompt

Edit target Image 1: existing 96x32 pixel-art horizontal airlock door sprite. Image 2 is STYLE REFERENCE ONLY: silver-purple space lobby tiles. Redesign the door into a more polished premium sci-fi security door while preserving its exact wide 3:1 silhouette and top-down orthographic orientation. One single horizontal CLOSED door, intended to span three 32x32 game cells, logical 96x32 pixel art magnified with crisp square pixels. Pearl silver split sliding metal leaves, deep indigo/purple recessed frame, two matching vertical cyan locking lights at the ends, elegant cyan line across upper/lower frame, small golden keycard reader centered on the seam, layered brushed metal panel details, restrained brass locking bolts. Middle vertical seam exactly in the horizontal center. Symmetric, readable at 96x32. No upright doorway or arch, no perspective angle, no isometric view, no extra objects, no words, no labels, no watermark. Complete rectangular door edge-to-edge within its silhouette, transparent canvas outside the 3:1 rectangle only. Preserve use as a single continuous door image that can be cut into three equally sized square tiles. Not an animation sheet.

## Card prompt

Use case stylized-concept. A single beautiful production GAME PICKUP SPRITE: futuristic GOLD/YELLOW SECURITY KEYCARD for a top-down pixel-art space station game. Transparent background. One small horizontal rectangular access card, centered, dark indigo/slate beveled casing with a thick warm gold trim, luminous amber chip on left, tiny cyan status display on right, subtle white engraved circuit marks, NO writing, NO digits, NO letters. Sophisticated pearl-silver and purple metal corner clasps match an upscale spaceship lobby. Crisp hand-placed pixel-art design, logical 32x32 pixels magnified with hard square pixels; the card itself fits about 24x14 logical pixels inside the square. Direct overhead view with no perspective, no isometric angle, no dangling keyring, no surrounding scene or floor, no cast shadow beyond the card. Must be clearly recognizable at 32x32 and have a genuinely transparent background. One card only, not a sheet or collection. All in-game keys will reuse this same gold design.

## Placement plan

Coordinates are zero-based map cells, measured from top-left. The image shown by the user has unsaved edits, so these are suggestions for manual placement. The plan is checked against the saved map's walkable grid; do not overwrite the user's layout.

- Spawn platform: top-left (1,2), covering 3×3 cells; put the visual platform on Decor or a decoration object layer. Move the separate PlayerSpawn marker onto the platform's centre; the named PlayerSpawn marker itself is intentionally not rendered by the game.
- Potions: (3,11), (15,6). Use a dedicated pickupsObjects object layer. Potion artwork currently does not heal; pickup gameplay has not been connected. Do not put potion sprites on triggersObjects: the existing coin collector treats non-key sprites on that layer as coins.
- Three additional EnemySpawn tile objects on enemiesObjects: (25,3), (7,11), (27,16). Together with the two existing markers, this gives five random enemy spawns. Add them manually in Tiled after the artwork and object positions are settled.

