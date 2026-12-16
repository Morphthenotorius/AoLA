package AoLA.game.screens;

import AoLA.game.entities.Concrete.Akber_V;
import AoLA.game.entities.Concrete.Enemies.ArcaneMage;
import AoLA.game.HUD.HUD;
import AoLA.game.Main;
import AoLA.game.Trap;
import AoLA.game.Utilities.CameraShake;
import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Enemies.Ghost;
import AoLA.game.entities.Abstract.EnemyFactory;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.entities.Concrete.Enemies.IronKnight;
import AoLA.game.entities.Concrete.Enemies.Skeleton;
import AoLA.game.managers.CollisionManager;
import AoLA.game.managers.ParticleManager;
import AoLA.game.rules.GameRules;
import AoLA.game.rules.SaveManager;
import AoLA.game.world.MazeMap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Coordinates the gameplay world, HUD, and pause menu. */
public class GameScreen implements Screen {

    private List<Enemy> enemies;
    private ParticleManager particleManager;

    private static final float EXIT_REACH_DISTANCE = 48f;

    private final Main game;
    private final String mapPath;

    private Player player;
    private MazeMap maze;
    private GameRules gameRules;
    private CollisionManager collisionManager;

    private static final int VIEW_WIDTH = 1280;
    private static final int VIEW_HEIGHT = 720;
    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private OrthographicCamera camera;
    private CameraShake cameraShake = new CameraShake();

    private HUD hud;
    private DoorArrow doorArrow;

    private final TextureRegion pausePanel;

    private boolean paused = false;

    private boolean omnitrixRechargePending = false;

    private boolean timeoutSoundPlayed = false;

    private final MenuButton resumeButton =
        new MenuButton("Resume", new Color(0.16f, 0.48f, 0.24f, 1f));

    private final MenuButton loadMapButton =
        new MenuButton("Load Map", new Color(0.15f, 0.30f, 0.60f, 1f));

    private final MenuButton settingsButton =
        new MenuButton("Settings", new Color(0.20f, 0.35f, 0.55f, 1f));

    private final MenuButton restartButton =
        new MenuButton("Restart", new Color(0.62f, 0.20f, 0.17f, 1f));

    private final MenuButton leaderboardButton =
        new MenuButton("Leaderboard", new Color(0.15f, 0.30f, 0.60f, 1f));

    private final MenuButton exitButton =
        new MenuButton("Exit to Menu", new Color(0.30f, 0.30f, 0.34f, 1f));

    private final MenuButton[] pauseButtons = {
        resumeButton,
        loadMapButton,
        settingsButton,
        restartButton,
        leaderboardButton,
        exitButton
    };

    /**
     * Creates the game screen.
     * @param game shared game resources
     */
    public GameScreen(Main game) {
        this(game, MazeMap.MAP_PATH);
    }

    /**
     * Creates the game screen.
     * @param game shared game resources
     * @param mapPath selected map path
     */
    public GameScreen(Main game, String mapPath) {
        this.game = game;
        this.mapPath = mapPath;
        particleManager = new ParticleManager();
        MenuButton.applySkin(
            pauseButtons,
            game.buttonNormal,
            game.buttonHover
        );

        pausePanel = new TextureRegion(game.uiPanel);
    }

    /** Initializes or resets the selected map and gameplay resources. */
    private void startGame() {

        omnitrixRechargePending = false;

        if (player != null) {
            player.dispose();
        }

        if (enemies != null) {
            for (Enemy enemy : enemies) {
                enemy.dispose();
            }
        }

        if (hud != null) {
            hud.dispose();
        }

        if (doorArrow != null) {
            doorArrow.dispose();
        }

        if (maze != null) {
            maze.dispose();
        }

        SaveManager.Snapshot saved = game.saves.loadState(mapPath);
        if (saved != null) {
            game.selectedAlienPath = AoLA.game.entities.Concrete.aliens.Alien.restoreSpritePath(saved.alienPath);
        }
        maze = new MazeMap(game.batch, mapPath);
        maze.spawnCoins();
        gameRules = new GameRules();
        game.saves.loadKeys(mapPath, gameRules);

        collisionManager = new CollisionManager(
            maze,
            gameRules,
            () -> {
                game.saves.saveKeys(mapPath, gameRules);
                game.soundManager.playKeySound();
            }
        );

        collisionManager.restoreCollectedKeys();
        game.soundManager.playGameMusic();

        doorArrow = new DoorArrow();

        Vector2 exit = maze.getExitPosition();
        doorArrow.setTarget(exit.x, exit.y);

        Vector2 spawn = maze.getPlayerSpawn();

        player = game.selectedAlienPath != null
            ? new AoLA.game.entities.Concrete.AlienTestPlayer(spawn.x, spawn.y, collisionManager, game.selectedAlienPath)
            : new Akber_V(spawn.x, spawn.y, collisionManager);

        camera.position.set(
            spawn.x,
            spawn.y,
            0
        );

        hud = new HUD(game.menuFont, player, maze);
        hud.setKeyCount(gameRules.getCollectedKeyCount());
        if (saved != null) {
            player.setPosition(new Vector2(saved.x, saved.y));
            player.setHealth(saved.health);
            hud.setCoins(saved.coins);
            hud.getTimer().setElapsedSeconds(saved.elapsed);
            camera.position.set(saved.x, saved.y, 0);
        }

        paused = false;

        // Enemy list
        enemies = new ArrayList<>();
        cameraShake = new CameraShake();

        List<EnemyFactory<? extends Enemy>> enemyFactories = Arrays.asList(Skeleton::new, IronKnight::new, ArcaneMage::new, Ghost::new);
        Random random = new Random();

        // Enemy spawn layer
        MapLayer enemyLayer = maze.getMap()
            .getLayers()
            .get(MazeMap.ENEMIES_OBJECT_LAYER);

        if (saved == null && enemyLayer != null) {

            for (MapObject object : enemyLayer.getObjects()) {

                if (!(object instanceof TiledMapTileMapObject)) {
                    continue;
                }

                TiledMapTileMapObject spawnEnemy =
                    (TiledMapTileMapObject) object;

                float x = spawnEnemy.getX();
                float y = spawnEnemy.getY();

                EnemyFactory<? extends Enemy> factory =
                    enemyFactories.get(random.nextInt(enemyFactories.size()));
                enemies.add(factory.create(x, y, x, y, player, collisionManager));
            }
        }
        if (saved != null && saved.enemies != null) {
            for (SaveManager.EnemyData data : saved.enemies) {
                EnemyFactory<? extends Enemy> factory;
                switch (data.type) {
                    case "Skeleton": factory = Skeleton::new; break;
                    case "IronKnight": factory = IronKnight::new; break;
                    case "ArcaneMage": factory = ArcaneMage::new; break;
                    case "Ghost": factory = Ghost::new; break;
                    default: continue;
                }
                Enemy enemy = factory.create(data.x, data.y, data.x, data.y, player, collisionManager);
                enemy.setHealth(data.health);
                enemies.add(enemy);
            }
        }
    }

    /** Stores player and enemy progress for the current map. */
    private void saveProgress() {
        if (player == null || hud == null || enemies == null || !player.isAlive()) return;
        SaveManager.Snapshot state = new SaveManager.Snapshot();
        state.x = player.getPosition().x;
        state.y = player.getPosition().y;
        state.health = player.getHealth();
        state.coins = hud.getScore();
        state.elapsed = hud.getTimer().getElapsedSeconds();
        state.akber10 = game.selectedAlienPath == null;
        state.alienPath = game.selectedAlienPath;
        for (Enemy enemy : enemies) {
            SaveManager.EnemyData data = new SaveManager.EnemyData();
            data.type = enemy.getClass().getSimpleName();
            data.x = enemy.getPosition().x;
            data.y = enemy.getPosition().y;
            data.health = enemy.getHealth();
            state.enemies.add(data);
        }
        game.saves.saveKeys(mapPath, gameRules);
        game.saves.saveState(mapPath, state);
    }

    /** {@inheritDoc} */
    @Override
    public void show() {

        if (maze == null) {

            camera = new OrthographicCamera();

            camera.setToOrtho(false, VIEW_WIDTH, VIEW_HEIGHT);
            hudCamera.setToOrtho(false, VIEW_WIDTH, VIEW_HEIGHT);

            startGame();
        }
    }

    /** Updates traps and checks contact with the player.
     * @param delta elapsed time in seconds
     */
    private void updateTraps(float delta) {
        for (Trap trap : maze.getTraps()) {
            trap.update(delta);
            Rectangle bounds = trap.getBounds();
            if (trap.canDamage() && bounds.overlaps(player.getBounds())) {
                player.takeDamage(trap.getDamage());
                trap.triggerCooldown(1f);
            }
        }
    }

    /** Checks whether the player reached the exit after collecting a key.
     * @return true when the victory condition is met
     */
    private boolean reachedExit() {

        if (gameRules.getCollectedKeyCount() <= 0) {
            return false;
        }

        Vector2 exit = maze.getExitPosition();

        float dx = player.getCenterX() - exit.x;

        float dy = player.getCenterY() - exit.y;

        return dx * dx + dy * dy <= EXIT_REACH_DISTANCE * EXIT_REACH_DISTANCE;
    }

    /** Saves the score, plays victory audio, and opens the victory screen. */
    private void showWin() {

        int score = hud.getScore();
        String mapId = AoLA.game.rules.MapLeaderboard.mapId(
            Gdx.files.internal(mapPath)
        );
        game.mapLeaderboard.submit(
            mapId,
            score,
            hud.getTimer().getElapsedSeconds()
        );
        game.saves.clear(mapPath);
        game.soundManager.stopGameMusic();
        game.soundManager.playVictorySound();

        game.setScreen(new YouWin(game, score, mapPath));

        dispose();
    }

    /** {@inheritDoc} */
    @Override
    public void render(float delta) {

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        int backBufferWidth = Gdx.graphics.getBackBufferWidth();
        int backBufferHeight = Gdx.graphics.getBackBufferHeight();
        if (width <= 0 || height <= 0 || backBufferWidth <= 0 || backBufferHeight <= 0) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            paused = !paused;

            if (paused) {
                game.soundManager.playPauseMusic();
            } else {
                game.soundManager.resumeGameMusic();
            }
        }

        float pauseTop = 0f;

        if (!paused) {

            int healthBefore = player.getHealth();
            maze.updateDoorAnimation(delta);

            if (player instanceof Akber_V) {
                Akber_V akber = (Akber_V) player;

                boolean wasActivating = akber.isActivatingOmnitrix();
                boolean wasTransformed = akber.isTransformed();
                boolean wasRecharging = akber.isRecharging();
                // 2 seconds before the timeout
                if (wasTransformed
                    && !timeoutSoundPlayed
                    && akber.getFormTime() <= 3f + delta) {

                    game.soundManager.playOmnitrixPowerDownSound();
                    timeoutSoundPlayed = true;
                }

                player.update(delta);

                // Transforming sound
                if (!wasActivating && akber.isActivatingOmnitrix()) {
                    game.soundManager.playOmnitrixTransformSound();
                }

                // Alien Time Out
                if (wasTransformed && !akber.isTransformed()) {
                    timeoutSoundPlayed = false;
                    omnitrixRechargePending = true;
                }
                // The Watch is going to be ready once more
                if (omnitrixRechargePending
                    && wasRecharging
                    && !akber.isRecharging()) {

                    game.soundManager.playOmnitrixReadySound();
                    omnitrixRechargePending = false;
                    timeoutSoundPlayed = false;
                }
            } else {
                player.update(delta);
            }

            particleManager.update(delta);

            boolean wasAttacking = player.isAttacking();
            boolean attackPressed = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
            if (player.handleAttackInput(attackPressed, delta, enemies)) {
                cameraShake.shake(2f, 0.12f);
                game.soundManager.playEnemyHitSound();
                for (Enemy enemy : enemies) {
                    if (enemy.isAlive() && enemy.isHurt()) {
                        float hitX = enemy.getPosition().x + enemy.getWidth() / 2f;
                        float hitY = enemy.getPosition().y + enemy.getHeight() / 2f;
                        particleManager.spawnMeleeHit(
                            hitX,
                            hitY,
                            hitX - player.getCenterX(),
                            hitY - player.getCenterY()
                        );
                    }
                }
            }

// Add a light swing trail and camera shake when an attack begins, even if it misses.
            if (!wasAttacking && player.isAttacking()) {
                float dirX = 0f;
                float dirY = 0f;

                if (player.getCurrentDirection().name().equals("RIGHT")) {
                    dirX = 1f;
                } else if (player.getCurrentDirection().name().equals("LEFT")) {
                    dirX = -1f;
                } else if (player.getCurrentDirection().name().equals("UP")) {
                    dirY = 1f;
                } else if (player.getCurrentDirection().name().equals("DOWN")) {
                    dirY = -1f;
                }

                particleManager.spawnSwingArc(player.getCenterX(), player.getCenterY(), dirX, dirY);
                cameraShake.shake(0.6f, 0.05f);
            }
            updateTraps(delta);
            int collectedCoins =
                collisionManager.collectCoins(player);

            for (int i = 0; i < collectedCoins; i++) {
                hud.addCoin();
                game.soundManager.playCoinSound();
            }
            maze.updateCoinRespawns(delta, player.getBounds());

            for (Enemy enemy : enemies) {
                enemy.update(delta);
            }

            if (player.getHealth() < healthBefore) {
                cameraShake.shake(3f, 0.15f);
                game.soundManager.playDamageSound();
            }

            // Game over
            if (!player.isAlive()) {

                int score = hud.getScore();

                game.saves.clear(mapPath);
                game.soundManager.stopGameMusic();
                game.soundManager.playGameOverSound();

                game.setScreen(
                    new GameOverScreen(game, score, mapPath)
                );

                dispose();
                return;
            }

            // Normal exit check
            if (reachedExit()) {
                showWin();
                return;
            }

            hud.update(delta);
            doorArrow.update(delta);

            hud.getHealthBar().setHealth(
                player.getHealth()
            );

            hud.setKeyCount(
                gameRules.getCollectedKeyCount()
            );

        } else {

            float panelHeight = Math.min(490f, height * 0.92f);
            float panelWidth = Math.min(380f, width * 0.90f);
            float panelY = (height - panelHeight) / 2f;
            float buttonHeight = Math.min(40f, panelHeight * 0.08f);
            float gap = Math.min(8f, panelHeight * 0.016f);
            float buttonWidth = Math.min(220f, panelWidth * 0.72f);
            pauseTop = panelY + panelHeight * 0.70f;
            for (int i = 0; i < pauseButtons.length; i++) {
                float centerY = pauseTop - buttonHeight / 2f - i * (buttonHeight + gap);
                pauseButtons[i].setBounds(width / 2f, centerY, buttonWidth, buttonHeight);
            }

            if (handlePauseClicks()) {
                return;
            }
        }

        applyPlayfieldViewport(backBufferWidth, backBufferHeight);
        renderWorld(paused ? 0f : delta);
        renderHud();
        Gdx.gl.glViewport(0, 0, backBufferWidth, backBufferHeight);
        game.batch.setProjectionMatrix(game.camera.combined);
        game.shapeRenderer.setProjectionMatrix(game.camera.combined);

        if (paused) {
            drawPauseMenu(width, height, pauseTop);
        }
    }

    /** Centers the playfield while preserving its aspect ratio.
     * @param width back-buffer width
     * @param height back-buffer height
     */
    static void applyPlayfieldViewport(int width, int height) {
        float scale = Math.min((float) width / VIEW_WIDTH, (float) height / VIEW_HEIGHT);
        int viewWidth = Math.min(width, Math.max(1, Math.round(VIEW_WIDTH * scale)));
        int viewHeight = Math.min(height, Math.max(1, Math.round(VIEW_HEIGHT * scale)));
        Gdx.gl.glViewport((width - viewWidth) / 2, (height - viewHeight) / 2, viewWidth, viewHeight);
    }

    /** Draws the map, entities and optional fog.
     * @param shakeDelta elapsed time used by camera shake
     */
    private void renderWorld(float shakeDelta) {
        camera.position.set(
            player.getCenterX(),
            player.getCenterY(),
            0f
        );

        if (shakeDelta > 0f) {
            cameraShake.apply(camera, shakeDelta);
        }
        camera.update();

        ScreenUtils.clear(
            0.15f,
            0.15f,
            0.2f,
            1f
        );

        maze.render(camera);

        game.batch.setProjectionMatrix(
            camera.combined
        );

        game.batch.begin();

        maze.renderObjects(game.batch);
        maze.renderTraps(game.batch);
        maze.renderDoorAnimation(game.batch);

        player.render(game.batch);

        for (Enemy enemy : enemies) {
            enemy.render(game.batch);
        }

        particleManager.render(game.batch);

        doorArrow.render(
            game.batch,
            player.getCenterX(),
            player.getCenterY()
        );

        game.batch.end();

        if (game.isFogEnabled()) {
            drawFog();
        }

    }

    /** Draws the HUD in screen coordinates. */
    private void renderHud() {
        game.batch.setProjectionMatrix(
            hudCamera.combined
        );

        game.batch.begin();

        hud.render(
            game.batch,
            0,
            0,
            VIEW_WIDTH,
            VIEW_HEIGHT
        );

        game.batch.end();

    }

    /** Covers the world outside the player's visible radius. */
    private void drawFog() {
        float centerX = player.getCenterX();
        float centerY = player.getCenterY();
        float radius = 180f;
        float outerRadius = (camera.viewportWidth + camera.viewportHeight) * camera.zoom * 2f;
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(Color.BLACK);
        int segments = 96;
        for (int i = 0; i < segments; i++) {
            float angle1 = com.badlogic.gdx.math.MathUtils.PI2 * i / segments;
            float angle2 = com.badlogic.gdx.math.MathUtils.PI2 * (i + 1) / segments;
            float innerX1 = centerX + com.badlogic.gdx.math.MathUtils.cos(angle1) * radius;
            float innerY1 = centerY + com.badlogic.gdx.math.MathUtils.sin(angle1) * radius;
            float innerX2 = centerX + com.badlogic.gdx.math.MathUtils.cos(angle2) * radius;
            float innerY2 = centerY + com.badlogic.gdx.math.MathUtils.sin(angle2) * radius;
            float outerX1 = centerX + com.badlogic.gdx.math.MathUtils.cos(angle1) * outerRadius;
            float outerY1 = centerY + com.badlogic.gdx.math.MathUtils.sin(angle1) * outerRadius;
            float outerX2 = centerX + com.badlogic.gdx.math.MathUtils.cos(angle2) * outerRadius;
            float outerY2 = centerY + com.badlogic.gdx.math.MathUtils.sin(angle2) * outerRadius;
            game.shapeRenderer.triangle(innerX1, innerY1, outerX1, outerY1, outerX2, outerY2);
            game.shapeRenderer.triangle(innerX1, innerY1, outerX2, outerY2, innerX2, innerY2);
        }
        game.shapeRenderer.end();
        game.shapeRenderer.setProjectionMatrix(game.camera.combined);
    }

    /** Handles pause-menu actions.
     * @return true if the current screen was replaced
     */
    private boolean handlePauseClicks() {

        if (resumeButton.isClicked()) {

            paused = false;
            game.soundManager.resumeGameMusic();

        } else if (loadMapButton.isClicked()) {
            saveProgress();
            game.setScreen(new LevelSelectScreen(game, this));
            return true;

        } else if (settingsButton.isClicked()) {
            game.setScreen(new SettingsScreen(game, this));
            return true;

        } else if (restartButton.isClicked()) {

            game.saves.clear(mapPath);
            startGame();

        } else if (leaderboardButton.isClicked()) {

            game.setScreen(
                new LeaderBoardScreen(game, this,mapPath)
            );

            return true;

        } else if (exitButton.isClicked()) {

            saveProgress();
            game.setScreen(
                new MenuScreen(game)
            );

            dispose();

            return true;
        }

        return false;
    }

    /** Draws the pause overlay and buttons.
     * @param width window width
     * @param height window height
     * @param top top position of the button group
     */
    private void drawPauseMenu(
        int width,
        int height,
        float top
    ) {

        float scale = MenuButton.scaleFor(
            width,
            height
        );

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        game.shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        game.shapeRenderer.setColor(
            0f,
            0f,
            0f,
            0.7f
        );

        game.shapeRenderer.rect(
            0f,
            0f,
            width,
            height
        );

        game.shapeRenderer.end();

        float panelWidth = Math.min(
            380f,
            width * 0.90f
        );

        float panelHeight = Math.min(
            490f,
            height * 0.92f
        );

        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;

        game.batch.begin();

        game.batch.draw(
            pausePanel,
            panelX,
            panelY,
            panelWidth,
            panelHeight
        );

        game.batch.end();

        game.shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        for (MenuButton button : pauseButtons) {
            button.drawShape(game.shapeRenderer);
        }

        game.shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        game.batch.begin();

        MenuButton.drawCentered(
            game.batch,
            game.menuFont,
            "PAUSED",
            1.15f * Math.min(scale, panelWidth / 380f),
            width / 2f,
            panelY + panelHeight * 0.84f
        );

        for (MenuButton button : pauseButtons) {
            button.drawText(
                game.batch,
                game.menuFont,
                scale
            );
        }

        game.batch.end();
    }

    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {

        game.resizeCamera(width, height);
    }

    /** {@inheritDoc} */
    @Override
    public void pause() {
    }

    /** {@inheritDoc} */
    @Override
    public void resume() {
    }

    /** {@inheritDoc} */
    @Override
    public void hide() {
    }

    /** {@inheritDoc} */
    @Override
    public void dispose() {

        if (player != null) {
            player.dispose();
            player = null;
        }

        if (enemies != null) {

            for (Enemy enemy : enemies) {
                enemy.dispose();
            }

            enemies.clear();
            enemies = null;
        }

        if (hud != null) {
            hud.dispose();
            hud = null;
        }

        if (doorArrow != null) {
            doorArrow.dispose();
            doorArrow = null;
        }

        if(particleManager != null){
            particleManager.dispose();
        }

        if (maze != null) {
            maze.dispose();
            maze = null;
        }

    }
}
