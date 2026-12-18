package AoLA.game.HUD;

import AoLA.game.entities.Concrete.Akber_V;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.math.Rectangle;
import java.util.HashSet;
import java.util.HashMap;
import com.badlogic.gdx.Gdx;
import java.util.Map;
import java.util.Set;

/** Draws and updates health, keys, score, time and the transformation meter. */
public class HUD {
    private static final Color PANEL = new Color(0.055f, 0.07f, 0.11f, 0.95f);
    private static final Color BORDER = new Color(0.28f, 0.35f, 0.48f, 1f);
    private static final Color MUTED = new Color(0.66f, 0.73f, 0.84f, 1f);
    private static final Color ACTIVE = new Color(0.41f, 0.95f, 0.76f, 1f);

    private final Texture pixel;
    private final Texture portraitRim;
    private final Texture hudFrame;
    private final Texture hypertrixIcon;
    private final Player player;
    private final BitmapFont font;
    private final HealthBar healthBar = new HealthBar();
    private final KeyIndicator keyIndicator = new KeyIndicator();
    private final Rectangle portraitRect = new Rectangle();
    private final Map<String, Texture> portraits = new HashMap<>();
    private final CoinCounter coinCounter;
    private final GameTimer timer;
    private final Rectangle bar = new Rectangle();
    private final Color previousFontColor = new Color();
    private final int totalKeys;
    private TextureRegion keyIcon;
    private int keyCount;

    /** Creates the HUD and its owned textures.
     * @param font shared font used for labels
     * @param player player whose state is displayed
     * @param maze map supplying key information
     */
    public HUD(BitmapFont font, Player player, MazeMap maze) {
        this.font = font;
        this.player = player;
        coinCounter = new CoinCounter(font);
        timer = new GameTimer(font);
        Pixmap image = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        image.setColor(Color.WHITE);
        image.fill();
        pixel = new Texture(image);
        image.dispose();
        portraitRim = createPortraitRim();
        hudFrame = new Texture(Gdx.files.internal("hud/hud_frame.png"));
        hudFrame.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        hypertrixIcon = createHypertrixIcon();

        Set<Integer> ids = new HashSet<>();
        MapLayer keys = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        if (keys != null) {
            for (MapObject object : keys.getObjects()) {
                Integer id = object.getProperties().get("keyId", Integer.class);
                if (id != null && object instanceof TextureMapObject) {
                    ids.add(id);
                    if (keyIcon == null) keyIcon = ((TextureMapObject) object).getTextureRegion();
                }
            }
        }
        totalKeys = ids.size();
    }

    /** Updates the timer and smooth health display.
     * @param delta elapsed unpaused time in seconds
     */
    public void update(float delta) {
        healthBar.update(delta);
        timer.update(delta);
    }

    /** Draws the HUD inside the supplied viewport.
     * @param batch active sprite batch
     * @param x viewport left edge
     * @param y viewport bottom edge
     * @param width viewport width
     * @param height viewport height
     */
    public void render(SpriteBatch batch, float x, float y, float width, float height) {
        float top = y + height - 18f;
        float left = x + 18f;
        float right = x + width - 230f;
        float previousScaleX = font.getData().scaleX;
        float previousScaleY = font.getData().scaleY;
        previousFontColor.set(font.getColor());

        float health = healthBar.getHealth();

        float frameWidth = 400f;
        float frameHeight = frameWidth * hudFrame.getHeight() / hudFrame.getWidth();

        float frameX = left;
        float frameY = top - frameHeight;
        if (Gdx.graphics.isFullscreen()) {
            frameY += 10f;
        }
        batch.setColor(Color.WHITE);
        batch.draw(hudFrame, frameX, frameY, frameWidth, frameHeight);

        keyIndicator.setKeyCount(keyCount);
        keyIndicator.renderFrameKeys(
            batch, frameX, frameY, frameWidth, frameHeight, health
        );

        healthBar.renderFrameBars(
            batch,
            frameX,
            frameY,
            frameWidth,
            frameHeight,
            player.getStamina(),
            player.getMaxStamina()
        );

// The Location of the profile
        portraitRect.set(
            frameX + frameWidth * 0.062f,
            frameY + frameHeight * 0.165f,
            frameWidth * 0.232f,
            frameWidth * 0.232f
        );
// The Location Of Health percentage
        bar.set(
            frameX + frameWidth * 0.36f,
            frameY + frameHeight * 0.43f,
            frameWidth * 0.56f,
            frameHeight * 0.09f
        );
        String basePortraitPath = player.getHudPortraitPath();
        String suffix = health <= 20f ? "_low" : health <= 50f ? "_middle" : "";
        String portraitPath = basePortraitPath.replace(".png", suffix + ".png");
        if (!Gdx.files.internal(portraitPath).exists()) portraitPath = basePortraitPath;
        Texture portrait = portraits.get(portraitPath);
        if (portrait == null && Gdx.files.internal(portraitPath).exists()) {
            portrait = loadCircularPortrait(portraitPath);
            portrait.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            portraits.put(portraitPath, portrait);
        }
        batch.setColor(Color.WHITE);
        if (portrait != null) {
            batch.draw(portrait, portraitRect.x, portraitRect.y,
                portraitRect.width, portraitRect.height);
        }
        batch.setColor(Color.WHITE);

        if (player instanceof Akber_V) drawHypertrix(batch, (Akber_V) player, x + 54f, y + 54f);
        font.getData().setScale(0.50f);
        font.setColor(Color.WHITE);

        font.setColor(Color.WHITE);
        coinCounter.render(batch, right + 16f, top - 39f, 24f, 24f);
        timer.render(batch, right + 21f, top - 77f, 26f, right + 50f);
        font.getData().setScale(previousScaleX, previousScaleY);
        font.setColor(previousFontColor);
        batch.setColor(Color.WHITE);
    }

    /** Loads a portrait with a circular transparent mask without changing its asset.
     * @param path portrait asset path
     * @return texture owned by the HUD
     */
    private Texture loadCircularPortrait(String path) {
        Pixmap source = loadPortraitSource(path);
        Pixmap masked = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        masked.setBlending(Pixmap.Blending.None);
        float cx = source.getWidth() / 2f, cy = source.getHeight() / 2f;
        float radius = Math.min(cx, cy);
        for (int py = 0; py < source.getHeight(); py++) {
            for (int px = 0; px < source.getWidth(); px++) {
                float dx = px + 0.5f - cx, dy = py + 0.5f - cy;
                if (dx * dx + dy * dy <= radius * radius) masked.drawPixel(px, py, source.getPixel(px, py));
            }
        }
        Texture texture = new Texture(masked);
        source.dispose();
        masked.dispose();
        return texture;
    }

    /** Loads a character's portrait for the current health tier.
     * @param path original portrait asset path
     * @return pixmap owned by the caller
     */
    private Pixmap loadPortraitSource(String path) {
        String[] names = {"Akber_V", "AlphaAlien", "Embercore", "Fangrage", "Howlstrike", "Rushclaw"};
        String name = path.substring(path.lastIndexOf('/') + 1).replace("_middle", "").replace("_low", "").replace(".png", "");
        int row = -1;
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                row = i;
                break;
            }
        }
        if (row < 0 || !Gdx.files.internal("hud/portraits_bust.png").exists()) {
            return new Pixmap(Gdx.files.internal(path));
        }

        int column = path.endsWith("_low.png") ? 2 : path.endsWith("_middle.png") ? 1 : 0;
        Pixmap sheet = new Pixmap(Gdx.files.internal("hud/portraits_bust.png"));
        int[] columnEdges = {0, 335, 665, 1024};
        int left = columnEdges[column] * sheet.getWidth() / 1024;
        int right = columnEdges[column + 1] * sheet.getWidth() / 1024;
        int[] rowTop = {0, 294, 556, 819, 1055, 1290};
        int[] rowBottom = {288, 550, 815, 1048, 1283, 1528};
        int top = rowTop[row] * sheet.getHeight() / 1536;
        int bottom = rowBottom[row] * sheet.getHeight() / 1536;
        int minX = right, minY = bottom, maxX = left, maxY = top;
        for (int py = top; py < bottom; py++) {
            for (int px = left; px < right; px++) {
                if ((sheet.getPixel(px, py) & 0xff) >= 190) {
                    minX = Math.min(minX, px);
                    minY = Math.min(minY, py);
                    maxX = Math.max(maxX, px + 1);
                    maxY = Math.max(maxY, py + 1);
                }
            }
        }
        if (maxX > minX && maxY > minY) {
            left = minX;
            right = maxX;
            top = minY;
            bottom = maxY;
        }
        int sourceWidth = right - left;
        int sourceHeight = bottom - top;
        int size = 256;
        // Frame the head more closely while keeping it within the circular opening.
        float scale = Math.min(size * 1.12f / sourceWidth, size * 1.20f / sourceHeight);
        int drawWidth = Math.round(sourceWidth * scale);
        int drawHeight = Math.round(sourceHeight * scale);
        Pixmap portrait = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        portrait.setBlending(Pixmap.Blending.None);
        portrait.setFilter(Pixmap.Filter.NearestNeighbour);
        // Center wider, side-facing faces within the circular frame.
        float horizontalShift = "Fangrage".equals(name) ? -0.06f
            : "Howlstrike".equals(name) ? -0.04f : 0f;
        portrait.drawPixmap(sheet, left, top, sourceWidth, sourceHeight,
            (size - drawWidth) / 2 + Math.round(size * horizontalShift),
            Math.round(size * 0.06f), drawWidth, drawHeight);
        sheet.dispose();
        return portrait;
    }

    /** Creates a pixel-art circular outline for the transparent portraits.
     * @return texture owned by the HUD
     */
    private Texture createPortraitRim() {
        Pixmap image = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        image.setColor(0.05f, 0.05f, 0.06f, 1f);
        image.drawCircle(32, 32, 30);
        image.drawCircle(32, 32, 29);
        image.setColor(0.38f, 0.37f, 0.40f, 1f);
        image.drawCircle(32, 32, 28);
        Texture result = new Texture(image);
        result.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        image.dispose();
        return result;
    }

    /** Creates the black and white watch symbol displayed inside the timer.
     * @return texture owned by the HUD
     */
    private Texture createHypertrixIcon() {
        Pixmap image = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        image.setColor(0.08f, 0.08f, 0.09f, 1f);
        image.fillCircle(32, 32, 30);
        image.setColor(0.35f, 0.36f, 0.38f, 1f);
        image.drawCircle(32, 32, 27);
        image.setColor(0.91f, 0.95f, 0.96f, 1f);
        image.fillTriangle(18, 17, 46, 17, 32, 32);
        image.fillTriangle(18, 47, 46, 47, 32, 32);
        Texture result = new Texture(image);
        result.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        image.dispose();
        return result;
    }

    /** Draws the remaining transformation or recharge time as a circular meter.
     * @param batch active sprite batch
     * @param akber player whose transformation is displayed
     * @param cx horizontal center
     * @param cy vertical center
     */
    private void drawHypertrix(SpriteBatch batch, Akber_V akber, float cx, float cy) {
        final int segments = 48;
        boolean recharging = akber.isRecharging();
        float progress = recharging ? akber.getRechargeProgress()
            : akber.isTransformed() ? akber.getFormProgress() : 1f;
        int filled = Math.max(0, Math.min(segments, Math.round(progress * segments)));
        for (int i = 0; i < segments; i++) {
            float angle = 90f - i * 360f / segments;
            float radians = angle * com.badlogic.gdx.math.MathUtils.degreesToRadians;
            float px = cx + com.badlogic.gdx.math.MathUtils.cos(radians) * 28f;
            float py = cy + com.badlogic.gdx.math.MathUtils.sin(radians) * 28f;
            if (i < filled) batch.setColor(recharging ? Color.RED : Color.GREEN);
            else batch.setColor(0.22f, 0.22f, 0.24f, 0.9f);
            batch.draw(pixel, px - 2f, py - 2f, 4f, 4f);
        }
        batch.setColor(Color.WHITE);
        batch.draw(hypertrixIcon, cx - 23f, cy - 23f, 46f, 46f);
    }

    /** Adds one collected coin to the score. */
    public void addCoin() { coinCounter.addCoin(); }
    /** Updates the number of keys shown.
     * @param count collected key count
     */
    public void setKeyCount(int count) { keyCount = count; }
    /** Returns the score.
     * @return current coin score
     */
    public int getScore() { return coinCounter.getScore(); }

    /** Restores the number of collected coins shown by the HUD.
     * @param coins saved coin count
     */
    public void setCoins(int coins) { coinCounter.setCoins(coins); }
    /** Returns the timer.
     * @return the gameplay timer
     */
    public GameTimer getTimer() { return timer; }
    /** Returns the health bar.
     * @return the health bar state
     */
    public HealthBar getHealthBar() { return healthBar; }

    /** Releases textures and other resources owned by the HUD. */
    public void dispose() {
        pixel.dispose();
        portraitRim.dispose();
        hypertrixIcon.dispose();
        healthBar.dispose();
        hudFrame.dispose();
        keyIndicator.dispose();
        for (Texture portrait : portraits.values()) portrait.dispose();
        coinCounter.dispose();
        timer.dispose();
    }
}
