package AoLA.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

import java.util.Map;

/** Builds a playable tiled map from coordinate-based cell types. */
public final class CoordinateMapBuilder {
    /** Creates a CoordinateMapBuilder instance. */
    public CoordinateMapBuilder() { }


    private static final int TILE_SIZE = 32;

    /** Validates cells and constructs a map with textures, layers, and gameplay objects.
     * The returned map owns its textures and must be disposed by the caller.
     * @param cells coordinate-keyed map cell types
     * @return a playable tiled map
     * @throws IllegalArgumentException if the map layout is invalid
     */
    public TiledMap build(Map<String, Integer> cells) {
        new CoordinateMapValidator().validate(cells);

        int maxX = 0;
        int maxY = 0;

        for (String position : cells.keySet()) {
            String[] coordinates = position.split(",");

            maxX = Math.max(
                maxX,
                Integer.parseInt(coordinates[0])
            );

            maxY = Math.max(
                maxY,
                Integer.parseInt(coordinates[1])
            );
        }

        int width = Math.addExact(maxX, 1);
        int height = Math.addExact(maxY, 1);

        TiledMap map = new TiledMap();
        Array<Texture> textures = new Array<>();
        map.setOwnedResources(textures);

        try {
            Texture texture = new Texture(
                Gdx.files.internal(
                    "maps/space/orbital-station.png"
                )
            );

            textures.add(texture);

            TiledMapTile floor = new StaticTiledMapTile(
                new TextureRegion(texture, 0, 0, 32, 32)
            );

            TiledMapTile wall = new StaticTiledMapTile(
                new TextureRegion(texture, 0, 32, 32, 32)
            );

            floor.setId(1);
            wall.setId(2);

            TiledMapTileSet tileset = new TiledMapTileSet();
            tileset.setName("Coordinate Map Tiles");
            tileset.putTile(1, floor);
            tileset.putTile(2, wall);

            map.getTileSets().addTileSet(tileset);

            map.getProperties().put("width", width);
            map.getProperties().put("height", height);
            map.getProperties().put("tilewidth", TILE_SIZE);
            map.getProperties().put("tileheight", TILE_SIZE);

            TiledMapTileLayer ground =
                new TiledMapTileLayer(
                    width, height, TILE_SIZE, TILE_SIZE
                );

            TiledMapTileLayer walls =
                new TiledMapTileLayer(
                    width, height, TILE_SIZE, TILE_SIZE
                );

            ground.setName("ground");
            walls.setName("Walls");

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    ground.setCell(
                        x,
                        y,
                        new TiledMapTileLayer.Cell()
                            .setTile(floor)
                    );

                    int type = cells.getOrDefault(
                        x + "," + y,
                        0
                    );

                    if (type == 1) {
                        walls.setCell(
                            x,
                            y,
                            new TiledMapTileLayer.Cell()
                                .setTile(wall)
                        );
                    }
                }
            }

            map.getLayers().add(ground);
            map.getLayers().add(walls);

            addGameplayObjects(map, cells);
            addKeyAndExitDoors(map, cells, textures, width, height);

            return map;

        } catch (RuntimeException exception) {
            map.dispose();
            throw exception;
        }
    }
    private void addGameplayObjects(
        TiledMap map,
        Map<String, Integer> cells
    ) {
        MapLayer spawns = new MapLayer();
        spawns.setName("spawnsObjects");

        MapLayer triggers = new MapLayer();
        triggers.setName("triggersObjects");

        MapLayer traps = new MapLayer();
        traps.setName("trapsObjects");

        MapLayer enemies = new MapLayer();
        enemies.setName("enemiesObjects");

        MapLayer doors = new MapLayer();
        doors.setName("doorsObjects");

        for (Map.Entry<String, Integer> cell : cells.entrySet()) {
            String[] coordinates = cell.getKey().split(",");

            float x = Integer.parseInt(coordinates[0]) * TILE_SIZE;
            float y = Integer.parseInt(coordinates[1]) * TILE_SIZE;

            int type = cell.getValue();

            if (type == 2) {
                spawns.getObjects().add(
                    rectangle("PlayerSpawn", x, y)
                );

            } else if (type == 3) {
                triggers.getObjects().add(
                    rectangle("Exit", x, y)
                );

            } else if (type == 4) {
                RectangleMapObject trap = rectangle("Trap", x, y);

                trap.getProperties().put("damage", 10);
                traps.getObjects().add(trap);

            } else if (type == 5) {
                TiledMapTileMapObject enemy =
                    new TiledMapTileMapObject(
                        map.getTileSets().getTile(1),
                        false,
                        false
                    );

                enemy.setName("EnemySpawn");
                enemy.setX(x);
                enemy.setY(y);
                enemy.setVisible(false);

                enemies.getObjects().add(enemy);
            }
        }

        map.getLayers().add(spawns);
        map.getLayers().add(triggers);
        map.getLayers().add(traps);
        map.getLayers().add(enemies);
        map.getLayers().add(doors);

        int width = map.getProperties().get("width", Integer.class);
        int height = map.getProperties().get("height", Integer.class);

        TiledMapTileLayer doorTiles = new TiledMapTileLayer(
            width, height, TILE_SIZE, TILE_SIZE
        );

        doorTiles.setName("Doors");
        map.getLayers().add(doorTiles);
    }

    private RectangleMapObject rectangle(
        String name,
        float x,
        float y
    ) {
        RectangleMapObject object =
            new RectangleMapObject(x, y, TILE_SIZE, TILE_SIZE);

        object.setName(name);

        object.getProperties().put("x", x);
        object.getProperties().put("y", y);
        object.getProperties().put("width", (float) TILE_SIZE);
        object.getProperties().put("height", (float) TILE_SIZE);

        return object;
    }
    private void addKeyAndExitDoors(
        TiledMap map,
        Map<String, Integer> cells,
        Array<Texture> textures,
        int width,
        int height
    ) {
        String position =
            new CoordinateKeyPlacement().findPosition(
                cells, width, height
            );

        String[] coordinates = position.split(",");

        float keyX =
            Integer.parseInt(coordinates[0]) * TILE_SIZE;

        float keyY =
            Integer.parseInt(coordinates[1]) * TILE_SIZE;

        Texture keyTexture = new Texture(
            Gdx.files.internal(
                "maps/space/station-reactor-key.png"
            )
        );

        textures.add(keyTexture);

        TiledMapTile keyTile = new StaticTiledMapTile(
            new TextureRegion(keyTexture)
        );

        keyTile.setId(3);

        Texture stationTexture = map.getTileSets()
            .getTile(1)
            .getTextureRegion()
            .getTexture();

        TiledMapTile doorTile = new StaticTiledMapTile(
            new TextureRegion(
                stationTexture, 64, 64, 32, 32
            )
        );

        doorTile.setId(4);

        TiledMapTileSet tileset =
            map.getTileSets().getTileSet(0);

        tileset.putTile(3, keyTile);
        tileset.putTile(4, doorTile);

        TiledMapTileMapObject key =
            new TiledMapTileMapObject(
                keyTile, false, false
            );

        key.setName("MapKey");
        key.setX(keyX);
        key.setY(keyY);
        key.getProperties().put("keyId", 1);
        key.getProperties().put("type", "Key");

        map.getLayers()
            .get("triggersObjects")
            .getObjects()
            .add(key);

        MapLayer doors =
            map.getLayers().get("doorsObjects");

        TiledMapTileLayer doorTiles =
            (TiledMapTileLayer) map.getLayers().get("Doors");

        for (Map.Entry<String, Integer> cell : cells.entrySet()) {
            if (cell.getValue() != 3) {
                continue;
            }

            String[] exitCoordinates = cell.getKey().split(",");

            int column = Integer.parseInt(exitCoordinates[0]);
            int row = Integer.parseInt(exitCoordinates[1]);

            RectangleMapObject door = rectangle(
                "ExitDoor",
                column * TILE_SIZE,
                row * TILE_SIZE
            );

            door.getProperties().put("keyId", 1);
            doors.getObjects().add(door);

            doorTiles.setCell(
                column,
                row,
                new TiledMapTileLayer.Cell().setTile(doorTile)
            );
        }
    }
}
