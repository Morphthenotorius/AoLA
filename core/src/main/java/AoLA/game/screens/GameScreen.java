package AoLA.game.screens;

import AoLA.game.HUD.HUD;
import AoLA.game.Main;
import AoLA.game.Trap;
import AoLA.game.Utilities.CameraShake;
import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Abstract.EnemyFactory;
import AoLA.game.entities.Concrete.Akber_V;
import AoLA.game.entities.Concrete.Enemies.ArcaneMage;
import AoLA.game.entities.Concrete.Enemies.Ghost;
import AoLA.game.entities.Concrete.Enemies.IronKnight;
import AoLA.game.entities.Concrete.Enemies.Skeleton;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.graphics.FogRenderer;
import AoLA.game.managers.CollisionManager;
import AoLA.game.managers.ParticleManager;
import AoLA.game.rules.GameRules;
import AoLA.game.rules.CampaignProgress;
import AoLA.game.rules.SaveManager;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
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
    private final SaveManager.Snapshot arrival;
    private int stageStartCoins;
    private float stageStartElapsed;
    private boolean campaignRun;

    private Player player;
    private MazeMap maze;
    private GameRules gameRules;
    private CollisionManager collisionManager;

    private static final int VIEW_WIDTH = 1280;
    private static final int VIEW_HEIGHT = 720;
    private static final float HITSTOP_DURATION = 0.04f;
    private static final float CAMERA_SMOOTHING = 9f;
    private static final float CAMERA_LOOK_AHEAD = 20f;

    private static class DamagePopup {
        float x, y, life, maxLife;
        String text;
    }

    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private OrthographicCamera camera;
    private CameraShake cameraShake = new CameraShake();
    private float camFocusX;
    private float camFocusY;
    private float hitstopTimer = 0f;
    private float fadeInAlpha = 1f;
    private final List<DamagePopup> damagePopups = new ArrayList<>();

    private HUD hud;
    private DoorArrow doorArrow;

    private boolean paused = false;

    private boolean omnitrixRechargePending = false;

    private boolean timeoutSoundPlayed = false;
    private final PauseMenu pauseMenu;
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
        this(game, mapPath, null);
    }

    /** Creates a screen entered from a completed campaign stage.
     * @param game shared game resources
     * @param mapPath destination map
     * @param arrival player state carried from the previous stage
     */
    private GameScreen(Main game, String mapPath, SaveManager.Snapshot arrival) {
        this.game = game;
        this.mapPath = mapPath;
        this.arrival = arrival;
        this.pauseMenu = new PauseMenu(game);
        particleManager = new ParticleManager();
    }

    /** Initializes or resets the selected map and gameplay resources. */
    private void startGame() {

        omnitrixRechargePending = false;
        hitstopTimer = 0f;
        fadeInAlpha = 1f;
        damagePopups.clear();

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

        SaveManager.Snapshot saved = arrival != null ? null : game.saves.loadState(mapPath);
        campaignRun = arrival != null ? arrival.campaignRun
            : CampaignProgress.stageIndex(mapPath) == 0 || (saved != null && saved.campaignRun);
        if (saved != null) {
            game.selectedAlienPath = AoLA.game.entities.Concrete.aliens.Alien.restoreSpritePath(saved.alienPath);
        }
        maze = new MazeMap(game.batch, mapPath);
        maze.spawnCoins();
        gameRules = new GameRules();
        if (arrival == null) game.saves.loadKeys(mapPath, gameRules);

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

        camFocusX = player.getCenterX();
        camFocusY = player.getCenterY();
        camera.position.set(
            camFocusX,
            camFocusY,
            0
        );

        hud = new HUD(game.menuFont, player, maze);
        hud.setKeyCount(gameRules.getCollectedKeyCount());
        if (arrival != null) {
            player.setHealth(arrival.health);
            hud.setCoins(arrival.coins);
            hud.getTimer().setElapsedSeconds(arrival.elapsed);
            stageStartCoins = arrival.coins;
            stageStartElapsed = arrival.elapsed;
        } else if (saved != null) {
            stageStartCoins = saved.stageStartCoins;
            stageStartElapsed = saved.stageStartElapsed;
            player.setPosition(new Vector2(saved.x, saved.y));
            player.setHealth(saved.health);
            hud.setCoins(saved.coins);
            hud.getTimer().setElapsedSeconds(saved.elapsed);
            camFocusX = player.getCenterX();
            camFocusY = player.getCenterY();
            camera.position.set(camFocusX, camFocusY, 0);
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
        state.stageStartCoins = stageStartCoins;
        state.stageStartElapsed = stageStartElapsed;
        state.campaignRun = campaignRun;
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

    /** Advances to the next map, or records a complete campaign and shows victory. */
    private void showWin() {
        int totalCoins = hud.getScore();
        float totalElapsed = hud.getTimer().getElapsedSeconds();
        String next = CampaignProgress.nextMap(mapPath);

        if (next != null) {
            SaveManager.Snapshot carry = new SaveManager.Snapshot();
            carry.health = player.getHealth();
            carry.coins = totalCoins;
            carry.elapsed = totalElapsed;
            carry.campaignRun = campaignRun;
            game.setScreen(new GameScreen(game, next, carry));
            game.campaign.complete(mapPath);
            game.saves.clear(mapPath);
        } else {
            // Only a run started on the first stage is a complete campaign result.
            if (campaignRun && CampaignProgress.stageIndex(mapPath) == 2) {
                game.mapLeaderboard.submit(CampaignProgress.LEADERBOARD_ID, totalCoins, totalElapsed);
            }
            game.saves.clear(mapPath);
            game.soundManager.stopGameMusic();
            game.soundManager.playVictorySound();
            game.setScreen(new YouWin(game, totalCoins, mapPath));
        }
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

        if (!paused) {
            fadeInAlpha = Math.max(0f, fadeInAlpha - delta * 3.5f);
            updateDamagePopups(delta);

            if (hitstopTimer > 0f) {
                hitstopTimer = Math.max(0f, hitstopTimer - delta);
                particleManager.update(delta * 0.25f);
            } else {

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

                float prevX = player.getBounds().x;
                float prevY = player.getBounds().y;

                player.update(delta);

                float dx = player.getBounds().x - prevX;
                float dy = player.getBounds().y - prevY;
                boolean actuallyMoved = Math.abs(dx) > 0.001f || Math.abs(dy) > 0.001f;

                if (player.isSprinting() && actuallyMoved) {
                    float footX = player.getBounds().x + player.getBounds().width * 0.5f;
                    float footY = player.getBounds().y + 8f;
                    particleManager.spawnFootstepDust(footX, footY, dx, dy);
                }

                // Transforming sound
                if (!wasActivating && akber.isActivatingOmnitrix()) {
                    game.soundManager.playOmnitrixTransformSound();
                    particleManager.spawnOmnitrixBurst(player.getCenterX(), player.getCenterY());
                    cameraShake.shake(1.8f, 0.14f);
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
        hitstopTimer = 0f;
        fadeInAlpha = 1f;
        damagePopups.clear();
                    timeoutSoundPlayed = false;
                }
            } else {
                player.update(delta);
            }

            particleManager.update(delta);

            boolean wasAttacking = player.isAttacking();
            int[] enemyHpBefore = null;
            if (wasAttacking) {
                enemyHpBefore = new int[enemies.size()];
                for (int i = 0; i < enemies.size(); i++) {
                    enemyHpBefore[i] = enemies.get(i).getHealth();
                }
            }

            if (player.updateCombat(delta, enemies)) {
                hitstopTimer = HITSTOP_DURATION;
                cameraShake.shake(2.4f, 0.12f);
                game.soundManager.playEnemyHitSound();
                for (int i = 0; i < enemies.size(); i++) {
                    Enemy enemy = enemies.get(i);
                    int dmg = enemyHpBefore != null ? enemyHpBefore[i] - enemy.getHealth() : 0;
                    if (dmg > 0) {
                        float hitX = enemy.getPosition().x + enemy.getWidth() / 2f;
                        float hitY = enemy.getPosition().y + enemy.getHeight() / 2f;
                        spawnDamagePopup(hitX, enemy.getPosition().y + enemy.getHeight() + 6f, dmg);
                        particleManager.spawnMeleeHit(
                            hitX,
                            hitY,
                            hitX - player.getCenterX(),
                            hitY - player.getCenterY()
                        );
                    }
                }
            }

// Zərbə təzə başlayıbsa (boşluğa vursa belə) yüngül hava izi və mikro-titrəyiş ver
            if (!wasAttacking && player.isAttacking()) {
                float dirX = player.getCurrentDirection().dx();
                float dirY = player.getCurrentDirection().dy();

                particleManager.spawnSwingArc(player.getCenterX(), player.getCenterY(), dirX, dirY);
                cameraShake.shake(0.6f, 0.05f);
            }
            updateTraps(delta);
            collisionManager.collectKeys(player);
            int collectedCoins =
                collisionManager.collectCoins(player);

            for (int i = 0; i < collectedCoins; i++) {
                hud.addCoin();
                game.soundManager.playCoinSound();
            }
            maze.updateCoinRespawns(delta, player.getBounds());
            collisionManager.collectHealthPotions(player);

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
            }
        }
            else{
                switch(pauseMenu.update(width,height)){
                    case RESUME:
                        paused = false;
                        game.soundManager.resumeGameMusic();
                        break;

                    case LOAD_MAP:
                        saveProgress();
                        game.setScreen(new LevelSelectScreen(game, this));
                        return;

                    case SETTINGS:
                        game.setScreen(new SettingsScreen(game,this));
                        return;

                    case RESTART:
                        game.saves.clear(mapPath);
                        startGame();
                        break;

                    case LEADERBOARD:
                        game.setScreen(new LeaderBoardScreen(game,this,mapPath));
                        return;

                    case EXIT:
                        saveProgress();
                        game.setScreen(new MenuScreen(game));
                        dispose();
                        return;

                    case NONE:
                        break;

                }
            }


        applyPlayfieldViewport(backBufferWidth, backBufferHeight);
        renderWorld(paused ? 0f : delta);
        renderHud(backBufferWidth, backBufferHeight);
        Gdx.gl.glViewport(0, 0, backBufferWidth, backBufferHeight);
        game.batch.setProjectionMatrix(game.camera.combined);
        game.shapeRenderer.setProjectionMatrix(game.camera.combined);

        if (paused) {
            pauseMenu.render(game.batch,game.shapeRenderer,game.menuFont,width,height);
        }

        if (fadeInAlpha > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            game.shapeRenderer.setColor(0f, 0f, 0f, fadeInAlpha);
            game.shapeRenderer.rect(0f, 0f, game.camera.viewportWidth, game.camera.viewportHeight);
            game.shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
    }

    /** Centers the playfield while preserving its aspect ratio.
     * @param width back-buffer width
     * @param height back-buffer height
     */
    static void applyPlayfieldViewport(int width, int height) {
        Gdx.gl.glViewport(0, 0, width, height);
    }

    /** Draws the map, entities and optional fog.
     * @param shakeDelta elapsed time used by camera shake
     */
    private void renderWorld(float shakeDelta) {
        // Fit the camera inside smaller maps.
        float mapWidth = maze.getWidthPixels();
        float mapHeight = maze.getHeightPixels();

        camera.zoom = Math.min(
            1f,
            Math.min(
                mapWidth / camera.viewportWidth,
                mapHeight / camera.viewportHeight
            )
        );

// Follow the player smoothly with slight look-ahead.
        float targetX = player.getCenterX() + player.getCurrentDirection().dx() * CAMERA_LOOK_AHEAD;
        float targetY = player.getCenterY() + player.getCurrentDirection().dy() * CAMERA_LOOK_AHEAD;
        if (shakeDelta > 0f) {
            float lerp = 1f - (float) Math.exp(-CAMERA_SMOOTHING * shakeDelta);
            camFocusX += (targetX - camFocusX) * lerp;
            camFocusY += (targetY - camFocusY) * lerp;
        }
        camera.position.set(
            camFocusX,
            camFocusY,
            0f
        );

// Apply camera shake before limiting the camera position.
        if (shakeDelta > 0f) {
            cameraShake.apply(camera, shakeDelta);
        }

// Calculate half of the visible world area.
        float halfWidth = camera.viewportWidth * camera.zoom / 2f;
        float halfHeight = camera.viewportHeight * camera.zoom / 2f;

// Keep the camera inside the map.
        camera.position.x = Math.max(
            halfWidth,
            Math.min(camera.position.x, mapWidth - halfWidth)
        );

        // Allow some extra space above the map.
        float topPadding = 180f * camera.zoom;

        camera.position.y = Math.max(
            halfHeight,
            Math.min(
                camera.position.y,
                mapHeight - halfHeight + topPadding
            )
        );

        camera.update();

        ScreenUtils.clear(
            0.15f,
            0.15f,
            0.2f,
            1f
        );

        drawSpaceAboveMap();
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
        renderDamagePopups();

        doorArrow.render(
            game.batch,
            player.getCenterX(),
            player.getCenterY()
        );

        game.batch.end();

        renderEnemyHealthBars();

        if (game.isFogEnabled()) {
            FogRenderer.render(game.shapeRenderer, camera,game.camera, player.getCenterX(), player.getCenterY());
        }

    }

    private void spawnDamagePopup(float x, float y, int amount) {
        DamagePopup popup = new DamagePopup();
        popup.x = x;
        popup.y = y;
        popup.maxLife = 0.55f;
        popup.life = popup.maxLife;
        popup.text = "-" + amount;
        damagePopups.add(popup);
    }

    private void updateDamagePopups(float delta) {
        for (int i = damagePopups.size() - 1; i >= 0; i--) {
            DamagePopup popup = damagePopups.get(i);
            popup.life -= delta;
            if (popup.life <= 0f) {
                damagePopups.remove(i);
                continue;
            }
            popup.y += 32f * delta;
        }
    }

    private void renderDamagePopups() {
        if (damagePopups.isEmpty()) {
            return;
        }
        float oldScaleX = game.menuFont.getData().scaleX;
        float oldScaleY = game.menuFont.getData().scaleY;
        game.menuFont.getData().setScale(0.55f);
        for (DamagePopup popup : damagePopups) {
            float alpha = Math.max(0f, popup.life / popup.maxLife);
            game.menuFont.setColor(1f, 0.9f, 0.25f, alpha);
            game.menuFont.draw(game.batch, popup.text, popup.x - 10f, popup.y);
        }
        game.menuFont.setColor(Color.WHITE);
        game.menuFont.getData().setScale(oldScaleX, oldScaleY);
    }

    private void renderEnemyHealthBars() {
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || enemy.getHealth() >= enemy.getMaxHealth()) {
                continue;
            }
            float barWidth = 28f;
            float barHeight = 4f;
            float bx = enemy.getPosition().x + (enemy.getWidth() - barWidth) / 2f;
            float by = enemy.getPosition().y + enemy.getHeight() + 4f;
            float ratio = Math.max(0f, (float) enemy.getHealth() / enemy.getMaxHealth());

            game.shapeRenderer.setColor(0.12f, 0.12f, 0.14f, 0.85f);
            game.shapeRenderer.rect(bx - 1f, by - 1f, barWidth + 2f, barHeight + 2f);
            game.shapeRenderer.setColor(0.92f, 0.22f, 0.22f, 1f);
            game.shapeRenderer.rect(bx, by, barWidth * ratio, barHeight);
        }
        game.shapeRenderer.end();
    }

    /** Extends the station's space tile above the map without changing collision or map data. */
    private void drawSpaceAboveMap() {
        if (!"maps/STATION.properties".equals(mapPath)
            && !"maps/CORRIDORS.properties".equals(mapPath)) return;

        com.badlogic.gdx.maps.tiled.TiledMapTile space = maze.getMap().getTileSets().getTile(16);
        if (space == null) return;

        float tileWidth = maze.getTileWidth();
        float tileHeight = maze.getTileHeight();
        float left = camera.position.x - camera.viewportWidth * camera.zoom / 2f;
        float right = camera.position.x + camera.viewportWidth * camera.zoom / 2f;
        float top = camera.position.y + camera.viewportHeight * camera.zoom / 2f;
        int firstColumn = (int) Math.floor(left / tileWidth);
        int lastColumn = (int) Math.ceil(right / tileWidth);
        int firstRow = maze.getHeightTiles();
        int lastRow = (int) Math.ceil(top / tileHeight);
        if (lastRow <= firstRow) return;

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        for (int row = firstRow; row < lastRow; row++) {
            for (int column = firstColumn; column < lastColumn; column++) {
                game.batch.draw(space.getTextureRegion(), column * tileWidth, row * tileHeight,
                    tileWidth, tileHeight);
            }
        }
        game.batch.end();
    }

    /** Draws the HUD in screen coordinates. */
    private void renderHud(int screenWidth, int screenHeight) {
        // Match the HUD camera to the screen's aspect ratio.
        float hudWidth = VIEW_HEIGHT * (float) screenWidth / screenHeight;
        hudCamera.setToOrtho(false, hudWidth, VIEW_HEIGHT);
        hudCamera.update();
        game.batch.setProjectionMatrix(hudCamera.combined);
        game.batch.begin();
        hud.render(
            game.batch,
            0,
            0,
            hudWidth,
            VIEW_HEIGHT
        );
        game.batch.end();
    }    /** {@inheritDoc} */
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
