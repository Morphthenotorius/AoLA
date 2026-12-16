package AoLA.game.HUD;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Draws the three collected-key indicators in the current HUD frame. */
public class KeyIndicator {
    private final Texture availableKey;
    private final Texture missingKey;
    private int keyCount;

    /** Creates small pixel-art key textures without loading the old health-bar images. */
    public KeyIndicator() {
        availableKey = createKey(true);
        missingKey = createKey(false);
    }

    /** Creates one key icon.
     * @param collected whether the key has been collected
     * @return a texture owned by this indicator
     */
    private Texture createKey(boolean collected) {
        Pixmap image = new Pixmap(24, 12, Pixmap.Format.RGBA8888);
        image.setColor(0.05f, 0.06f, 0.07f, 1f);
        image.fillCircle(6, 6, 5);
        image.fillRectangle(9, 4, 14, 5);
        image.fillRectangle(17, 8, 3, 3);
        image.fillRectangle(21, 8, 2, 2);
        image.setColor(collected ? new Color(0.96f, 0.56f, 0.03f, 1f)
                                 : new Color(0.37f, 0.40f, 0.43f, 1f));
        image.fillCircle(6, 6, 4);
        image.fillRectangle(9, 5, 12, 3);
        image.fillRectangle(17, 8, 2, 2);
        image.setColor(collected ? new Color(1f, 0.83f, 0.28f, 1f)
                                 : new Color(0.66f, 0.69f, 0.71f, 1f));
        image.drawLine(4, 3, 7, 3);
        image.drawLine(10, 5, 20, 5);
        image.setColor(0.08f, 0.09f, 0.10f, 1f);
        image.fillCircle(6, 6, 2);
        Texture texture = new Texture(image);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        image.dispose();
        return texture;
    }

    /** Updates the number of collected keys.
     * @param count key count, clamped between zero and three
     */
    public void setKeyCount(int count) {
        keyCount = Math.max(0, Math.min(3, count));
    }

    /** Draws one icon for each key position in the HUD frame.
     * @param batch active sprite batch
     * @param x frame left edge
     * @param y frame bottom edge
     * @param width frame width
     * @param height frame height
     * @param health current health (kept for compatibility with the HUD)
     */
    public void renderFrameKeys(SpriteBatch batch, float x, float y, float width,
                                float height, float health) {
        float iconWidth = width * 0.075f;
        float iconHeight = iconWidth / 2f;
        float startX = x + width * 0.39f;
        float keyY = y + height * 0.72f;
        batch.setColor(Color.WHITE);
        for (int i = 0; i < 3; i++) {
            batch.draw(i < keyCount ? availableKey : missingKey,
                startX + i * width * 0.087f, keyY, iconWidth, iconHeight);
        }
    }

    /** Releases both key textures. */
    public void dispose() {
        availableKey.dispose();
        missingKey.dispose();
    }
}
