package AoLA.game.lwjgl3;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Temporary viewer for the Akber and Mummy walk and attack sprites. */
public class SpritePreview extends ApplicationAdapter {
    private SpriteBatch batch;
    private BitmapFont font;
    private Texture akberWalk;
    private Texture mummyWalk;
    private Texture akberDiagonal;
    private Texture[] akberAttack;
    private Texture[] mummyAttack;
    private int attackIndex;
    private int direction = 1;
    private boolean attack;
    private float time;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        akberWalk = load("animations/akber_walk_v2.png");
        mummyWalk = load("animations/mummy_walk_v2.png");
        akberDiagonal = load("animations/akber_diagonal_walk.png");
        String[] directions = {"down", "left", "right", "up"};
        akberAttack = new Texture[4];
        mummyAttack = new Texture[4];
        for (int i = 0; i < directions.length; i++) {
            akberAttack[i] = load("animations/akber_" + directions[i] + "_attacks.png");
            mummyAttack[i] = load("animations/mummy_" + directions[i] + "_attacks.png");
        }
    }

    private Texture load(String path) {
        Pixmap original = new Pixmap(Gdx.files.internal(path));
        Pixmap pixels = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
        pixels.setBlending(Pixmap.Blending.None);
        pixels.setFilter(Pixmap.Filter.NearestNeighbour);
        pixels.drawPixmap(original, 0, 0, original.getWidth(), original.getHeight(),
            0, 0, pixels.getWidth(), pixels.getHeight());
        Texture texture = new Texture(pixels);
        original.dispose();
        pixels.dispose();
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) direction = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) direction = 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) direction = 2;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) direction = 3;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) direction = 4;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) direction = 5;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) direction = 6;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8)) direction = 7;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            attack = !attack;
            time = 0f;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            attackIndex = (attackIndex + 3) % 4;
            time = 0f;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            attackIndex = (attackIndex + 1) % 4;
            time = 0f;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Gdx.app.exit();
        time += Gdx.graphics.getDeltaTime();
        int frame = (int) (time / (attack ? 0.22f : 0.14f)) % 4;
        Gdx.gl.glClearColor(0.075f, 0.08f, 0.11f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "SPRITE PREVIEW", 28, 440);
        font.draw(batch, "1 Down  2 Left  3 Right  4 Up  5-8 Diagonal", 28, 410);
        font.draw(batch, "Space: Walk / Attack    Q / E: Action    Esc: Exit", 28, 382);
        font.draw(batch, "Mode: " + (attack ? "ATTACK " + (attackIndex + 1) + "  FRAME " + (frame + 1) : "WALK"), 28, 350);
        font.draw(batch, "Akber", 190, 65);
        font.draw(batch, "Mummy", 555, 65);
        drawCharacter(true, frame, 155, 90);
        drawCharacter(false, frame, 520, 90);
        batch.end();
    }

    private void drawCharacter(boolean player, int frame, float x, float y) {
        TextureRegion region;
        float width;
        float height = 220f;
        if (attack) {
            int attackDirection = direction < 4 ? direction : (direction < 6 ? 0 : 3);
            Texture sheet = player ? akberAttack[attackDirection] : mummyAttack[attackDirection];
            int sourceX = Math.round(frame * sheet.getWidth() / 4f);
            int sourceY = Math.round(attackIndex * sheet.getHeight() / 4f);
            int nextX = Math.round((frame + 1) * sheet.getWidth() / 4f);
            int nextY = Math.round((attackIndex + 1) * sheet.getHeight() / 4f);
            region = new TextureRegion(sheet, sourceX, sourceY, nextX - sourceX, nextY - sourceY);
            if (!player && attackDirection == 1) region.flip(true, false);
            width = 220f;
        } else {
            boolean diagonal = direction >= 4;
            Texture sheet = diagonal && player ? akberDiagonal
                : (player ? akberWalk : mummyWalk);
            int walkRow = diagonal ? (player ? direction - 4 : (direction < 6 ? 0 : 3)) : direction;
            if (diagonal && player && walkRow == 3) walkRow = 2;
            int sourceX = Math.round(frame * sheet.getWidth() / 4f);
            int sourceY = Math.round(walkRow * sheet.getHeight() / 4f);
            int nextX = Math.round((frame + 1) * sheet.getWidth() / 4f);
            int nextY = Math.round((walkRow + 1) * sheet.getHeight() / 4f);
            region = new TextureRegion(sheet, sourceX, sourceY, nextX - sourceX, nextY - sourceY);
            if (diagonal && player && direction == 6) region.flip(true, false);
            width = 220f;
        }
        batch.draw(region, x + (220f - width) / 2f, y, width, height);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        akberWalk.dispose();
        mummyWalk.dispose();
        akberDiagonal.dispose();
        for (Texture texture : akberAttack) texture.dispose();
        for (Texture texture : mummyAttack) texture.dispose();
    }

    public static void main(String[] args) {
        com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration config =
            new com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration();
        config.setTitle("AoLA Sprite Preview");
        config.setWindowedMode(820, 480);
        config.disableAudio(true);
        new com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application(new SpritePreview(), config);
    }
}
