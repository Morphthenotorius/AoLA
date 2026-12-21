package AoLA.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.*;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import java.io.Reader;
import java.util.Properties;

/** Loads compact properties maps. Atlas definitions are shared; TMX is never read. */
public final class PropertiesMapLoader {
    /** Creates a PropertiesMapLoader instance. */
    public PropertiesMapLoader() { }

    /** Loads graphics, walls and gameplay objects, with textures owned by the returned map.
     * @param path internal or absolute properties file path
     * @return playable map; malformed files throw a descriptive exception
     */
    public TiledMap load(String path) {
        FileHandle file = new java.io.File(path).isAbsolute() ? Gdx.files.absolute(path) : Gdx.files.internal(path);
        TiledMap map = new TiledMap();
        Array<Texture> textures = new Array<>();
        map.setOwnedResources(textures);
        try {
            Properties data = read(file);
            if (!"2".equals(data.getProperty("format.version"))) throw new IllegalArgumentException("Unsupported map version");
            metadata(data, "meta.", map.getProperties());
            FileHandle catalog = file.parent().child(data.getProperty("tilesets"));
            Properties atlases = read(catalog);
            for (int i = 0; data.containsKey("tileset." + i); i++) {
                String[] set = data.getProperty("tileset." + i).split(";");
                String[] atlas = atlases.getProperty(set[2]).split(";");
                Texture texture = new Texture(catalog.parent().child(atlas[0]));
                textures.add(texture);
                int first = Integer.parseInt(set[1]), w = Integer.parseInt(atlas[1]), h = Integer.parseInt(atlas[2]);
                int columns = Integer.parseInt(atlas[3]), count = Integer.parseInt(atlas[4]);
                TiledMapTileSet tiles = new TiledMapTileSet(); tiles.setName(set[0]);
                tiles.getProperties().put("firstgid", first);
                for (int n = 0; n < count; n++) {
                    StaticTiledMapTile tile = new StaticTiledMapTile(new TextureRegion(texture, n % columns * w, n / columns * h, w, h));
                    tile.setId(first + n); tiles.putTile(first + n, tile);
                }
                map.getTileSets().addTileSet(tiles);
            }
            int width = map.getProperties().get("width", Integer.class), height = map.getProperties().get("height", Integer.class);
            int tw = map.getProperties().get("tilewidth", Integer.class), th = map.getProperties().get("tileheight", Integer.class);
            for (int i = 0; data.containsKey("layer." + i); i++) {
                String p = "layer." + i, spec[] = data.getProperty(p).split(";");
                MapLayer layer = "tiles".equals(spec[1]) ? new TiledMapTileLayer(width, height, tw, th) : new MapLayer();
                layer.setName(spec[0]); layer.setVisible(Boolean.parseBoolean(spec[2]));
                layer.setOpacity(Float.parseFloat(spec[3])); layer.setOffsetX(Float.parseFloat(spec[4])); layer.setOffsetY(Float.parseFloat(spec[5]));
                if (layer instanceof TiledMapTileLayer) {
                    for (int y = 0; y < height; y++) row((TiledMapTileLayer) layer, y, data.getProperty(p + ".row." + y), map);
                }
                for (int n = 0; data.containsKey(p + ".object." + n); n++) layer.getObjects().add(object(data.getProperty(p + ".object." + n), map));
                map.getLayers().add(layer);
            }
            return map;
        } catch (Exception error) {
            map.dispose();
            throw new GdxRuntimeException("Cannot load " + path + ": " + error.getMessage(), error);
        }
    }

    /** Expands readable runs such as 0*12; optional :flags preserve tile flips and rotations. */
    private void row(TiledMapTileLayer layer, int y, String text, TiledMap map) {
        int x = 0;
        for (String run : text.split(",")) {
            String[] repeat = run.split("\\*"), cell = repeat[0].split(":");
            int id = Integer.parseInt(cell[0]), flags = cell.length == 1 ? 0 : Integer.parseInt(cell[1]);
            int count = repeat.length == 1 ? 1 : Integer.parseInt(repeat[1]);
            if (count <= 0 || x + count > layer.getWidth()) throw new IllegalArgumentException("Invalid row " + y);
            TiledMapTile tile = id == 0 ? null : map.getTileSets().getTile(id);
            if (id != 0 && tile == null) throw new IllegalArgumentException("Unknown tile " + id);
            for (int n = 0; n < count; n++, x++) if (tile != null) {
                layer.setCell(x, y, new TiledMapTileLayer.Cell().setTile(tile)
                    .setFlipHorizontally((flags & 1) != 0).setFlipVertically((flags & 2) != 0).setRotation(flags >> 2));
            }
        }
        if (x != layer.getWidth()) throw new IllegalArgumentException("Incomplete row " + y);
    }

    /** Reads name;bounds;tile;rotation;flips;visibility;typed gameplay attributes. */
    private MapObject object(String text, TiledMap map) {
        String[] fields = text.split(";", -1), bounds = fields[1].split(",");
        float x = Float.parseFloat(bounds[0]), y = Float.parseFloat(bounds[1]);
        float w = Float.parseFloat(bounds[2]), h = Float.parseFloat(bounds[3]);
        int id = Integer.parseInt(fields[2]), flags = Integer.parseInt(fields[4]);
        MapObject object;
        if (id == 0) object = new RectangleMapObject(x, y, w, h);
        else {
            TiledMapTile tile = map.getTileSets().getTile(id);
            if (tile == null) throw new IllegalArgumentException("Unknown object tile " + id);
            TiledMapTileMapObject sprite = new TiledMapTileMapObject(tile, (flags & 1) != 0, (flags & 2) != 0);
            sprite.setX(x); sprite.setY(y); sprite.setRotation(Float.parseFloat(fields[3]));
            sprite.setScaleX(w / tile.getTextureRegion().getRegionWidth()); sprite.setScaleY(h / tile.getTextureRegion().getRegionHeight());
            object = sprite;
        }
        object.setName("~".equals(fields[0]) ? null : fields[0]); object.setVisible(Boolean.parseBoolean(fields[5]));
        for (int i = 6; i < fields.length; i++) {
            int separator = fields[i].indexOf('=');
            object.getProperties().put(fields[i].substring(0, separator), value(fields[i].substring(separator + 1)));
        }
        return object;
    }

    /** Reads UTF-8 Java properties and closes its stream. */
    private Properties read(FileHandle file) throws java.io.IOException {
        Properties data = new Properties();
        try (Reader reader = file.reader("UTF-8")) { data.load(reader); }
        return data;
    }
    /** Copies typed map settings such as dimensions and randomCoinCount. */
    private void metadata(Properties data, String prefix, MapProperties target) {
        for (String key : data.stringPropertyNames()) if (key.startsWith(prefix)) target.put(key.substring(prefix.length()), value(data.getProperty(key)));
    }
    /** Parses the integer, float, boolean or string tags used by gameplay attributes. */
    private Object value(String text) {
        String value = text.substring(2);
        switch (text.charAt(0)) {
            case 'i': return Integer.valueOf(value);
            case 'f': return Float.valueOf(value);
            case 'b': return Boolean.valueOf(value);
            default: return value;
        }
    }
}
