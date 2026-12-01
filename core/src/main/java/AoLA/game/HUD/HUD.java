package AoLA.game.HUD;

import AoLA.game.entities.Concrete.Akber10;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.math.Rectangle;
import java.util.HashSet;
import java.util.Set;

public class HUD {
    private static final Color PANEL = new Color(0.055f, 0.07f, 0.11f, 0.95f);
    private static final Color BORDER = new Color(0.28f, 0.35f, 0.48f, 1f);
    private static final Color MUTED = new Color(0.66f, 0.73f, 0.84f, 1f);
    private static final Color ACTIVE = new Color(0.41f, 0.95f, 0.76f, 1f);

    private final Texture pixel;
    private final Player player;
    private final BitmapFont font;
    private final HealthBar healthBar = new HealthBar();
    private final CoinCounter coinCounter;
    private final GameTimer timer;
    private final Rectangle bar = new Rectangle();
    private final Color previousFontColor = new Color();
    private final int totalKeys;
    private TextureRegion keyIcon;
    private int keyCount;

    public HUD(BitmapFont font, Player player, MazeMap maze) {
        this.font = font;
        this.player = player;
        coinCounter = new CoinCounter(font);
        timer = new GameTimer(font);
        Pixmap image = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        image.setColor(Color.WHITE);
        image.fill();
        pixel = new Texture(image);
        image.dispose();

        Set<Integer> ids = new HashSet<>();
        MapLayer keys = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        if (keys != null) {
            for (MapObject object : keys.getObjects()) {
                Integer id = object.getProperties().get("keyId", Integer.class);
                if (id != null && object instanceof TextureMapObject) {
                    ids.add(id);
                    if (keyIcon == null) keyIcon = ((TextureMapObject) object).getTextureRegion();
                }
            }
        }
        totalKeys = ids.size();
    }

    public void update(float delta) {
        healthBar.update(delta);
        timer.update(delta);
    }

    public void render(SpriteBatch batch, float x, float y, float width, float height) {
        float top = y + height - 18f;
        float left = x + 18f;
        float right = x + width - 230f;
        float previousScaleX = font.getData().scaleX;
        float previousScaleY = font.getData().scaleY;
        previousFontColor.set(font.getColor());

        panel(batch, left, top - 104f, 300f, 104f);
        panel(batch, right, top - 92f, 212f, 92f);

        float progress = player instanceof Akber10 ? ((Akber10) player).getFormProgress() : 0f;
        fill(batch, progress > 0f ? ACTIVE : BORDER, left + 12f, top - 84f, 70f, 70f);
        fill(batch, PANEL, left + 14f, top - 82f, 66f, 66f);
        batch.setColor(Color.WHITE);
        batch.draw(player.getHudPortrait(), left + 16f, top - 80f, 62f, 62f);
        if (progress > 0f) {
            fill(batch, ACTIVE, left + 12f, top - 92f, 70f * progress, 4f);
        }

        font.getData().setScale(0.54f);
        font.setColor(MUTED);
        font.draw(batch, "HP  " + Math.round(healthBar.getHealth()) + "%", left + 96f, top - 18f);
        bar.set(left + 96f, top - 52f, 190f, 12f);
        healthBar.render(batch, bar);

        if (keyIcon != null) {
            batch.draw(keyIcon, left + 94f, top - 88f, 26f, 26f);
        }
        font.setColor(keyCount > 0 ? ACTIVE : MUTED);
        font.draw(batch, "Keys " + keyCount + "/" + totalKeys, left + 124f, top - 65f);

        font.setColor(Color.WHITE);
        coinCounter.render(batch, right + 16f, top - 39f, 24f, 24f);
        timer.render(batch, right + 21f, top - 77f, 26f, right + 50f);
        font.getData().setScale(previousScaleX, previousScaleY);
        font.setColor(previousFontColor);
        batch.setColor(Color.WHITE);
    }

    private void panel(SpriteBatch batch, float x, float y, float w, float h) {
        fill(batch, BORDER, x, y, w, h);
        fill(batch, PANEL, x + 2f, y + 2f, w - 4f, h - 4f);
    }

    private void fill(SpriteBatch batch, Color color, float x, float y, float w, float h) {
        batch.setColor(color);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    public void addCoin() { coinCounter.addCoin(); }
    public void setKeyCount(int count) { keyCount = count; }
    public int getScore() { return coinCounter.getScore(); }
    public GameTimer getTimer() { return timer; }
    public HealthBar getHealthBar() { return healthBar; }

    public void dispose() {
        pixel.dispose();
        healthBar.dispose();
        coinCounter.dispose();
        timer.dispose();
    }
}
