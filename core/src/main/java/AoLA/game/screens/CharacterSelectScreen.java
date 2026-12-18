package AoLA.game.screens;

import AoLA.game.Main;
import AoLA.game.entities.Concrete.aliens.Alien;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;

/** Lets the player choose Akber or a character form before selecting a level. */
public class CharacterSelectScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previous;
    private final MenuButton left = new MenuButton("<", Color.WHITE);
    private final MenuButton right = new MenuButton(">", Color.WHITE);
    private final MenuButton select = new MenuButton("Select", Color.WHITE);
    private final MenuButton back = new MenuButton("Back", Color.WHITE);
    private final MenuButton[] buttons = {left, right, select, back};
    private final Alien[] aliens = Alien.all();
    private final Texture[] textures = new Texture[1 + aliens.length];
    private final TextureRegion[] portraits = new TextureRegion[1 + aliens.length];
    private final String[] names = new String[1 + aliens.length];
    private final String[] paths = new String[1 + aliens.length];
    private int selected;

    /** Creates the screen.
     * @param game shared game resources
     * @param previous screen to restore when going back
     */
    public CharacterSelectScreen(Main game, Screen previous) {
        this.game = game;
        this.previous = previous;
        selected = 0;
        MenuButton.applySkin(buttons, game.buttonNormal, game.buttonHover);
        names[0] = "Akber V";
        paths[0] = "Akber_V/Akber_V.png";
        for (int i = 0; i < aliens.length; i++) {
            names[i + 1] = aliens[i].getName();
            paths[i + 1] = aliens[i].getSpritePath();
            if (paths[i + 1].equals(game.selectedAlienPath)) selected = i + 1;
        }
        for (int i = 0; i < paths.length; i++) {
            if (!Gdx.files.internal(paths[i]).exists()) continue;
            Pixmap source = new Pixmap(Gdx.files.internal(paths[i]));
            Pixmap compact = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
            compact.setBlending(Pixmap.Blending.None);
            compact.setFilter(Pixmap.Filter.NearestNeighbour);
            compact.drawPixmap(source, 0, 0, source.getWidth(), source.getHeight(), 0, 0, 256, 256);
            textures[i] = new Texture(compact);
            textures[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            portraits[i] = new TextureRegion(textures[i], 0, 0, 64, 64);
            source.dispose();
            compact.dispose();
        }
    }
    /** {@inheritDoc} */
    @Override public void show() { game.resizeCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()); }
    /** {@inheritDoc} */
    @Override public void render(float delta) {
        int width = Gdx.graphics.getWidth(), height = Gdx.graphics.getHeight();
        float menuScale = Gdx.graphics.isFullscreen()
            ? Math.max(1f, Math.min(1.5f, Math.min(width / 1280f, height / 720f)))
            : 1f;
        float scale = MenuButton.scaleFor(width, height) * menuScale;
        float panelWidth = Math.min(400f * menuScale, width * 0.90f);
        float panelHeight = Math.min(470f * menuScale, height * 0.90f);
        float panelX = (width - panelWidth) / 2f, panelY = (height - panelHeight) / 2f;
        float center = width / 2f;
        float arrowWidth = Math.min(60f * menuScale, panelWidth * 0.18f);
        float arrowHeight = Math.min(45f * menuScale, panelHeight * 0.11f);
        left.setBounds(center - panelWidth * 0.32f, panelY + panelHeight * 0.58f, arrowWidth, arrowHeight);
        right.setBounds(center + panelWidth * 0.32f, panelY + panelHeight * 0.58f, arrowWidth, arrowHeight);
        float buttonWidth = Math.min(190f * menuScale, panelWidth * 0.60f);
        float buttonHeight = Math.min(43f * menuScale, panelHeight * 0.095f);
        select.setBounds(center, panelY + panelHeight * 0.28f, buttonWidth, buttonHeight);
        back.setBounds(center, panelY + panelHeight * 0.16f, buttonWidth, buttonHeight);
        if (left.isClicked() || right.isClicked()
            || Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            boolean goLeft = left.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
            selected = (selected + (goLeft ? -1 : 1) + names.length) % names.length;
        } else if (select.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (portraits[selected] != null) {
                game.selectedAlienPath = selected >= 1 ? paths[selected] : null;
                game.setScreen(new LevelSelectScreen(game, this));
                return;
            }
        } else if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previous);
            dispose();
            return;
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "Choose Character", fittedScale("Choose Character", 0.50f * scale, panelWidth * 0.78f),
            center, panelY + panelHeight * 0.86f);
        float portraitSize = Math.min(panelWidth * 0.40f, panelHeight * 0.32f);
        if (portraits[selected] != null) {
            game.batch.draw(portraits[selected], center - portraitSize / 2f,
                panelY + panelHeight * 0.47f, portraitSize, portraitSize);
        } else {
            MenuButton.drawCentered(game.batch, game.menuFont, "Coming Soon", 0.55f * scale,
                center, panelY + panelHeight * 0.58f);
        }
        String label = selected == 0 ? "Akber V / Hypertrix" : names[selected];
        MenuButton.drawCentered(game.batch, game.menuFont, label,
            fittedScale(label, 0.52f * scale, panelWidth * 0.74f), center, panelY + panelHeight * 0.40f);
        for (MenuButton button : buttons) button.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }
    /** Keeps menu labels inside the panel.
     * @param text label to measure
     * @param desired preferred font scale
     * @param maxWidth available label width
     * @return a scale that fits the width
     */
    private float fittedScale(String text, float desired, float maxWidth) {
        game.menuFont.getData().setScale(desired);
        float width = new GlyphLayout(game.menuFont, text).width;
        return width > maxWidth ? desired * maxWidth / width : desired;
    }
    /** {@inheritDoc} */
    @Override public void resize(int width, int height) { game.resizeCamera(width, height); }
    /** {@inheritDoc} */
    @Override public void dispose() { for (Texture texture : textures) if (texture != null) texture.dispose(); }
}
