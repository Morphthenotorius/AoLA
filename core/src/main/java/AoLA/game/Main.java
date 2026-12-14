package AoLA.game;

import AoLA.game.rules.SaveManager;
import AoLA.game.graphics.SoundManager;
import AoLA.game.screens.MenuScreen;
import AoLA.game.screens.GameScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import AoLA.game.rules.MapLeaderboard;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
    private Texture buttonNormalTexture;
    private Texture buttonHoverTexture;
    private Preferences preferences;
    private int bestScore;
    private Preferences settings;
    /** Saves. */
    public SaveManager saves;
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
        buttonNormalTexture = new Texture(Gdx.files.internal("ui/button_normal.png"));
        buttonHoverTexture = new Texture(Gdx.files.internal("ui/button_hover.png"));
        buttonNormalTexture.setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        uiPanel = new Texture(Gdx.files.internal("ui_panel.png"));
        uiPanel.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        buttonHoverTexture.setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        int edge = 6;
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
        soundManager.setMusicEnabled(settings.getBoolean("music", true));
        soundManager.setEffectsEnabled(settings.getBoolean("effects", true));
        fogEnabled = settings.getBoolean("fog", false);
        setScreen(new MenuScreen(this));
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
        titleFont.dispose();
        wingsTexture.dispose();
        buttonHoverTexture.dispose();
        skullTexture.dispose();
        soundManager.dispose();
    }
}
