package AoLA.game.managers;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Abstract.EnemyFactory;
import AoLA.game.entities.Concrete.Enemies.ArcaneMage;
import AoLA.game.entities.Concrete.Enemies.Ghost;
import AoLA.game.entities.Concrete.Enemies.IronKnight;
import AoLA.game.entities.Concrete.Enemies.Skeleton;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.rules.SaveManager;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Creates enemies from map spawn points or saved enemy snapshots. */
public class EnemySpawner {
    /** Creates a EnemySpawner instance. */
    public EnemySpawner() { }

    private final List<EnemyFactory<? extends Enemy>> enemyFactories = Arrays.asList(
        Skeleton::new,
        IronKnight::new,
        ArcaneMage::new,
        Ghost::new
    );
    private final Random random = new Random();

    /** Spawns random enemies at every tile object on the map's enemy layer.
     * @param maze current map
     * @param player player targeted by spawned enemies
     * @param collisionManager collision handler for enemy movement
     * @return list of newly created enemies
     */
    public List<Enemy> spawnFromMap(MazeMap maze, Player player, CollisionManager collisionManager) {
        List<Enemy> enemies = new ArrayList<>();
        MapLayer enemyLayer = maze.getMap().getLayers().get(MazeMap.ENEMIES_OBJECT_LAYER);
        if (enemyLayer == null) {
            return enemies;
        }

        for (MapObject object : enemyLayer.getObjects()) {
            if (!(object instanceof TiledMapTileMapObject)) {
                continue;
            }

            TiledMapTileMapObject spawnEnemy = (TiledMapTileMapObject) object;
            float x = spawnEnemy.getX();
            float y = spawnEnemy.getY();

            EnemyFactory<? extends Enemy> factory = enemyFactories.get(random.nextInt(enemyFactories.size()));
            enemies.add(factory.create(x, y, x, y, player, collisionManager));
        }
        return enemies;
    }

    /** Recreates enemies from saved snapshot data.
     * @param savedEnemies saved enemy entries
     * @param player player targeted by restored enemies
     * @param collisionManager collision handler for enemy movement
     * @return list of restored enemies
     */
    public List<Enemy> restoreFromSave(
        List<SaveManager.EnemyData> savedEnemies,
        Player player,
        CollisionManager collisionManager
    ) {
        List<Enemy> enemies = new ArrayList<>();
        if (savedEnemies == null) {
            return enemies;
        }

        for (SaveManager.EnemyData data : savedEnemies) {
            EnemyFactory<? extends Enemy> factory;
            switch (data.type) {
                case "Skeleton":
                    factory = Skeleton::new;
                    break;
                case "IronKnight":
                    factory = IronKnight::new;
                    break;
                case "ArcaneMage":
                    factory = ArcaneMage::new;
                    break;
                case "Ghost":
                    factory = Ghost::new;
                    break;
                default:
                    continue;
            }
            Enemy enemy = factory.create(data.x, data.y, data.x, data.y, player, collisionManager);
            enemy.setHealth(data.health);
            enemies.add(enemy);
        }
        return enemies;
    }
}
