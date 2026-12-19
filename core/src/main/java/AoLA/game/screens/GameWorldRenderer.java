package AoLA.game.screens;

import AoLA.game.Main;
import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.graphics.FogRenderer;
import AoLA.game.managers.ParticleManager;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.List;

/** Renders the gameplay world, entities, damage popups, enemy health bars, and fog. */
public class GameWorldRenderer {
    private static final float POPUP_DURATION = 0.55f;
    private static final float FINISHER_POPUP_DURATION = 0.85f;
    private static final float POPUP_RISE_SPEED = 32f;
    private static final float FINISHER_POPUP_RISE_SPEED = 44f;
    private static final float POPUP_FONT_SCALE = 0.55f;
    private static final float FINISHER_POPUP_FONT_SCALE = 0.78f;
    private static final float HEALTH_BAR_WIDTH = 28f;
    private static final float HEALTH_BAR_HEIGHT = 4f;

    private static class DamagePopup {
        float x;
        float y;
        float life;
        float maxLife;
        float riseSpeed;
        boolean finisher;
        String text;
    }

    private final Main game;
    private final List<DamagePopup> damagePopups = new ArrayList<>();

    /** Creates a world renderer using shared game batch, fonts, and shape renderer.
     * @param game shared game resources
     */
    public GameWorldRenderer(Main game) {
        this.game = game;
    }

    /** Adds a floating damage number at the given world position.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param amount damage value to display
     */
    public void spawnDamagePopup(float x, float y, int amount) {
        spawnDamagePopup(x, y, amount, false);
    }

    /** Adds a floating damage number at the given world position.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param amount damage value to display
     * @param finisher true when produced by a 3-hit combo finisher
     */
    public void spawnDamagePopup(float x, float y, int amount, boolean finisher) {
        DamagePopup popup = new DamagePopup();
        popup.x = x;
        popup.y = y;
        popup.maxLife = finisher ? FINISHER_POPUP_DURATION : POPUP_DURATION;
        popup.life = popup.maxLife;
        popup.riseSpeed = finisher ? FINISHER_POPUP_RISE_SPEED : POPUP_RISE_SPEED;
        popup.finisher = finisher;
        popup.text = "-" + amount;
        damagePopups.add(popup);
    }

    /** Advances floating damage popups and removes expired ones.
     * @param delta elapsed time in seconds
     */
    public void updateDamagePopups(float delta) {
        for (int i = damagePopups.size() - 1; i >= 0; i--) {
            DamagePopup popup = damagePopups.get(i);
            popup.life -= delta;
            if (popup.life <= 0f) {
                damagePopups.remove(i);
                continue;
            }
            popup.y += popup.riseSpeed * delta;
        }
    }

    /** Clears all active damage popups. */
    public void clearDamagePopups() {
        damagePopups.clear();
    }

    /** Draws the map, entities, particles, popups, enemy health bars, and optional fog.
     * @param camera active world camera
     * @param mapPath current map path
     * @param maze current map instance
     * @param player active player entity
     * @param enemies active enemy list
     * @param particleManager particle manager
     * @param doorArrow exit indicator arrow
     */
    public void render(
        OrthographicCamera camera,
        String mapPath,
        MazeMap maze,
        Player player,
        List<Enemy> enemies,
        ParticleManager particleManager,
        DoorArrow doorArrow
    ) {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        drawSpaceAboveMap(camera, mapPath, maze);
        maze.render(camera);

        game.batch.setProjectionMatrix(camera.combined);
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

        renderEnemyHealthBars(camera, enemies);

        if (game.isFogEnabled()) {
            FogRenderer.render(game.shapeRenderer, camera, game.camera, player.getCenterX(), player.getCenterY());
        }
    }

    private void renderDamagePopups() {
        if (damagePopups.isEmpty()) {
            return;
        }
        float oldScaleX = game.menuFont.getData().scaleX;
        float oldScaleY = game.menuFont.getData().scaleY;
        for (DamagePopup popup : damagePopups) {
            float alpha = Math.max(0f, popup.life / popup.maxLife);
            game.menuFont.getData().setScale(popup.finisher ? FINISHER_POPUP_FONT_SCALE : POPUP_FONT_SCALE);
            if (popup.finisher) {
                game.menuFont.setColor(1f, 0.58f, 0.12f, alpha);
            } else {
                game.menuFont.setColor(1f, 0.9f, 0.25f, alpha);
            }
            game.menuFont.draw(game.batch, popup.text, popup.x - 10f, popup.y);
        }
        game.menuFont.setColor(Color.WHITE);
        game.menuFont.getData().setScale(oldScaleX, oldScaleY);
    }

    private void renderEnemyHealthBars(OrthographicCamera camera, List<Enemy> enemies) {
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || enemy.getHealth() >= enemy.getMaxHealth()) {
                continue;
            }
            float bx = enemy.getPosition().x + (enemy.getWidth() - HEALTH_BAR_WIDTH) / 2f;
            float by = enemy.getVisualTopY() + 4f;
            float ratio = Math.max(0f, (float) enemy.getHealth() / enemy.getMaxHealth());

            game.shapeRenderer.setColor(0.12f, 0.12f, 0.14f, 0.85f);
            game.shapeRenderer.rect(bx - 1f, by - 1f, HEALTH_BAR_WIDTH + 2f, HEALTH_BAR_HEIGHT + 2f);
            game.shapeRenderer.setColor(0.92f, 0.22f, 0.22f, 1f);
            game.shapeRenderer.rect(bx, by, HEALTH_BAR_WIDTH * ratio, HEALTH_BAR_HEIGHT);
        }
        game.shapeRenderer.end();
    }

    /** Extends the station's space tile above the map without changing collision or map data. */
    private void drawSpaceAboveMap(OrthographicCamera camera, String mapPath, MazeMap maze) {
        if (!"maps/STATION.properties".equals(mapPath)
            && !"maps/CORRIDORS.properties".equals(mapPath)) {
            return;
        }

        TiledMapTile space = maze.getMap().getTileSets().getTile(16);
        if (space == null) {
            return;
        }

        float tileWidth = maze.getTileWidth();
        float tileHeight = maze.getTileHeight();
        float left = camera.position.x - camera.viewportWidth * camera.zoom / 2f;
        float right = camera.position.x + camera.viewportWidth * camera.zoom / 2f;
        float top = camera.position.y + camera.viewportHeight * camera.zoom / 2f;
        int firstColumn = (int) Math.floor(left / tileWidth);
        int lastColumn = (int) Math.ceil(right / tileWidth);
        int firstRow = maze.getHeightTiles();
        int lastRow = (int) Math.ceil(top / tileHeight);
        if (lastRow <= firstRow) {
            return;
        }

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        for (int row = firstRow; row < lastRow; row++) {
            for (int column = firstColumn; column < lastColumn; column++) {
                game.batch.draw(
                    space.getTextureRegion(),
                    column * tileWidth,
                    row * tileHeight,
                    tileWidth,
                    tileHeight
                );
            }
        }
        game.batch.end();
    }

    /** Releases renderer state. */
    public void dispose() {
        damagePopups.clear();
    }
}
