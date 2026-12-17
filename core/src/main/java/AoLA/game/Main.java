package AoLA.game;

import AoLA.game.rules.SaveManager;
import AoLA.game.rules.CampaignProgress;
import AoLA.game.graphics.SoundManager;
import AoLA.game.screens.MenuScreen;
import AoLA.game.screens.GameScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import AoLA.game.rules.MapLeaderboard;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    /** Creates a Main instance. */
    public Main() { }

    /** Selected alien path. */
    public String selectedAlienPath = null;
    /** World w. */
    public static final float WORLD_W = 640;
    /** World h. */
    public static final float WORLD_H = 480;
    /** Batch. */
    public SpriteBatch batch;
    /** Shape renderer. */
    public ShapeRenderer shapeRenderer;
    /** Trophy texture. */
    public Texture trophyTexture;
    /** Sand watch texture. */
    public Texture sandWatchTexture;
    /** Menu font. */
    public BitmapFont menuFont;
    /** Camera. */
    public OrthographicCamera camera;
    /** Viewport. */
    public Viewport viewport;
    /** Button normal. */
    public NinePatch buttonNormal;
    /** Title font. */
    public BitmapFont titleFont;
    /** Button hover. */
    public NinePatch buttonHover;
    /** Skull texture. */
    public Texture skullTexture;
    /** Wings texture. */
    public Texture wingsTexture;
    /** Ui panel. */
    public Texture uiPanel;
    private Texture menuSpace, menuCloud, menuAstronaut, menuRocket, menuLine;
    private TextureRegion cloudRegion, astronautRegion, rocketRegion;
    private float menuAnimationTime;
    private Texture buttonNormalTexture;
    private Texture buttonHoverTexture;
    private Preferences preferences;
    private int bestScore;
    private Preferences settings;
    /** Saves. */
    public SaveManager saves;
    /** Locally stored campaign stage unlocks. */
    public CampaignProgress campaign;
    /** Map leaderboard. */
    public MapLeaderboard mapLeaderboard;
    private int windowWidth = 1280;
    private int windowHeight = 720;
    private boolean fogEnabled;

    /** Sound manager. */
    public SoundManager soundManager;
    private float bestTime;
    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu_font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 32;
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        menuFont = generator.generateFont(parameter);
        parameter.size = 64;
        titleFont = generator.generateFont(parameter);
        generator.dispose();
        skullTexture = new Texture(Gdx.files.internal("ui/skull.png"));
        wingsTexture = new Texture(Gdx.files.internal("ui/Wings.jpeg"));
        trophyTexture = new Texture(Gdx.files.internal("ui/trophy.png"));
        trophyTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        sandWatchTexture = new Texture(Gdx.files.internal("ui/SandWatch.png"), true);
        sandWatchTexture.setFilter(
            Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        wingsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        buttonNormalTexture = loadButtonTexture("ui/button_normal.png");
        buttonHoverTexture = loadButtonTexture("ui/button_hover.png");
        buttonNormalTexture.setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        menuSpace = new Texture(Gdx.files.internal("ui/menu_space.png"));
        menuCloud = new Texture(Gdx.files.internal("ui/menu_cloud.png"));
        menuAstronaut = new Texture(Gdx.files.internal("ui/menu_astronaut.png"));
        menuRocket = new Texture(Gdx.files.internal("ui/menu_rocket.png"));
        cloudRegion = new TextureRegion(menuCloud, 176, 184, 1852, 348);
        astronautRegion = new TextureRegion(menuAstronaut, 290, 174, 757, 824);
        rocketRegion = new TextureRegion(menuRocket, 495, 132, 784, 623);
        Pixmap linePixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        linePixel.setColor(1, 1, 1, 1);
        linePixel.fill();
        menuLine = new Texture(linePixel);
        linePixel.dispose();
        uiPanel = new Texture(Gdx.files.internal("ui_panel.png"));
        uiPanel.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        buttonHoverTexture.setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        int edge = 8;
        buttonNormal = new NinePatch(buttonNormalTexture, edge, edge, edge, edge);
        buttonHover = new NinePatch(buttonHoverTexture, edge, edge, edge, edge);
        skullTexture.setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        preferences = Gdx.app.getPreferences("AoLALeaderboard");
        mapLeaderboard = new MapLeaderboard(preferences);
        bestScore = preferences.getInteger("bestScore", 0);
        bestTime = preferences.getFloat("bestTime", -1f);
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        soundManager = new SoundManager();
        settings = Gdx.app.getPreferences("AoLASettings");
        saves = new SaveManager(Gdx.app.getPreferences("AoLASaves"));
        campaign = new CampaignProgress(Gdx.app.getPreferences("AoLACampaign"));
        soundManager.setMusicVolume(settings.getFloat("musicVolume",
            settings.getBoolean("music", true) ? 1f : 0f));
        soundManager.setEffectsEnabled(settings.getBoolean("effects", true));
        fogEnabled = settings.getBoolean("fog", false);
        setScreen(new MenuScreen(this));
    }

    /** Loads a compact button texture for the shared menu skin.
     * @param path internal image path
     * @return texture owned by this game
     */
    private Texture loadButtonTexture(String path) {
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap scaled = new Pixmap(216, 72, Pixmap.Format.RGBA8888);
        scaled.setBlending(Pixmap.Blending.None);
        scaled.setFilter(Pixmap.Filter.NearestNeighbour);
        scaled.drawPixmap(source, 0, 0, source.getWidth(), source.getHeight(), 0, 0, 216, 72);
        if (path.endsWith("button_normal.png")) {
            // Remove only dark background connected to the image edge.
            int w = scaled.getWidth(), h = scaled.getHeight();
            boolean[] visited = new boolean[w * h];
            java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<Integer>();
            for (int x = 0; x < w; x++) { queue.add(x); queue.add((h - 1) * w + x); }
            for (int y = 0; y < h; y++) { queue.add(y * w); queue.add(y * w + w - 1); }
            while (!queue.isEmpty()) {
                int pos = queue.removeFirst();
                if (visited[pos]) continue;
                visited[pos] = true;
                int x = pos % w, y = pos / w;
                int color = scaled.getPixel(x, y);
                if (((color >>> 24) & 255) > 8 || ((color >>> 16) & 255) > 8
                    || ((color >>> 8) & 255) > 8) continue;
                scaled.drawPixel(x, y, 0);
                if (x > 0) queue.add(pos - 1);
                if (x + 1 < w) queue.add(pos + 1);
                if (y > 0) queue.add(pos - w);
                if (y + 1 < h) queue.add(pos + w);
            }
        }
        // Both button images have empty margins above and below the frame.
        Pixmap cropped = new Pixmap(216, 56, Pixmap.Format.RGBA8888);
        cropped.setBlending(Pixmap.Blending.None);
        cropped.drawPixmap(scaled, 0, 8, 216, 56, 0, 0, 216, 56);
        Texture result = new Texture(cropped);
        cropped.dispose();
        scaled.dispose();
        source.dispose();
        return result;
    }
    /** Draws the animated space scene behind menu panels. Call between batch.begin and batch.end.
     * @param delta time since the previous frame
     * @param width screen width
     * @param height screen height
     */
    public void drawMenuBackground(float delta, float width, float height) {
        // Advance the animation using a capped frame interval.
        menuAnimationTime += Math.min(delta, 0.1f);
        float scale = Math.max(width / menuSpace.getWidth(), height / menuSpace.getHeight());
        float backgroundWidth = menuSpace.getWidth() * scale;
        float backgroundHeight = menuSpace.getHeight() * scale;
        batch.draw(menuSpace, (width - backgroundWidth) / 2f, (height - backgroundHeight) / 2f,
            backgroundWidth, backgroundHeight);

        // Draw translucent clouds that drift gently over the Earth.
        float cloudWidth = width * 0.32f;
        float cloudHeight = cloudWidth * cloudRegion.getRegionHeight() / cloudRegion.getRegionWidth();
        float drift = (float) Math.sin(menuAnimationTime * 0.18f) * width * 0.018f;
        batch.setColor(1f, 1f, 1f, 0.38f);
        batch.draw(cloudRegion, width * 0.05f + drift, height * 0.05f, cloudWidth, cloudHeight);
        batch.draw(cloudRegion, width * 0.62f - drift, height * 0.08f, cloudWidth, cloudHeight);
        batch.setColor(1f, 1f, 1f, 1f);

        // Position the rocket and move the astronaut with two sine waves.
        float rocketWidth = width * 0.13f;
        float rocketHeight = rocketWidth * rocketRegion.getRegionHeight() / rocketRegion.getRegionWidth();
        float rocketX = width * 0.82f;
        float rocketY = height * 0.62f;
        float astronautWidth = width * 0.075f;
        float astronautHeight = astronautWidth * astronautRegion.getRegionHeight() / astronautRegion.getRegionWidth();
        float astronautX = width * 0.72f + (float) Math.sin(menuAnimationTime * 0.7f) * width * 0.008f;
        float astronautY = height * 0.60f + (float) Math.sin(menuAnimationTime * 0.9f) * height * 0.008f;
        // Draw a line between the moving astronaut and the rocket.
        float startX = astronautX + astronautWidth * 0.25f;
        float startY = astronautY + astronautHeight * 0.63f;
        float endX = rocketX + rocketWidth * 0.04f;
        float endY = rocketY + rocketHeight * 0.42f;
        float dx = endX - startX, dy = endY - startY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        batch.setColor(0.75f, 0.82f, 0.88f, 1f);
        batch.draw(menuLine, startX, startY, 0, 0, length, Math.max(1f, width / 1200f),
            1f, 1f, angle, 0, 0, 1, 1, false, false);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(rocketRegion, rocketX, rocketY, rocketWidth, rocketHeight);
        batch.draw(astronautRegion, astronautX, astronautY, astronautWidth, astronautHeight);
    }

    /** Resize camera.
     * @param width width in pixels
     * @param height height in pixels
     */
    public void resizeCamera(int width, int height) {
        if (width <= 0 || height <= 0) return;
        camera.setToOrtho(false, width, height);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);
    }
    /** Checks whether fog enabled.
     * @return true when the condition is satisfied
     */
    public boolean isFogEnabled() { return fogEnabled; }

    /** Updates music enabled.
     * @param enabled whether the setting is enabled
     */
    public void setMusicEnabled(boolean enabled) {
        soundManager.setMusicEnabled(enabled);
        settings.putBoolean("music", enabled);
        settings.flush();
    }

    /** Saves the selected music level.
     * @param volume level between 0 and 1
     */
    public void setMusicVolume(float volume) {
        soundManager.setMusicVolume(volume);
        settings.putFloat("musicVolume", soundManager.getMusicVolume());
        settings.putBoolean("music", soundManager.isMusicEnabled());
        settings.flush();
    }

    /** Updates effects enabled.
     * @param enabled whether the setting is enabled
     */
    public void setEffectsEnabled(boolean enabled) {
        soundManager.setEffectsEnabled(enabled);
        settings.putBoolean("effects", enabled);
        settings.flush();
    }

    /** Updates fog enabled.
     * @param enabled whether the setting is enabled
     */
    public void setFogEnabled(boolean enabled) {
        fogEnabled = enabled;
        settings.putBoolean("fog", enabled);
        settings.flush();
    }

    /** Returns best score.
     * @return best score
     */
    public int getBestScore() {
        return bestScore;
    }
    /** Returns best time.
     * @return best time
     */
    public float getBestTime() {
        return bestTime;
    }
    /** Submit score.
     * @param score coin score
     * @param seconds elapsed time in seconds
     */
    public void submitScore(int score, float seconds) {
        boolean moreCoins = score > bestScore;
        boolean sameCoinsFaster = score == bestScore && score > 0
            && (bestTime < 0f || seconds < bestTime);
        if (moreCoins || sameCoinsFaster) {
            bestScore = score;
            bestTime = seconds;
            preferences.putInteger("bestScore", bestScore);
            preferences.putFloat("bestTime", bestTime);
            preferences.flush();
        }
    }
    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(windowWidth, windowHeight);
            } else {
                windowWidth = Gdx.graphics.getWidth();
                windowHeight = Gdx.graphics.getHeight();
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }
        super.render();
    }
    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        batch.dispose();
        shapeRenderer.dispose();
        menuFont.dispose();
        buttonNormalTexture.dispose();
        trophyTexture.dispose();
        sandWatchTexture.dispose();
        uiPanel.dispose();
        menuSpace.dispose();
        menuCloud.dispose();
        menuAstronaut.dispose();
        menuRocket.dispose();
        menuLine.dispose();
        titleFont.dispose();
        wingsTexture.dispose();
        buttonHoverTexture.dispose();
        skullTexture.dispose();
        soundManager.dispose();
    }
}
