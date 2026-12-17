import AoLA.game.Main;
import AoLA.game.world.*;
import AoLA.game.screens.*;
import AoLA.game.rules.GameRules;
import AoLA.game.managers.CollisionManager;
import AoLA.game.entities.Abstract.Living;
import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.*;
import com.badlogic.gdx.maps.objects.*;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.*;

/** Desktop integration checks for format conversion, rendering and actual game screens.
 * Uses temporary preferences so verification never changes the player's saves.
 */
public final class VerifyPropertiesMaps extends ApplicationAdapter {
    private static Throwable failure;
    private Main game;
    private GameScreen screen;
    private int index, frames;
    private FileHandle[] files;

    /** A movable collision body used to check keys and gates without keyboard timing. */
    private static final class Body extends Living {
        Body() { super(new Vector2(), 100, 100, 65, 65); }
        @Override public void update(float delta) { }
    }
    /** Fails the verification with an actionable message. */
    private static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }

    /** Verifies round-trip fidelity before opening real gameplay screens. */
    @Override public void create() {
        try {
            files = Gdx.files.internal("maps").list(".properties");
            require(files.length == 3, "Expected all three converted maps");
            for (FileHandle file : files) compare(file);
            gates();
            invalidFile();
            game = new Main(); game.create();
            LevelSelectScreen selector = new LevelSelectScreen(game, game.getScreen());
            java.lang.reflect.Field maps = LevelSelectScreen.class.getDeclaredField("maps"); maps.setAccessible(true);
            require(((FileHandle[]) maps.get(selector)).length == 3, "Map selector does not list all properties maps");
            selector.dispose();
            open();
        } catch (Throwable error) { fail(error); }
    }

    /** Compares gameplay attributes, tile transforms, objects and appearance with the source. */
    private void compare(FileHandle file) {
        TiledMap before = new TmxMapLoader().load(file.sibling(file.nameWithoutExtension() + ".tmx").path());
        TiledMap after = new PropertiesMapLoader().load(file.path());
        try {
            require(props(before.getProperties()).equals(props(after.getProperties())), file + " map metadata");
            require(before.getLayers().getCount() == after.getLayers().getCount(), file + " layers");
            for (int i = 0; i < before.getLayers().getCount(); i++) {
                MapLayer a = before.getLayers().get(i), b = after.getLayers().get(i);
                require(a.getName().equals(b.getName()) && a.isVisible() == b.isVisible(), file + " layer order/visibility");
                require(a.getOpacity() == b.getOpacity() && a.getOffsetX() == b.getOffsetX() && a.getOffsetY() == b.getOffsetY(), file + " layer geometry");
                if (a instanceof TiledMapTileLayer) {
                    TiledMapTileLayer aa = (TiledMapTileLayer) a, bb = (TiledMapTileLayer) b;
                    for (int x = 0; x < aa.getWidth(); x++) for (int y = 0; y < aa.getHeight(); y++)
                        require(cell(aa.getCell(x,y)).equals(cell(bb.getCell(x,y))), file + " cell " + x + "," + y);
                }
                require(a.getObjects().getCount() == b.getObjects().getCount(), file + " object count");
                for (int j = 0; j < a.getObjects().getCount(); j++) {
                    MapObject aa = a.getObjects().get(j), bb = b.getObjects().get(j);
                    require(object(aa).equals(object(bb)), file + " object " + aa.getName());
                }
            }
            for (TiledMapTileSet set : before.getTileSets()) {
                TiledMapTileSet copy = after.getTileSets().getTileSet(set.getName());
                require(copy != null && set.getProperties().get("firstgid", Integer.class).equals(copy.getProperties().get("firstgid", Integer.class)), file + " atlas IDs");
            }
            require(Arrays.equals(pixels(before), pixels(after)), file + " rendered pixels differ");
            System.out.println("PASS exact layers, cells, transforms, gameplay attributes, objects and rendered pixels: " + file);
        } finally { before.dispose(); after.dispose(); }
    }

    /** Draws a full map to the real desktop framebuffer for pixel comparison. */
    private byte[] pixels(TiledMap map) {
        int w = map.getProperties().get("width", Integer.class) * map.getProperties().get("tilewidth", Integer.class);
        int h = map.getProperties().get("height", Integer.class) * map.getProperties().get("tileheight", Integer.class);
        OrthographicCamera camera = new OrthographicCamera(w, h);
        camera.position.set(w/2f, h/2f, 0); camera.update();
        OrthogonalTiledMapRenderer renderer = new OrthogonalTiledMapRenderer(map);
        try {
            ScreenUtils.clear(0,0,0,1); renderer.setView(camera); renderer.render();
            Batch batch = renderer.getBatch(); batch.begin();
            for (MapLayer layer : map.getLayers()) if (layer.isVisible()) for (MapObject obj : layer.getObjects()) {
                if (!(obj instanceof TextureMapObject) || !obj.isVisible()) continue;
                TextureMapObject sprite = (TextureMapObject) obj;
                TextureRegion r = sprite.getTextureRegion();
                batch.draw(r, sprite.getX(), sprite.getY(), sprite.getOriginX(), sprite.getOriginY(), r.getRegionWidth(), r.getRegionHeight(), sprite.getScaleX(), sprite.getScaleY(), sprite.getRotation());
            }
            batch.end();
            return ScreenUtils.getFrameBufferPixels(0,0,Gdx.graphics.getBackBufferWidth(),Gdx.graphics.getBackBufferHeight(),true);
        } finally { renderer.dispose(); }
    }

    /** Checks actual collision, independent key collection and door animation state. */
    private void gates() {
        SpriteBatch batch = new SpriteBatch(); MazeMap maze = new MazeMap(batch, "maps/station-corridors.properties");
        try {
            require(maze.getTraps().size == 4, "Four traps must survive conversion");
            GameRules rules = new GameRules(); CollisionManager collisions = new CollisionManager(maze, rules, () -> { });
            Body body = new Body(); body.setPosition(maze.getPlayerSpawn());
            collisions.collectKeys(body); require(rules.getCollectedKeyCount() == 0, "Spawn collected keys");
            require(collisions.move(body,4,0), "Spawn is blocked");
            for (int id = 1; id <= 3; id++) {
                Rectangle gate = ((RectangleMapObject) maze.getMap().getLayers().get("doorsObjects").getObjects().get("RoomDoor" + id)).getRectangle();
                boolean vertical = gate.height > gate.width;
                Vector2 start = vertical ? new Vector2(gate.x-57.5f,gate.y+gate.height/2-11.375f) : new Vector2(gate.x+gate.width/2-32.5f,gate.y-31.375f);
                body.setPosition(start);
                require(!collisions.move(body, vertical ? 12 : 0, vertical ? 0 : 14), "Locked gate crossed: " + id);
                TextureMapObject key = (TextureMapObject) maze.getMap().getLayers().get("triggersObjects").getObjects().get("RoomKey" + id);
                body.setPosition(new Vector2(key.getX()-16.5f,key.getY()+4.625f)); collisions.collectKeys(body);
                require(rules.getCollectedKeyCount() == id && rules.isDoorUnlocked(id) && !key.isVisible(), "Key pickup " + id);
                require(maze.isDoorOpening(gate), "Door animation " + id);
                maze.updateDoorAnimation(.31f); body.setPosition(start);
                require(collisions.move(body, vertical ? 12 : 0, vertical ? 0 : 14), "Open gate blocked: " + id);
            }
            maze.spawnCoins();
            System.out.println("PASS spawn movement, zero initial keys, 3 matching keys/locked gates/opening animations and 4 traps");
        } finally { maze.dispose(); batch.dispose(); }
    }

    /** Ensures malformed files fail clearly instead of producing a partially loaded map. */
    private void invalidFile() {
        FileHandle file = Gdx.files.absolute(System.getProperty("java.io.tmpdir") + "/aola-invalid-map.properties");
        file.writeString("format.version=99\n", false, "UTF-8");
        try {
            new PropertiesMapLoader().load(file.path());
            throw new AssertionError("Malformed map accepted");
        } catch (com.badlogic.gdx.utils.GdxRuntimeException expected) {
            require(expected.getMessage().contains("Unsupported"), "Unclear invalid map error");
        } finally { file.delete(); }
    }

    /** Opens each converted map through the game's normal screen initialization. */
    private void open() {
        Screen old = game.getScreen(); screen = new GameScreen(game, files[index].path()); game.setScreen(screen);
        if (old != null) old.dispose(); frames = 0;
    }
    /** Exercises movement updates, enemy AI, HUD, drawing and window resize for each map. */
    @Override public void render() {
        if (failure != null || game == null) return;
        try {
            game.render();
            require(game.getScreen() == screen, "Unexpected screen during gameplay: " + files[index]);
            frames++;
            if (frames == 15) { game.resize(800,600); screen.resize(800,600); }
            if (frames == 30) { game.resize(960,640); screen.resize(960,640); }
            if (frames >= 60) {
                if (files[index].name().equals("station-corridors.properties")) {
                    Pixmap pixmap = ScreenUtils.getFrameBufferPixmap(0,0,Gdx.graphics.getBackBufferWidth(),Gdx.graphics.getBackBufferHeight());
                    try { PixmapIO.writePNG(Gdx.files.absolute(System.getProperty("java.io.tmpdir") + "/aola-properties-gameplay.png"),pixmap); }
                    finally { pixmap.dispose(); }
                }
                System.out.println("PASS 60 real gameplay frames + resize: " + files[index]);
                if (++index == files.length) { System.out.println("ALL PROPERTIES MAP CHECKS PASSED"); Gdx.app.exit(); }
                else open();
            }
        } catch (Throwable error) { fail(error); }
    }
    /** Reports failure and stops desktop execution. */
    private void fail(Throwable error) { failure = error; error.printStackTrace(); Gdx.app.exit(); }
    /** Produces a stable typed metadata comparison. */
    private String props(MapProperties properties) {
        TreeMap<String,String> result = new TreeMap<>();
        properties.getKeys().forEachRemaining(k -> { Object v = properties.get(k); result.put(k,v.getClass().getName()+":"+v); });
        return result.toString();
    }
    /** Describes a cell including flipped and rotated variants. */
    private String cell(TiledMapTileLayer.Cell c) {
        return c == null ? "0" : c.getTile().getId()+":"+c.getFlipHorizontally()+":"+c.getFlipVertically()+":"+c.getRotation();
    }
    /** Describes gameplay objects and their exact placement. */
    private String object(MapObject obj) {
        String result = obj.getClass().getName()+":"+obj.getName()+":"+obj.isVisible()+":"+props(obj.getProperties());
        if (obj instanceof RectangleMapObject) result += ((RectangleMapObject)obj).getRectangle();
        if (obj instanceof TextureMapObject) {
            TextureMapObject s = (TextureMapObject)obj;
            result += ":"+s.getX()+":"+s.getY()+":"+s.getScaleX()+":"+s.getScaleY()+":"+s.getRotation()+":"+s.getTextureRegion().getU()+":"+s.getTextureRegion().getV()+":"+s.getTextureRegion().getU2()+":"+s.getTextureRegion().getV2();
        }
        return result;
    }
    /** Releases the last game screen and shared resources. */
    @Override public void dispose() { if (game != null) { if(game.getScreen()!=null)game.getScreen().dispose(); game.dispose(); } }
    /** Runs checks in an actual OpenGL window, isolated from normal save files. */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Properties map gameplay verification"); config.setWindowedMode(960,640); config.disableAudio(true);
        config.setPreferencesConfig(System.getProperty("java.io.tmpdir") + "/aola-properties-check-" + System.nanoTime(), Files.FileType.Absolute);
        new Lwjgl3Application(new VerifyPropertiesMaps(),config);
        if (failure != null) System.exit(1);
    }
}
