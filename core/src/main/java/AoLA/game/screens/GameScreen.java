package AoLA.game.screens;

import AoLA.game.HUD.HUD;
import AoLA.game.Main;
import AoLA.game.Utilities.CameraShake;
import AoLA.game.entities.Abstract.EnemyFactory;
import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Enemies.Mummy;
import AoLA.game.entities.Concrete.Enemies.Skeleton;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.rules.GameRules;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import AoLA.game.managers.CollisionManager;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {
    private static final float VIEWPORT_WIDTH = 1280f;
    private static final float VIEWPORT_HEIGHT = 720f;
    private static final float PLAYER_HALF_SIZE = 32f;

    private final Main game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final MazeMap maze;
    private final GameRules gameRules;
    private final CollisionManager collisionManager;
    private final CameraShake cameraShake = new CameraShake();

    private List<Enemy> enemies;
    private Player player;
    private HUD hud;
    private DoorArrow doorArrow;
    private Texture pauseUiTexture;
    private TextureRegion pausePanel;
    private boolean paused=false;
    private final MenuButton resumeButton= new MenuButton("Resume", new Color(0.16f,0.48f,0.24f,1f));
    private final MenuButton restartButton= new MenuButton("Restart", new Color(0.62f,0.20f,0.17f,1f));
    private final MenuButton leaderboardButton=new MenuButton("LeaderBoard",new Color(0.15f,0.30f,0.60f,1));
    private final MenuButton exitButton=new MenuButton("Exit to Menu",new Color(0.30f,0.30f,0.34f,1f));
    private final MenuButton[] pauseButtons={
        resumeButton, restartButton, leaderboardButton, exitButton
    };
    public GameScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera);
        this.maze = new MazeMap(game.batch);
        this.gameRules = new GameRules();
        this.collisionManager = new CollisionManager(maze, gameRules);

        MenuButton.applySkin(pauseButtons, game.buttonNormal, game.buttonHover);
        pauseUiTexture = new Texture(Gdx.files.internal("FreeHorrorUi.png"));
        pauseUiTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pausePanel = new TextureRegion(pauseUiTexture, 128, 132, 64, 72);

        startNewGame();
    }
    private void startNewGame(){
        disposeEntities();
        doorArrow = new DoorArrow();
        doorArrow.setTarget(500, 350);   // TEST: müvəqqəti qapı mövqeyi
        Vector2 spawn = maze.getPlayerSpawn();
        player = new Player(spawn.x, spawn.y, collisionManager);
        camera.position.set(spawn.x, spawn.y, 0);
        hud=new HUD(game.menuFont);
        paused=false;

        enemies = new ArrayList<>();
        EnemyFactory<Skeleton> skeletonFactory = Skeleton::new;
        EnemyFactory<Mummy> mummyFactory = Mummy :: new;
        enemies.add(skeletonFactory.create(player.getPosition().x + 60, player.getPosition().y ,-55,200,player, collisionManager));
        enemies.add(mummyFactory.create(200,200,400,210,player, collisionManager));
        player.setTargets(enemies);
    }
    @Override
    public void show() {
    }


    @Override
    public void render(float delta) {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }

        float pauseTop = 0f;
        if (!paused) {
            if (updateWorld(delta)) {
                return;
            }
        } else {
            pauseTop = MenuButton.layoutColumn(pauseButtons, width, height);
            if (handlePauseClicks()) {
                return;
            }
        }

        renderWorld();
        renderHud(width, height);

        if (paused) {
            drawPauseMenu(width, height, pauseTop);
        }
    }


    private boolean updateWorld(float delta) {
        player.update(delta);
        for (Enemy enemy : enemies) {
            enemy.update(delta);
        }

        if (!player.isAlive()) {
            int score = hud.getScore();
            game.submitScore(score);
            game.setScreen(new GameOverScreen(game, score));
            dispose();
            return true;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
            int score = hud.getScore();
            game.submitScore(score);
            game.setScreen(new YouWin(game, score));
            dispose();
            return true;
        }

        hud.update(delta);
        doorArrow.update(delta);
        hud.getHealthBar().setHealth(player.getHealth());

        camera.position.set(
            player.getPosition().x + PLAYER_HALF_SIZE,
            player.getPosition().y + PLAYER_HALF_SIZE,
            0f
        );
        cameraShake.update(camera, delta);
        camera.update();

        return false;
    }


    private void renderWorld() {
        viewport.apply();
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        maze.render(camera);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        maze.renderObjects(game.batch);
        player.render(game.batch);
        for (Enemy enemy : enemies) {
            enemy.render(game.batch);
        }
        doorArrow.render(game.batch, player.getPosition(), PLAYER_HALF_SIZE);
        game.batch.end();
    }


    private void renderHud(int width, int height) {
        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();
        hud.render(game.batch, 0, 0, width, height);
        game.batch.end();
    }


    private boolean handlePauseClicks() {
        if (resumeButton.isClicked()) {
            paused = false;
        } else if (restartButton.isClicked()) {
            startNewGame();
        } else if (leaderboardButton.isClicked()) {
            game.setScreen(new LeaderBoardScreen(game, this));
            return true;
        } else if (exitButton.isClicked()) {
            game.setScreen(new MenuScreen(game));
            dispose();
            return true;
        }
        return false;
    }
    private void drawPauseMenu(int width, int height, float top) {
        float scale = MenuButton.scaleFor(width, height);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0f, 0f, 0f, 0.7f);
        game.shapeRenderer.rect(0f, 0f, width, height);
        game.shapeRenderer.end();
        float panelWidth = Math.min(380f, width * 0.85f);
        float panelHeight = Math.min(430f, height * 0.85f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        game.batch.begin();
        game.batch.draw(pausePanel, panelX, panelY, panelWidth, panelHeight);
        game.batch.end();
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (MenuButton button : pauseButtons) {
            button.drawShape(game.shapeRenderer);
        }
        game.shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        game.batch.begin();
        MenuButton.drawCentered(game.batch, game.menuFont, "PAUSED", 2f * scale, width / 2f, top + 60f * scale);
        for (MenuButton button : pauseButtons) {
            button.drawText(game.batch, game.menuFont, scale);
        }
        game.batch.end();
    }
    private void disposeEntities(){
        if(player != null) player.dispose();
        if(hud != null) hud.dispose();
        if(doorArrow != null) doorArrow.dispose();
        if(enemies != null){
            for(Enemy enemy : enemies){
                enemy.dispose();
            }
            enemies.clear();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        game.resizeCamera(width, height);
    }

    @Override
    public void pause() {
    }
    @Override
    public void resume() {
    }
    @Override
    public void hide() {
    }
    @Override
    public void dispose() {
        disposeEntities();
        pauseUiTexture.dispose();
        maze.dispose();
    }
}
