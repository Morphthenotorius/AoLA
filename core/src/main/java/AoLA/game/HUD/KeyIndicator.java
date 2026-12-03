package AoLA.game.HUD;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.GdxRuntimeException;

/** Draws the health frame and collected-key indicators. */
public class KeyIndicator {
    /** Scale used for the key and frame artwork. */
    public static final float SCALE = 2.3f;
    /** Nominal frame height before scaling. */
    public static final float FRAME_H = 35f;
    private static final float DRAW_W = 150f * SCALE;
    private static final float REF_SRC_W = 2240f;
    private static final float K = DRAW_W / REF_SRC_W;
    private static final float BAR_X = 32f * SCALE;
    private static final float BAR_Y = 8f * SCALE;

    private static final class Frame {
        Texture texture;
        int w, h;
        int bx0, by0, bx1, by1;
    }
    private final Frame[][] frames = new Frame[3][4];
    private int keyCount = 0;
    /**
     * Loads the health and key indicator frames.
     */
    public KeyIndicator() {
        String[] names = {"high", "middle", "low"};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                String path = "health bars/" + names[i] + "/" + names[i]
                    + "_keyindicator_key" + j + ".png";
                frames[i][j] = loadFrame(path);
            }
        }
    }
    /** Reads a pixel alpha value.
     * @param pm source pixmap
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return alpha from zero to 255
     */
    private static int alpha(Pixmap pm, int x, int y) {
        return pm.getPixel(x, y) & 0xFF; // RGBA8888
    }
    /** Loads the key artwork and measures its bar opening.
     * @param path internal asset path
     * @return prepared frame
     */
    private static Frame loadFrame(String path) {
        Pixmap pm = new Pixmap(Gdx.files.internal(path));
        if (pm.getFormat() != Pixmap.Format.RGBA8888) {
            Pixmap c = new Pixmap(pm.getWidth(), pm.getHeight(), Pixmap.Format.RGBA8888);
            c.drawPixmap(pm, 0, 0);
            pm.dispose();
            pm = c;
        }
        int w = pm.getWidth(), h = pm.getHeight();
        int cx = w / 2;
        int bestS = 0, bestE = 0, s = -1;
        for (int y = 0; y <= h; y++) {
            boolean clear = y < h && alpha(pm, cx, y) <= 10;
            if (clear) {
                if (s < 0) s = y;
            } else if (s >= 0) {
                if (y - s > bestE - bestS) { bestS = s; bestE = y; }
                s = -1;
            }
        }
        if (bestE <= bestS) {
            pm.dispose();
            throw new GdxRuntimeException("Bar daxili sahəsi tapılmadı: " + path);
        }
        int ym = (bestS + bestE) / 2;
        int l = cx;
        while (l > 0 && alpha(pm, l - 1, ym) <= 10) l--;
        int r = cx;
        while (r < w - 1 && alpha(pm, r + 1, ym) <= 10) r++;
        r++;
        Frame f = new Frame();
        f.w = w;
        f.h = h;
        f.bx0 = l;
        f.bx1 = r;
        f.by0 = h - bestE;
        f.by1 = h - bestS;
        // Fully transparent pixels can retain bright RGB values from the cutout.
        // Clear those values before filtering to prevent pale fringes.
        Pixmap cleaned = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        cleaned.setBlending(Pixmap.Blending.None);
        cleaned.drawPixmap(pm, 0, 0);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int pixel = cleaned.getPixel(x, y);
                // Keep only the three keys; the old portrait and bar are drawn separately.
                boolean keyArea = x >= Math.round(w * 0.24f) && x < Math.round(w * 0.61f)
                    && y < Math.round(h * 0.27f);
                if (!keyArea || (pixel & 0xff) <= 10) cleaned.drawPixel(x, y, 0);
            }
        }
        // Frames are drawn at about 345 pixels wide. Upload a smaller texture to
        // keep the twelve health/key combinations inexpensive on desktop GPUs.
        Pixmap compact = new Pixmap(Math.max(1, w / 4), Math.max(1, h / 4), Pixmap.Format.RGBA8888);
        compact.setBlending(Pixmap.Blending.None);
        compact.setFilter(Pixmap.Filter.NearestNeighbour);
        compact.drawPixmap(cleaned, 0, 0, w, h, 0, 0, compact.getWidth(), compact.getHeight());
        Texture t = new Texture(compact);
        compact.dispose();
        cleaned.dispose();
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        f.texture = t;
        return f;
    }
    /**
     * Sets the displayed key count, clamped from zero to three.
     * @param count number of collected keys
     */
    public void setKeyCount(int count) {
        keyCount = Math.max(0, Math.min(3, count));
    }
    /** Selects the artwork for a health percentage.
     * @param health current health percentage
     * @return tier index from zero to two
     */
    private static int tierFor(float health) {
        if (health > 50) return 0;
        if (health > 20) return 1;
        return 2;
    }
    /**
     * Calculates the health bar rectangle for the selected frame.
     * @param fx frame horizontal position
     * @param fy frame vertical position
     * @param health health percentage
     * @param out rectangle receiving the calculated bounds
     * @return the supplied rectangle containing the bar bounds
     */
    public Rectangle getBarRect(float fx, float fy, float health, Rectangle out) {
        Frame f = frames[tierFor(health)][keyCount];
        float inset = 1f;
        return out.set(fx + BAR_X + inset, fy + BAR_Y + inset,
            Math.max(0f, (f.bx1 - f.bx0) * K - inset * 2f),
            Math.max(0f, (f.by1 - f.by0) * K - inset * 2f));
    }
    /** Returns the transparent portrait area inside the current frame.
     * @param fx frame horizontal position
     * @param fy frame vertical position
     * @param health health percentage
     * @param out rectangle receiving the calculated bounds
     * @return the supplied rectangle
     */
    public Rectangle getPortraitRect(float fx, float fy, float health, Rectangle out) {
        Frame f = frames[tierFor(health)][keyCount];
        float x = fx + BAR_X - f.bx0 * K;
        float y = fy + BAR_Y - f.by0 * K;
        float size = Math.min(f.w * 0.20f, f.h * 0.86f) * K;
        return out.set(x + f.w * 0.01f * K, y + f.h * 0.02f * K, size, size);
    }
    /**
     * Draws the frame for the current health and key count.
     * @param batch sprite batch used for drawing
     * @param fx frame horizontal position
     * @param fy frame vertical position
     * @param health health percentage
     */
    public void render(SpriteBatch batch, float fx, float fy, float health) {
        Frame f = frames[tierFor(health)][keyCount];
        float x = fx + BAR_X - f.bx0 * K;
        float y = fy + BAR_Y - f.by0 * K;
        batch.draw(f.texture, x, y, f.w * K, f.h * K);
    }
    /**
     * Disposes all indicator textures.
     */
    public void dispose() {
        for (Frame[] row : frames) {
            for (Frame f : row) {
                f.texture.dispose();
            }
        }
    }
}
