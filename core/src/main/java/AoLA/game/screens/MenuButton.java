package AoLA.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
/** Lays out and draws an interactive menu button. */
public class MenuButton {
    private static final Color TEXT_COLOR = new Color(0.94f, 0.96f, 1f, 1f);
    private String text;
    private final Color color;
    private final Rectangle bounds = new Rectangle();
    private NinePatch normalPatch;
    private NinePatch hoverPatch;
    /**
     * Creates a button with a label and fallback color.
     * @param text button label or text to draw
     * @param color fallback or text color
     */
    public MenuButton(String text, Color color) {
        this.text = text;
        this.color = color;
    }
    /**
     * Changes the button label.
     * @param text button label or text to draw
     */
    public void setText(String text) {
        this.text = text;
    }
    /**
     * Sets the normal and hovered button textures.
     * @param normal normal skin
     * @param hover hovered skin
     */
    public void setSkin(NinePatch normal, NinePatch hover) {
        this.normalPatch = normal;
        this.hoverPatch = hover;
    }
    /**
     * Applies a shared skin to each button.
     * @param buttons buttons to arrange or style
     * @param normal normal skin
     * @param hover hovered skin
     */
    public static void applySkin(MenuButton[] buttons, NinePatch normal, NinePatch hover) {
        for (MenuButton button : buttons) {
            button.setSkin(normal, hover);
        }
    }
    /**
     * Sets the button bounds around the specified center.
     * @param centerX horizontal center
     * @param centerY vertical center
     * @param width button width
     * @param height button height
     */
    public void setBounds(float centerX, float centerY, float width, float height) {
        bounds.set(centerX - width / 2f, centerY - height / 2f, width, height);
    }
    /**
     * Checks whether the pointer is over the button.
     * @return whether the pointer is inside the button
     */
    public boolean isHovered() {
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        return bounds.contains(mouseX, mouseY);
    }
    /**
     * Checks for a click inside the button.
     * @return whether the button was clicked this frame
     */
    public boolean isClicked() {
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            return false;
        }
        return isHovered();
    }
    /**
     * Draws the fallback shape when no skin is set.
     * @param shapeRenderer renderer for the fallback shape
     */
    public void drawShape(ShapeRenderer shapeRenderer) {
        if (normalPatch != null) {
            return;
        }
        shapeRenderer.setColor(color);
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height);
    }
    /**
     * Draws the button skin and centered text.
     * @param batch batch used for drawing
     * @param font font used for text
     * @param scale text scale
     */
    public void drawText(SpriteBatch batch, BitmapFont font, float scale) {
        if (normalPatch != null) {
            NinePatch patch = isHovered() ? hoverPatch : normalPatch;
            patch.draw(batch, bounds.x, bounds.y, bounds.width, bounds.height);
        }
        font.getData().setScale(scale * 0.5f);
        font.setColor(TEXT_COLOR);
        GlyphLayout layout = new GlyphLayout(font, text);
        if (layout.width > bounds.width * 0.84f && layout.width > 0f) {
            font.getData().setScale(scale * 0.5f * bounds.width * 0.84f / layout.width);
            layout.setText(font, text);
        }
        font.draw(
            batch,
            text,
            bounds.x + (bounds.width - layout.width) / 2f,
            bounds.y + (bounds.height + layout.height) / 2f
        );
    }
    /**
     * Calculates a UI scale for the screen size.
     * @param screenWidth screen width in pixels
     * @param screenHeight screen height in pixels
     * @return scale factor
     */
    public static float scaleFor(float screenWidth, float screenHeight) {
        return Math.max(
            0.45f,
            Math.min(1f, Math.min(screenWidth / 900f, screenHeight / 600f))
        );
    }
    /**
     * Arranges buttons in a centered vertical column.
     * @param buttons buttons to arrange or style
     * @param screenWidth screen width in pixels
     * @param screenHeight screen height in pixels
     * @return top edge of the button column
     */
    public static float layoutColumn(
        MenuButton[] buttons,
        float screenWidth,
        float screenHeight
    ) {
        float scale = scaleFor(screenWidth, screenHeight);
        float buttonWidth = Math.min(220f, screenWidth * 0.75f);
        float buttonHeight = Math.min(55f, screenHeight * 0.14f);
        float gap = 15f * scale;
        float totalHeight =
            buttons.length * buttonHeight + (buttons.length - 1) * gap;
        float top = screenHeight / 2f + totalHeight / 2f - 20f * scale;
        for (int i = 0; i < buttons.length; i++) {
            float centerY = top - buttonHeight / 2f - i * (buttonHeight + gap);
            buttons[i].setBounds(screenWidth / 2f, centerY, buttonWidth, buttonHeight
            );
        }
        return top;
    }
    /**
     * Positions a button near the bottom of the screen.
     * @param button button to arrange
     * @param screenWidth screen width in pixels
     * @param screenHeight screen height in pixels
     */
    public static void layoutBottom(
        MenuButton button,
        float screenWidth,
        float screenHeight
    ) {
        float buttonWidth = Math.min(220f, screenWidth * 0.75f);
        float buttonHeight = Math.min(55f, screenHeight * 0.14f);
        button.setBounds(screenWidth / 2f, buttonHeight * 1.2f, buttonWidth, buttonHeight
        );
    }
    /**
     * Draws text centered at the specified position.
     * @param batch batch used for drawing
     * @param font font used for text
     * @param text button label or text to draw
     * @param scale text scale
     * @param centerX horizontal center
     * @param topY vertical position of the text top
     */
    public static void drawCentered(
        SpriteBatch batch,
        BitmapFont font,
        String text,
        float scale,
        float centerX,
        float topY
    ) {
        drawCentered(batch, font, text, scale, centerX, topY, TEXT_COLOR);
    }
    /**
     * Draws text centered at the specified position.
     * @param batch batch used for drawing
     * @param font font used for text
     * @param text button label or text to draw
     * @param scale text scale
     * @param centerX horizontal center
     * @param topY vertical position of the text top
     * @param color fallback or text color
     */
    public static void drawCentered(
        SpriteBatch batch,
        BitmapFont font,
        String text,
        float scale,
        float centerX,
        float topY,
        Color color
    ) {
        font.getData().setScale(scale);
        font.setColor(color);
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(batch, text, centerX - layout.width / 2f, topY);
    }
}
