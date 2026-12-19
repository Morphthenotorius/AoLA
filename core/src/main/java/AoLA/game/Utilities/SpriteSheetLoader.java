package AoLA.game.Utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/** Loads sprite sheets and frame sequences into LibGDX animations. */
public final class SpriteSheetLoader {
    private static final int PIXEL_SHEET_SIZE = 256;
    private static final int SHEET_ROWS = 4;
    private static final int SHEET_COLS = 4;
    private static final int FRAME_SIZE = 64;
    private static final float DEFAULT_SHEET_FRAME_DURATION = 0.14f;

    private SpriteSheetLoader() {
    }

    /** Loads numbered frames from a folder using a file prefix.
     * @param folderPath folder containing numbered PNG frames
     * @param prefix filename prefix before the frame index
     * @param frameCount number of frames to load
     * @param frameDuration seconds per frame
     * @param loadedTextures list tracking textures for later disposal
     * @return looping animation built from the loaded frames
     */
    public static Animation<TextureRegion> loadDirectionalAnimation(
        String folderPath,
        String prefix,
        int frameCount,
        float frameDuration,
        Array<Texture> loadedTextures
    ) {
        Array<TextureRegion> frames = new Array<>();

        for (int i = 0; i < frameCount; i++) {
            Texture texture = new Texture(folderPath + "/" + prefix + "_" + i + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            loadedTextures.add(texture);
            frames.add(new TextureRegion(texture));
        }

        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
    }

    /** Loads and scales a sprite sheet to the standard pixel-art sheet size.
     * @param path internal asset path
     * @param loadedTextures list tracking textures for later disposal
     * @return nearest-filtered sheet texture
     */
    public static Texture loadPixelSheet(String path, Array<Texture> loadedTextures) {
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap pixels = new Pixmap(PIXEL_SHEET_SIZE, PIXEL_SHEET_SIZE, Pixmap.Format.RGBA8888);
        pixels.setBlending(Pixmap.Blending.None);
        pixels.setFilter(Pixmap.Filter.NearestNeighbour);
        pixels.drawPixmap(
            source,
            0,
            0,
            source.getWidth(),
            source.getHeight(),
            0,
            0,
            PIXEL_SHEET_SIZE,
            PIXEL_SHEET_SIZE
        );

        Texture texture = new Texture(pixels);
        source.dispose();
        pixels.dispose();

        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        loadedTextures.add(texture);
        return texture;
    }

    /** Splits a 4x4 sprite sheet into directional row animations.
     * @param sheet source sprite sheet texture
     * @param flip whether to mirror frames horizontally
     * @return array of four row animations
     */
    @SuppressWarnings("unchecked")
    public static Animation<TextureRegion>[] createSheetAnimations(Texture sheet, boolean flip) {
        Animation<TextureRegion>[] animations = (Animation<TextureRegion>[]) new Animation<?>[SHEET_ROWS];

        for (int row = 0; row < SHEET_ROWS; row++) {
            Array<TextureRegion> frames = new Array<>();
            for (int col = 0; col < SHEET_COLS; col++) {
                TextureRegion frame = new TextureRegion(
                    sheet,
                    col * FRAME_SIZE,
                    row * FRAME_SIZE,
                    FRAME_SIZE,
                    FRAME_SIZE
                );
                if (flip) {
                    frame.flip(true, false);
                }
                frames.add(frame);
            }
            animations[row] = new Animation<>(DEFAULT_SHEET_FRAME_DURATION, frames, Animation.PlayMode.LOOP);
        }

        return animations;
    }

    /** Loads numbered frames whose filename prefix matches the folder name.
     * @param folderPath folder containing numbered PNG frames
     * @param frameCount number of frames to load
     * @param frameDuration seconds per frame
     * @param loadedTextures list tracking textures for later disposal
     * @return looping animation built from the loaded frames
     */
    public static Animation<TextureRegion> loadAnimation(
        String folderPath,
        int frameCount,
        float frameDuration,
        Array<Texture> loadedTextures
    ) {
        String cleanPath = folderPath.endsWith("/")
            ? folderPath.substring(0, folderPath.length() - 1)
            : folderPath;
        String prefix = cleanPath.substring(cleanPath.lastIndexOf('/') + 1).replace('.', '_');
        return loadDirectionalAnimation(cleanPath, prefix, frameCount, frameDuration, loadedTextures);
    }
}
