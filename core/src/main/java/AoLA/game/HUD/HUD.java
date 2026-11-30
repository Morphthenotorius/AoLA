package AoLA.game.HUD;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/** Draws and updates the gameplay heads-up display. */
public class HUD {
    private final HealthBar healthBar;
    private final KeyIndicator keyIndicator;
    private final BitmapFont font;
    private final GlyphLayout glyph = new GlyphLayout();
    private final CoinCounter coinCounter;
    private final GameTimer timer;
    private final Rectangle bar = new Rectangle();
    /**
     * Creates the HUD components using the shared font.
     * @param font shared font used to draw text
     */
    public HUD(BitmapFont font) {
        this.font = font;
        healthBar = new HealthBar();
        keyIndicator = new KeyIndicator();
        coinCounter = new CoinCounter(font);
        timer = new GameTimer(font);
    }
    /**
     * Updates health animation and the gameplay timer.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {
        healthBar.update(delta);
        timer.update(delta);
    }
    /**
     * Draws the health, keys, coins, and timer.
     * @param batch sprite batch used for drawing
     * @param x horizontal position
     * @param y vertical position
     * @param width available width
     * @param height available height
     */
    public void render(SpriteBatch batch, float x, float y, float width, float height) {
        float s = KeyIndicator.SCALE;
        float fx = 20;
        float fy = height - 20 - KeyIndicator.FRAME_H * s;
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float health = healthBar.getHealth();
        keyIndicator.getBarRect(fx, fy, health, bar);
        healthBar.render(batch, bar);
        keyIndicator.render(batch, fx, fy, health);
        String text = Math.round(health) + "%";
        font.getData().setScale(
            oldScaleX * 1.0f,
            oldScaleY * 1.0f
        );
        glyph.setText(font, text);
        font.setColor(Color.WHITE);
        font.draw(batch, text,
            bar.x + (bar.width - glyph.width) / 2f,
            bar.y + (bar.height + glyph.height) / 2f);
        font.getData().setScale(oldScaleX, oldScaleY);
        float coinWidth = 32;
        float coinHeight = 32;
        font.getData().setScale(0.85f);
        glyph.setText(font, "00:00");
        float timeTextW = glyph.width;
        font.getData().setScale(oldScaleX, oldScaleY);
        float coinX = width - 20f - (coinWidth + 10f + timeTextW);
        float coinY = fy + (KeyIndicator.FRAME_H * s - coinHeight) / 2f;
        coinCounter.render(batch, coinX, coinY, coinWidth, coinHeight);
        float timerIconH = 40f;
        float timerIconW = timerIconH * GameTimer.iconAspect();
        float timerX = coinX + (coinWidth - timerIconW) / 2f;
        float timerY = coinY - 10f - timerIconH;
        timer.render(batch, timerX, timerY, timerIconH, coinX + coinWidth + 10f);
        font.getData().setScale(oldScaleX, oldScaleY);
    }
    /**
     * Increments the coin count.
     */
    public void addCoin() { coinCounter.addCoin(); }
    /**
     * Updates the displayed key count.
     * @param count number of collected keys
     */
    public void setKeyCount(int count) { keyIndicator.setKeyCount(count); }
    /**
     * Returns the current coin score.
     * @return current coin score
     */
    public int getScore() { return coinCounter.getScore(); }
    /**
     * Returns the gameplay timer.
     * @return gameplay timer
     */
    public GameTimer getTimer() { return timer; }
    /**
     * Returns the health bar.
     * @return health bar
     */
    public HealthBar getHealthBar() { return healthBar; }
    /**
     * Returns the key indicator.
     * @return key indicator
     */
    public KeyIndicator getKeyIndicator() { return keyIndicator; }
    /**
     * Disposes the HUD textures.
     */
    public void dispose() {
        keyIndicator.dispose();
        healthBar.dispose();
        coinCounter.dispose();
        timer.dispose();
    }
}
