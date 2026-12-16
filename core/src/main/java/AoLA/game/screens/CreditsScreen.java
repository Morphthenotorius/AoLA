package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;

/** Displays the team credits and returns to the previous screen. */
public class CreditsScreen implements Screen {
    private static final String[] CREDITS_LINES = {
        "Faig0 - Levels & Maps",
        "morphthenotorius - Player & Enemies",
        "KenanAsgarli - Collisions & Rules",
        "Aydin - Rendering & Camera",
        "mnmdzad - Screens, HUD & Docs"
    };
    private final Main game;
    private final Screen previousScreen;
    private final MenuButton backButton = new MenuButton("Back", new Color(0.15f, 0.30f, 0.60f, 1f));

    /** Creates a credits screen.
     * @param game shared game resources
     * @param previousScreen screen restored when returning
     */
    public CreditsScreen(Main game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        backButton.setSkin(game.buttonNormal, game.buttonHover);
    }

    /** {@inheritDoc} */
    @Override
    public void show() {
        game.resizeCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    /** {@inheritDoc} */
    @Override
    public void render(float delta) {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        float panelWidth = Math.min(520f, width * 0.90f);
        float panelHeight = Math.min(510f, height * 0.90f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float scale = MenuButton.scaleFor(width, height);
        float buttonWidth = Math.min(220f, panelWidth * 0.65f);
        float buttonHeight = Math.min(55f, panelHeight * 0.11f);
        backButton.setBounds(width / 2f, panelY + panelHeight * 0.16f, buttonWidth, buttonHeight);
        if (backButton.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }

        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "CREDITS",
            1.25f * scale, width / 2f, panelY + panelHeight * 0.84f);
        GlyphLayout layout = new GlyphLayout();
        for (int i = 0; i < CREDITS_LINES.length; i++) {
            float textScale = 0.65f * scale;
            game.menuFont.getData().setScale(textScale);
            layout.setText(game.menuFont, CREDITS_LINES[i]);
            if (layout.width > panelWidth * 0.75f) {
                textScale *= panelWidth * 0.75f / layout.width;
            }
            MenuButton.drawCentered(game.batch, game.menuFont, CREDITS_LINES[i],
                textScale, width / 2f, panelY + panelHeight * (0.69f - i * 0.09f));
        }
        backButton.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }

    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }

    /** {@inheritDoc} */
    @Override public void pause() {}
    /** {@inheritDoc} */
    @Override public void resume() {}
    /** {@inheritDoc} */
    @Override public void hide() {}
    /** {@inheritDoc} */
    @Override public void dispose() {}
}
