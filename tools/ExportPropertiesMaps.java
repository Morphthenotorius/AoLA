import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.glutils.FileTextureData;
import com.badlogic.gdx.maps.*;
import com.badlogic.gdx.maps.objects.*;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.io.*;
import java.util.*;

/** Authoring-only converter: compact map rows and objects, with one shared PNG atlas catalog. */
public final class ExportPropertiesMaps extends ApplicationAdapter {
    private static boolean failed;
    private final Properties atlases = new Properties();
    private final java.util.Map<String, String> atlasIds = new LinkedHashMap<>();

    /** Exports saved Tiled sources; the game itself never reads these sources. */
    @Override public void create() {
        try {
            FileHandle[] files = Gdx.files.internal("maps").list(".tmx");
            Arrays.sort(files, Comparator.comparing(FileHandle::name));
            for (FileHandle file : files) export(file);
            write(Gdx.files.local("maps/shared/tilesets.properties"), atlases,
                "Shared atlas: PNG path;tile width;tile height;columns;tile count");
        } catch (Throwable error) { failed = true; error.printStackTrace(); }
        finally { Gdx.app.exit(); }
    }

    /** Writes compact properties while preserving the existing map appearance and gameplay. */
    private void export(FileHandle source) throws IOException {
        TiledMap map = new TmxMapLoader().load(source.path());
        Properties data = new Properties();
        try {
            data.setProperty("format.version", "2"); data.setProperty("tilesets", "shared/tilesets.properties");
            Iterator<String> keys = map.getProperties().getKeys();
            while (keys.hasNext()) { String key = keys.next(); data.setProperty("meta." + key, typed(map.getProperties().get(key))); }
            int i = 0;
            for (TiledMapTileSet set : map.getTileSets()) {
                List<TiledMapTile> tiles = new ArrayList<>(); set.forEach(tiles::add);
                tiles.sort(Comparator.comparingInt(TiledMapTile::getId));
                TiledMapTile first = tiles.get(0); TextureRegion r = first.getTextureRegion();
                FileHandle image = ((FileTextureData) r.getTexture().getTextureData()).getFileHandle();
                String imagePath = new java.io.File("maps/shared").toPath().toAbsolutePath().relativize(image.file().toPath().toAbsolutePath().normalize()).toString().replace('\\', '/');
                String atlas = imagePath + ";" + r.getRegionWidth() + ";" + r.getRegionHeight() + ";" + r.getTexture().getWidth()/r.getRegionWidth() + ";" + tiles.size();
                String id = atlasIds.get(atlas);
                if (id == null) { id = "atlas." + atlasIds.size(); atlasIds.put(atlas, id); atlases.setProperty(id, atlas); }
                for (int n = 0; n < tiles.size(); n++) {
                    TiledMapTile tile = tiles.get(n); TextureRegion region = tile.getTextureRegion();
                    if (tile instanceof AnimatedTiledMapTile || tile.getId() != first.getId()+n || tile.getOffsetX()!=0 || tile.getOffsetY()!=0
                        || region.getRegionX() != n % (r.getTexture().getWidth()/r.getRegionWidth()) * r.getRegionWidth()
                        || region.getRegionY() != n / (r.getTexture().getWidth()/r.getRegionWidth()) * r.getRegionHeight())
                        throw new IllegalArgumentException("Atlas needs a regular grid: " + set.getName());
                }
                data.setProperty("tileset." + i++, set.getName() + ";" + first.getId() + ";" + id);
            }
            i = 0;
            for (MapLayer layer : map.getLayers()) {
                String p = "layer." + i++;
                if (layer.getParallaxX()!=1 || layer.getParallaxY()!=1) throw new IllegalArgumentException("Unsupported parallax layer");
                data.setProperty(p, layer.getName() + ";" + (layer instanceof TiledMapTileLayer ? "tiles" : "objects")
                    + ";" + layer.isVisible() + ";" + layer.getOpacity() + ";" + layer.getOffsetX() + ";" + layer.getOffsetY());
                if (layer instanceof TiledMapTileLayer) {
                    TiledMapTileLayer grid = (TiledMapTileLayer) layer;
                    for (int y = 0; y < grid.getHeight(); y++) {
                        StringJoiner row = new StringJoiner(","); String previous = null; int count = 0;
                        for (int x = 0; x <= grid.getWidth(); x++) {
                            String cell = x == grid.getWidth() ? null : cell(grid.getCell(x, y));
                            if (count > 0 && !Objects.equals(previous, cell)) { row.add(previous + (count == 1 ? "" : "*" + count)); count = 0; }
                            previous = cell; count++;
                        }
                        data.setProperty(p + ".row." + y, row.toString());
                    }
                }
                int n = 0; for (MapObject obj : layer.getObjects()) data.setProperty(p + ".object." + n++, object(obj));
            }
            write(Gdx.files.local("maps/" + source.nameWithoutExtension() + ".properties"), data,
                "World origin: bottom-left. Rows: tile[:flip/rotation flags][*repeat count].\n# Object: name;x,y,width,height;tile (0=rectangle);rotation;flips;visible;attributes");
            System.out.println("EXPORTED " + source.nameWithoutExtension() + ".properties (" + data.size() + " entries)");
        } finally { map.dispose(); }
    }

    /** Encodes the tile ID and existing flip/rotation flags. */
    private String cell(TiledMapTileLayer.Cell cell) {
        if (cell == null || cell.getTile() == null) return "0";
        int flags = (cell.getFlipHorizontally()?1:0) | (cell.getFlipVertically()?2:0) | cell.getRotation()<<2;
        return cell.getTile().getId() + (flags == 0 ? "" : ":" + flags);
    }
    /** Stores each gameplay object on one line, keeping its typed custom properties. */
    private String object(MapObject obj) {
        float x, y, w, h, rotation = 0; int id = 0, flags = 0;
        if (obj instanceof TiledMapTileMapObject) {
            TiledMapTileMapObject s = (TiledMapTileMapObject)obj;
            if (s.getOriginX()!=0 || s.getOriginY()!=0) throw new IllegalArgumentException("Unsupported sprite origin");
            x=s.getX(); y=s.getY(); w=s.getTextureRegion().getRegionWidth()*s.getScaleX(); h=s.getTextureRegion().getRegionHeight()*s.getScaleY();
            id=s.getTile().getId(); rotation=s.getRotation(); flags=(s.isFlipHorizontally()?1:0)|(s.isFlipVertically()?2:0);
        } else if (obj instanceof RectangleMapObject) {
            com.badlogic.gdx.math.Rectangle r=((RectangleMapObject)obj).getRectangle(); x=r.x; y=r.y; w=r.width; h=r.height;
        } else throw new IllegalArgumentException("Unsupported gameplay object: " + obj.getClass());
        StringJoiner text = new StringJoiner(";");
        text.add(obj.getName()==null?"~":obj.getName()).add(x+","+y+","+w+","+h).add(""+id).add(""+rotation).add(""+flags).add(""+obj.isVisible());
        TreeSet<String> keys = new TreeSet<>(); obj.getProperties().getKeys().forEachRemaining(keys::add);
        for (String key : keys) text.add(key+"="+typed(obj.getProperties().get(key)));
        return text.toString();
    }
    /** Keeps the Java types required by spawn coordinates, IDs and damage. */
    private String typed(Object value) {
        return (value instanceof Integer?"i:":value instanceof Float?"f:":value instanceof Boolean?"b:":"s:")+value;
    }
    /** Writes deterministic Java properties, with brief format instructions at the top. */
    private void write(FileHandle file, Properties data, String comment) throws IOException {
        file.parent().mkdirs();
        try (Writer writer = file.writer(false, "UTF-8")) {
            writer.write("# " + comment + "\n");
            List<String> keys = new ArrayList<>(data.stringPropertyNames());
            keys.sort(Comparator.comparing(key -> Arrays.stream(key.split("\\."))
                .map(part -> part.matches("[0-9]+") ? String.format("%08d", Integer.parseInt(part)) : part)
                .collect(java.util.stream.Collectors.joining("."))));
            for (String key : keys) {
                if (!key.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Unsupported property name: " + key);
                String value = data.getProperty(key).replace("\\", "\\\\").replace("\r", "\\r").replace("\n", "\\n");
                writer.write(key + "=" + value + "\n");
            }
        }
    }
    /** Starts the converter using an isolated graphics context. */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Export properties maps"); config.setWindowedMode(320,240); config.setInitialVisible(false); config.disableAudio(true);
        new Lwjgl3Application(new ExportPropertiesMaps(), config);
        if (failed) System.exit(1);
    }
}
