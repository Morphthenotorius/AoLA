package AoLA.game.world;

import AoLA.game.Trap;
import AoLA.game.entities.Concrete.HealthPotion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.IdentityMap;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Loads a properties maze and provides world, object and collision helpers.
 */
public class MazeMap implements Disposable {
    /** Map path. */
    public static final String MAP_PATH = "maps/STATION.properties";
    /** Walls layer. */
    public static final String WALLS_LAYER = "Walls";
    /** Doors tile layer. */
    public static final String DOORS_TILE_LAYER = "Doors";
    /** Keys object layer. */
    public static final String KEYS_OBJECT_LAYER = "triggersObjects";
    /** Doors object layer. */
    public static final String DOORS_OBJECT_LAYER = "doorsObjects";
    /** Player spawn name. */
    public static final String PLAYER_SPAWN_NAME = "PlayerSpawn";
    /** Enemies object layer. */
    public static final String ENEMIES_OBJECT_LAYER = "enemiesObjects";
    /** Map object layer containing collectible pickups. */
    public static final String PICKUPS_OBJECT_LAYER = "pickupsObjects";

    private final TiledMap map;
    private final TiledMapTileLayer wallsLayer;
    private final OrthogonalTiledMapRenderer renderer;

    private final int widthTiles;
    private final int heightTiles;
    private final int tileWidth;
    private final int tileHeight;
    private final int randomCoinCount;
    private final boolean[][] walls;
    private final Array<Trap> traps = new Array<>();
    private final Array<HealthPotion> healthPotions = new Array<>();
    private static final float COIN_RESPAWN_SECONDS = 12f;
    private final Array<TiledMapTileMapObject> randomCoins = new Array<>();
    private float coinRespawnTime;
    private Texture coinTexture;
    private final IdentityMap<Rectangle, DoorOpening> openingDoors = new IdentityMap<>();
    private Texture trapTexture;
    private TextureRegion[][] trapFrames;

    /** Creates a maze map instance.
     * @param batch sprite batch used for drawing
     */
    public MazeMap(Batch batch) {
        this(batch, MAP_PATH);
    }
    /** Creates a maze map instance.
     * @param batch sprite batch used for drawing
     * @param path asset path
     */
    public MazeMap(Batch batch, String path) {
        map = new MapLoader().load(path);
        int defaultCoinCount = "maps/STATION.properties".equals(path) ? 12 : 0;
        randomCoinCount = map.getProperties().get("randomCoinCount", defaultCoinCount, Integer.class);
        if (!(map.getLayers().get(WALLS_LAYER) instanceof TiledMapTileLayer)) {
            map.dispose();
            throw new GdxRuntimeException("Missing tile layer '" + WALLS_LAYER + "' in " + MAP_PATH);
        }
        wallsLayer = (TiledMapTileLayer) map.getLayers().get(WALLS_LAYER);
        widthTiles = wallsLayer.getWidth();
        heightTiles = wallsLayer.getHeight();
        tileWidth = (int) wallsLayer.getTileWidth();
        tileHeight = (int) wallsLayer.getTileHeight();
        walls = new boolean[widthTiles][heightTiles];
        buildWallGrid();
        renderer = new OrthogonalTiledMapRenderer(map, 1f, batch);
        loadTraps();
        loadHealthPotions();
    }

    /** Spawn coins.
     */
    public void spawnCoins() {
        spawnCoins(null);
    }

    /** Update coin respawns.
     * @param delta elapsed time in seconds
     * @param playerBounds player collision bounds
     */
    public void updateCoinRespawns(float delta, Rectangle playerBounds) {
        boolean needsRefill = false;
        for (TiledMapTileMapObject coin : randomCoins) {
            if (!coin.isVisible()) {
                needsRefill = true;
                break;
            }
        }
        if (!needsRefill && randomCoins.size >= randomCoinCount) {
            coinRespawnTime = 0f;
            return;
        }
        coinRespawnTime += delta;
        if (coinRespawnTime < COIN_RESPAWN_SECONDS) {
            return;
        }
        coinRespawnTime = 0f;
        MapLayer triggers = map.getLayers().get(KEYS_OBJECT_LAYER);
        for (int i = randomCoins.size - 1; i >= 0; i--) {
            TiledMapTileMapObject coin = randomCoins.get(i);
            if (!coin.isVisible()) {
                triggers.getObjects().remove(coin);
                randomCoins.removeIndex(i);
            }
        }
        spawnCoins(playerBounds);
    }

    private void spawnCoins(Rectangle playerBounds) {
        int count = randomCoinCount - randomCoins.size;
        if (count <= 0) {
            return;
        }
        MapLayer triggers = map.getLayers().get(KEYS_OBJECT_LAYER);
        if (triggers == null || !(map.getLayers().get("ground") instanceof TiledMapTileLayer)) {
            return;
        }

        TiledMapTileLayer ground = (TiledMapTileLayer) map.getLayers().get("ground");
        TiledMapTileLayer decor = (TiledMapTileLayer) map.getLayers().get("Decor");
        Array<Rectangle> reserved = new Array<>();
        if (playerBounds != null) {
            reserved.add(playerBounds);
        }
        for (MapLayer layer : map.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    reserved.add(((RectangleMapObject) object).getRectangle());
                } else if (object instanceof TextureMapObject) {
                    TextureMapObject sprite = (TextureMapObject) object;
                    TextureRegion region = sprite.getTextureRegion();
                    reserved.add(new Rectangle(sprite.getX(), sprite.getY(),
                        region.getRegionWidth() * sprite.getScaleX(),
                        region.getRegionHeight() * sprite.getScaleY()));
                }
            }
        }

        Vector2 spawn = getPlayerSpawn();
        float size = Math.min(tileWidth, tileHeight) * 0.75f;
        Array<Vector2> candidates = new Array<>();
        Rectangle cell = new Rectangle(0, 0, tileWidth, tileHeight);
        for (int row = 0; row < ground.getHeight(); row++) {
            for (int col = 0; col < ground.getWidth(); col++) {
                if (ground.getCell(col, row) == null || isWallTile(col, row)
                    || (decor != null && decor.getCell(col, row) != null)) {
                    continue;
                }
                cell.setPosition(tileToWorldX(col), tileToWorldY(row));
                if (spawn.dst2(cell.x + tileWidth / 2f, cell.y + tileHeight / 2f)
                    >= 4f * tileWidth * tileWidth && !overlapsAny(cell, reserved)) {
                    candidates.add(new Vector2(cell.x + (tileWidth - size) / 2f,
                        cell.y + (tileHeight - size) / 2f));
                }
            }
        }
        if (candidates.isEmpty()) {
            return;
        }

        candidates.shuffle();
        if (coinTexture == null) {
            coinTexture = new Texture(Gdx.files.internal("coin.png"));
        }
        StaticTiledMapTile coinTile = new StaticTiledMapTile(new TextureRegion(coinTexture));
        for (int i = 0; i < Math.min(count, candidates.size); i++) {
            Vector2 position = candidates.get(i);
            TiledMapTileMapObject coin = new TiledMapTileMapObject(coinTile, false, false);
            coin.setX(position.x);
            coin.setY(position.y);
            coin.setScaleX(size / coinTexture.getWidth());
            coin.setScaleY(size / coinTexture.getHeight());
            triggers.getObjects().add(coin);
            randomCoins.add(coin);
        }
    }

    private boolean overlapsAny(Rectangle cell, Array<Rectangle> reserved) {
        for (Rectangle bounds : reserved) {
            if (cell.overlaps(bounds)) {
                return true;
            }
        }
        return false;
    }
    private void loadTraps() {
        MapLayer layer = map.getLayers().get("trapsObjects");

        if (layer == null) {
            return;
        }

        trapTexture = new Texture(
            Gdx.files.internal(map.getProperties().get("trapTexture",
                "maps/space/station-traps-modular.png", String.class))
        );

        trapFrames = TextureRegion.split(trapTexture, 32, 32);

        for (RectangleMapObject object : layer.getObjects().getByType(RectangleMapObject.class)) {
            Rectangle bounds = object.getRectangle();
            int damage = object.getProperties().get("damage", 1, Integer.class);
            traps.add(new Trap(bounds.x, bounds.y, bounds.width, bounds.height, damage, 1.5f, 1f));
        }
    }

    private void loadHealthPotions(){
        MapLayer layer = map.getLayers().get(PICKUPS_OBJECT_LAYER);
        if(layer == null){
            return;
        }

        for(MapObject object : layer.getObjects()){
            if(!(object instanceof TiledMapTileMapObject)){
                continue;
            }
            String type =  object.getProperties().get("type", String.class);
            if("HealthPotion".equals(type)){
                healthPotions.add(new HealthPotion((TiledMapTileMapObject) object,HealthPotion.DEFAULT_HEALTH_AMOUNT));
            }
        }
    }

    /** Returns the health potions loaded from the map.
     * @return loaded potion collection
     */
    public Array<HealthPotion> getHealthPotions() {
        return healthPotions;
    }

    /** Returns traps.
     * @return traps
     */
    public Array<Trap> getTraps() {
        return traps;
    }

    /** Render traps.
     * @param batch sprite batch used for drawing
     */
    public void renderTraps(Batch batch) {
        for (Trap trap : traps) {
            Rectangle bounds = trap.getBounds();

            boolean vertical = bounds.height > bounds.width;
            float size = tileWidth;

            float length = vertical ? bounds.height : bounds.width;
            int count = Math.max(1, Math.round(length / size));

            int state = trap.isOpen() ? 1 : 0;

            for (int i = 0; i < count; i++) {
                int part;

                if (count == 1) {
                    part = 3;
                } else if (i == 0) {
                    part = 0;
                } else if (i == count - 1) {
                    part = 2;
                } else {
                    part = 1;
                }

                TextureRegion frame = trapFrames[state][part];

                float x = bounds.x;
                float y = bounds.y;

                if (vertical) {
                    y += i * size;
                } else {
                    x += i * size;
                }

                batch.draw(
                    frame,
                    x, y,
                    size / 2f, size / 2f,
                    size, size,
                    1f, 1f,
                    vertical ? 90f : 0f
                );
            }
        }
    }

    /** Returns the centre of the exit rectangle.
     * @return exit position
     */
    public Vector2 getExitPosition() {
        MapLayer exitLayer = map.getLayers().get(KEYS_OBJECT_LAYER);
        if (exitLayer == null) {
            throw new GdxRuntimeException("Missing layer '" + KEYS_OBJECT_LAYER + "' in " + MAP_PATH);
        }
        MapObject exitObject = exitLayer.getObjects().get("Exit");
        if (exitObject == null || !(exitObject instanceof RectangleMapObject)) {
            throw new GdxRuntimeException("Missing rectangle object 'Exit' in " + KEYS_OBJECT_LAYER);
        }
        Rectangle exitBounds = ((RectangleMapObject) exitObject).getRectangle();
        return new Vector2(
            exitBounds.x + exitBounds.width / 2f,
            exitBounds.y + exitBounds.height / 2f
        );
    }
    /** Returns the player spawn position, or a default tile position when the marker is missing.
     * @return player spawn
     */
    public Vector2 getPlayerSpawn() {
        for (MapLayer layer : map.getLayers()) {
            MapObject obj = layer.getObjects().get(PLAYER_SPAWN_NAME);
            if (obj != null) {
                Float x = obj.getProperties().get("x", Float.class);
                Float y = obj.getProperties().get("y", Float.class);
                if (x != null && y != null) {
                    return new Vector2(x, y);
                }
            }
        }
        return new Vector2(tileWidth, tileHeight);
    }
    private void buildWallGrid() {
        for (int x = 0; x < widthTiles; x++) {
            for (int y = 0; y < heightTiles; y++) {
                TiledMapTileLayer.Cell cell = wallsLayer.getCell(x, y);
                walls[x][y] = cell != null
                    && cell.getTile() != null
                    && cell.getTile().getId() != 0;
            }
        }
    }
    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
        if (trapTexture != null) {
            trapTexture.dispose();
        }
        if (coinTexture != null) {
            coinTexture.dispose();
        }
    }
    /** Checks whether the tile at the specified grid coordinates is solid.
     * @param col tile column
     * @param row tile row
     * @return true if the tile is solid or outside the map
     */
    public boolean isWallTile(int col, int row) {
        if (col < 0 || row < 0 || col >= widthTiles || row >= heightTiles) return true; // out of bounds blocks
        return walls[col][row];
    }
    /** Checks whether a world position lies in a wall tile.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @return true if the world position is blocked
     */
    public boolean isWall(float x, float y) {
        return isWallTile(worldToCol(x), worldToRow(y));
    }
    /** Converts a world x-coordinate to a tile column.
     * @param x world x-coordinate
     * @return tile column
     */
    public int worldToCol(float x) { return (int) Math.floor(x / tileWidth); }
    /** Converts a world y-coordinate to a tile row.
     * @param y world y-coordinate
     * @return tile row
     */
    public int worldToRow(float y) { return (int) Math.floor(y / tileHeight); }
    /** Tile to world x.
     * @param col tile column
     * @return world x-coordinate in pixels
     */
    public float tileToWorldX(int col) { return col * tileWidth; }
    /** Tile to world y.
     * @param row tile row
     * @return world y-coordinate in pixels
     */
    public float tileToWorldY(int row) { return row * tileHeight; }
    /** Returns map.
     * @return map
     */
    public TiledMap getMap() { return map; }
    /** Returns renderer.
     * @return renderer
     */
    public OrthogonalTiledMapRenderer getRenderer() { return renderer; }
    /** Returns width tiles.
     * @return width tiles
     */
    public int getWidthTiles() { return widthTiles; }
    /** Returns height tiles.
     * @return height tiles
     */
    public int getHeightTiles() { return heightTiles; }
    /** Returns tile width.
     * @return tile width
     */
    public int getTileWidth() { return tileWidth; }
    /** Returns tile height.
     * @return tile height
     */
    public int getTileHeight() { return tileHeight; }
    /** Returns width pixels.
     * @return width pixels
     */
    public int getWidthPixels() { return widthTiles * tileWidth; }
    /** Returns height pixels.
     * @return height pixels
     */
    public int getHeightPixels() { return heightTiles * tileHeight; }
    /** Render.
     * @param camera camera used for rendering
     */
    public void render(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }
    /** Render objects.
     * @param batch sprite batch used for drawing
     */
    public void renderObjects(Batch batch) {
        for (MapLayer layer : map.getLayers()) {
            if (!layer.isVisible() || ENEMIES_OBJECT_LAYER.equals(layer.getName())) {
                continue;
            }
            for (MapObject object : layer.getObjects()) {
                if (!object.isVisible() || PLAYER_SPAWN_NAME.equals(object.getName()) || !(object instanceof TiledMapTileMapObject)) {
                    continue;
                }
                TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;
                TextureRegion region = tileObject.getTextureRegion();
                batch.draw(region, tileObject.getX(), tileObject.getY(), tileObject.getOriginX(), tileObject.getOriginY(), region.getRegionWidth(), region.getRegionHeight(), tileObject.getScaleX(), tileObject.getScaleY(), tileObject.getRotation());
            }
        }
    }
    /** Checks whether door opening.
     * @param bounds world-space bounds
     * @return true while the specified door is opening
     */
    public boolean isDoorOpening(Rectangle bounds) {
        return openingDoors.containsKey(bounds);
    }

    /** Start door opening.
     * @param bounds world-space bounds
     */
    public void startDoorOpening(Rectangle bounds) {
        if (openingDoors.containsKey(bounds)) {
            return;
        }
        TiledMapTileLayer doors = (TiledMapTileLayer) map.getLayers().get(DOORS_TILE_LAYER);
        if (doors == null) {
            return;
        }

        DoorOpening opening = new DoorOpening(bounds);
        int lastColumn = worldToCol(bounds.x + bounds.width - 1f);
        int lastRow = worldToRow(bounds.y + bounds.height - 1f);
        for (int column = worldToCol(bounds.x); column <= lastColumn; column++) {
            for (int row = worldToRow(bounds.y); row <= lastRow; row++) {
                TiledMapTileLayer.Cell cell = doors.getCell(column, row);
                if (cell != null && cell.getTile() != null) {
                    opening.addTile(cell, tileToWorldX(column), tileToWorldY(row));
                }
            }
        }
        if (opening.hasTiles()) {
            openingDoors.put(bounds, opening);
            openDoor(bounds);
        }
    }

    /** Update door animation.
     * @param delta elapsed time in seconds
     */
    public void updateDoorAnimation(float delta) {
        IdentityMap.Entries<Rectangle, DoorOpening> entries = openingDoors.entries();
        while (entries.hasNext()) {
            if (entries.next().value.finished(delta)) {
                entries.remove();
            }
        }
    }

    /** Render door animation.
     * @param batch sprite batch used for drawing
     */
    public void renderDoorAnimation(Batch batch) {
        for (DoorOpening opening : openingDoors.values()) {
            opening.render(batch);
        }
    }

    /** Open door.
     * @param doorBounds world-space door bounds
     */
    public void openDoor(Rectangle doorBounds) {
        TiledMapTileLayer doorsLayer = (TiledMapTileLayer) map.getLayers().get(DOORS_TILE_LAYER);
        if (doorsLayer == null) {
            return;
        }
        int firstColumn = worldToCol(doorBounds.x);
        int lastColumn = worldToCol(doorBounds.x + doorBounds.width - 1f);
        int firstRow = worldToRow(doorBounds.y);
        int lastRow = worldToRow(doorBounds.y + doorBounds.height - 1f);
        for (int column = firstColumn; column <= lastColumn; column++) {
            for (int row = firstRow; row <= lastRow; row++) {
                doorsLayer.setCell(column, row, null);
            }
        }
    }
}
