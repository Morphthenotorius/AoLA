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
    public boolean akber10Selected = false;
    public String selectedAlienPath = null;
    public static final float WORLD_W = 640;
    public static final float WORLD_H = 480;
    public SpriteBatch batch;
    public ShapeRenderer shapeRenderer;
    public Texture trophyTexture;
    public Texture sandWatchTexture;
    public BitmapFont menuFont;
    public OrthographicCamera camera;
    public Viewport viewport;
    public NinePatch buttonNormal;
    public BitmapFont titleFont;
    public NinePatch buttonHover;
    public Texture skullTexture;
    public Texture wingsTexture;
    public Texture uiPanel;
    private Texture buttonNormalTexture;
    private Texture buttonHoverTexture;
    private Preferences preferences;
    private int bestScore;
    private Preferences settings;
    public SaveManager saves;
    public MapLeaderboard mapLeaderboard;
    private int windowWidth = 1280;
    private int windowHeight = 720;
    private boolean fogEnabled;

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
    public void resizeCamera(int width, int height) {
        if (width <= 0 || height <= 0) return;
        camera.setToOrtho(false, width, height);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);
    }
    public boolean isFogEnabled() { return fogEnabled; }

    public void setMusicEnabled(boolean enabled) {
        soundManager.setMusicEnabled(enabled);
        settings.putBoolean("music", enabled);
        settings.flush();
    }

    public void setEffectsEnabled(boolean enabled) {
        soundManager.setEffectsEnabled(enabled);
        settings.putBoolean("effects", enabled);
        settings.flush();
    }

    public void setFogEnabled(boolean enabled) {
        fogEnabled = enabled;
        settings.putBoolean("fog", enabled);
        settings.flush();
    }

    public int getBestScore() {
        return bestScore;
    }
    public float getBestTime() {
        return bestTime;
    }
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
