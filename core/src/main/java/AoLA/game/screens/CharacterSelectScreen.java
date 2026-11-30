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
import com.badlogic.gdx.utils.ScreenUtils;

public class CharacterSelectScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previous;
    private final MenuButton left = new MenuButton("<", Color.WHITE);
    private final MenuButton right = new MenuButton(">", Color.WHITE);
    private final MenuButton select = new MenuButton("Select", Color.WHITE);
    private final MenuButton back = new MenuButton("Back", Color.WHITE);
    private final MenuButton[] buttons = {left, right, select, back};
    private final Alien[] aliens = Alien.all();
    private final Texture[] textures = new Texture[2 + aliens.length];
    private final TextureRegion[] portraits = new TextureRegion[2 + aliens.length];
    private final String[] names = new String[2 + aliens.length];
    private final String[] paths = new String[2 + aliens.length];
    private int selected;

    public CharacterSelectScreen(Main game, Screen previous) {
        this.game = game;
        this.previous = previous;
        selected = game.akber10Selected ? 1 : 0;
        MenuButton.applySkin(buttons, game.buttonNormal, game.buttonHover);
        names[0] = "Classic Akber"; names[1] = "Akber10";
        paths[0] = "animations/akber_walk_v2.png"; paths[1] = "akber10/akber10.png";
        for (int i = 0; i < aliens.length; i++) {
            names[i + 2] = aliens[i].getName();
            paths[i + 2] = aliens[i].getSpritePath();
            if (paths[i + 2].equals(game.selectedAlienPath)) selected = i + 2;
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
    @Override public void show() { game.resizeCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()); }
    @Override public void render(float delta) {
        int width = Gdx.graphics.getWidth(), height = Gdx.graphics.getHeight();
        float scale = MenuButton.scaleFor(width, height);
        float panelWidth = Math.min(380f, width * 0.90f);
        float panelHeight = Math.min(450f, height * 0.90f);
        float panelX = (width - panelWidth) / 2f, panelY = (height - panelHeight) / 2f;
        float center = width / 2f;
        float arrowWidth = Math.min(60f, panelWidth * 0.18f);
        float arrowHeight = Math.min(45f, panelHeight * 0.11f);
        left.setBounds(center - panelWidth * 0.32f, panelY + panelHeight * 0.54f, arrowWidth, arrowHeight);
        right.setBounds(center + panelWidth * 0.32f, panelY + panelHeight * 0.54f, arrowWidth, arrowHeight);
        float buttonWidth = Math.min(200f, panelWidth * 0.65f);
        float buttonHeight = Math.min(48f, panelHeight * 0.11f);
        select.setBounds(center, panelY + panelHeight * 0.25f, buttonWidth, buttonHeight);
        back.setBounds(center, panelY + panelHeight * 0.12f, buttonWidth, buttonHeight);
        if (left.isClicked() || right.isClicked()
            || Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            boolean goLeft = left.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
            selected = (selected + (goLeft ? -1 : 1) + names.length) % names.length;
        } else if (select.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (portraits[selected] != null) {
                game.akber10Selected = selected == 1;
                game.selectedAlienPath = selected >= 2 ? paths[selected] : null;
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
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "Choose Character", 0.62f * scale,
            center, panelY + panelHeight * 0.87f);
        float portraitSize = Math.min(panelWidth * 0.43f, panelHeight * 0.35f);
        if (portraits[selected] != null) {
            game.batch.draw(portraits[selected], center - portraitSize / 2f,
                panelY + panelHeight * 0.40f, portraitSize, portraitSize);
        } else {
            MenuButton.drawCentered(game.batch, game.menuFont, "Coming Soon", 0.55f * scale,
                center, panelY + panelHeight * 0.58f);
        }
        MenuButton.drawCentered(game.batch, game.menuFont, names[selected],
            0.70f * scale, center, panelY + panelHeight * 0.38f);
        for (MenuButton button : buttons) button.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }
    @Override public void resize(int width, int height) { game.resizeCamera(width, height); }
    @Override public void dispose() { for (Texture texture : textures) if (texture != null) texture.dispose(); }
}
