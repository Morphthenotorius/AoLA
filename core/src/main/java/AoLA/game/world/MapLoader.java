package AoLA.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.utils.GdxRuntimeException;

import java.io.IOException;
import java.io.Reader;
import java.util.Properties;
import java.util.Map;

/** Selects the loader for layered or coordinate-based map files. */
public final class MapLoader {
    /** Creates a MapLoader instance. */
    public MapLoader() { }


    /** Loads a version 2 layered map or an unversioned coordinate map.
     * The returned map owns its resources and must be disposed by the caller.
     * @param path internal asset path or absolute file path
     * @return the loaded tiled map
     * @throws GdxRuntimeException if reading fails or the version is unsupported
     * @throws IllegalArgumentException if a coordinate map is invalid
     */
    public TiledMap load(String path) {
        FileHandle file = new java.io.File(path).isAbsolute()
            ? Gdx.files.absolute(path)
            : Gdx.files.internal(path);

        Properties data = new Properties();

        try (Reader reader = file.reader("UTF-8")) {
            data.load(reader);
        } catch (IOException exception) {
            throw new GdxRuntimeException(
                "Cannot read map: " + path,
                exception
            );
        }

        String version = data.getProperty("format.version");

        if ("2".equals(version)) {
            return new PropertiesMapLoader().load(path);
        }

        if (version != null) {
            throw new GdxRuntimeException(
                "Unsupported map version: " + version
            );
        }

        Map<String, Integer> cells =
            new CoordinateMapParser().parse(
                file.readString("UTF-8")
            );

        return new CoordinateMapBuilder().build(cells);
    }
}
