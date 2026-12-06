package AoLA.game.world;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

final class DoorOpening {
    private static final float DURATION = 0.30f;
    private final Rectangle bounds;
    private final boolean horizontal;
    private final Array<Sprite> tiles = new Array<>();
    private final float[] clipped = new float[20];
    private float elapsed;

    DoorOpening(Rectangle bounds) {
        this.bounds = bounds;
        horizontal = bounds.width >= bounds.height;
    }

    void addTile(TiledMapTileLayer.Cell cell, float x, float y) {
        Sprite sprite = new Sprite(cell.getTile().getTextureRegion());
        sprite.setPosition(x + cell.getTile().getOffsetX(), y + cell.getTile().getOffsetY());
        sprite.flip(cell.getFlipHorizontally(), cell.getFlipVertically());
        for (int turn = 0; turn < cell.getRotation(); turn++) {
            sprite.rotate90(false);
        }
        tiles.add(sprite);
    }

    boolean hasTiles() {
        return tiles.notEmpty();
    }

    boolean finished(float delta) {
        elapsed += delta;
        return elapsed >= DURATION;
    }

    void render(Batch batch) {
        float progress = Interpolation.smooth.apply(elapsed / DURATION);
        float midpointX = bounds.x + bounds.width / 2f;
        float midpointY = bounds.y + bounds.height / 2f;
        for (Sprite tile : tiles) {
            if (horizontal) {
                float shift = bounds.width * progress / 2f;
                drawPiece(batch, tile, bounds.x, bounds.y, midpointX, bounds.y + bounds.height, -shift, 0f);
                drawPiece(batch, tile, midpointX, bounds.y, bounds.x + bounds.width, bounds.y + bounds.height, shift, 0f);
            } else {
                float shift = bounds.height * progress / 2f;
                drawPiece(batch, tile, bounds.x, bounds.y, bounds.x + bounds.width, midpointY, 0f, -shift);
                drawPiece(batch, tile, bounds.x, midpointY, bounds.x + bounds.width, bounds.y + bounds.height, 0f, shift);
            }
        }
    }

    private void drawPiece(Batch batch, Sprite tile, float left, float bottom, float right, float top,
                           float dx, float dy) {
        // Clip to both the original half and the doorway after sliding.
        float x0 = Math.max(Math.max(left, tile.getX()), bounds.x - dx);
        float y0 = Math.max(Math.max(bottom, tile.getY()), bounds.y - dy);
        float x1 = Math.min(Math.min(right, tile.getX() + tile.getWidth()), bounds.x + bounds.width - dx);
        float y1 = Math.min(Math.min(top, tile.getY() + tile.getHeight()), bounds.y + bounds.height - dy);
        if (x0 >= x1 || y0 >= y1) {
            return;
        }

        float[] original = tile.getVertices();
        vertex(original, 0, tile, x0, y0, dx, dy, batch.getPackedColor());
        vertex(original, 5, tile, x0, y1, dx, dy, batch.getPackedColor());
        vertex(original, 10, tile, x1, y1, dx, dy, batch.getPackedColor());
        vertex(original, 15, tile, x1, y0, dx, dy, batch.getPackedColor());
        batch.draw(tile.getTexture(), clipped, 0, clipped.length);
    }

    private void vertex(float[] original, int index, Sprite tile, float x, float y,
                        float dx, float dy, float color) {
        float u = (x - tile.getX()) / tile.getWidth();
        float v = (y - tile.getY()) / tile.getHeight();
        clipped[index] = x + dx;
        clipped[index + 1] = y + dy;
        clipped[index + 2] = color;
        clipped[index + 3] = interpolateUv(original, 3, u, v);
        clipped[index + 4] = interpolateUv(original, 4, u, v);
    }

    private float interpolateUv(float[] original, int offset, float x, float y) {
        return MathUtils.lerp(
            MathUtils.lerp(original[offset], original[offset + 15], x),
            MathUtils.lerp(original[offset + 5], original[offset + 10], x), y);
    }
}
