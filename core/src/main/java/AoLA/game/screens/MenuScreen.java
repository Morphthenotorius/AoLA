package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

/** Main menu with navigation to the game and other screens. */
public class MenuScreen implements Screen {

    private final Main game;

    private final MenuButton startButton = new MenuButton(
        "Start",
        new Color(0.16f, 0.48f, 0.24f, 1f)
    );

    private final MenuButton leaderboardButton = new MenuButton(
        "Leaderboard",
        new Color(0.15f, 0.30f, 0.60f, 1f)
    );

    private final MenuButton settingsButton = new MenuButton(
        "Settings",
        new Color(0.20f, 0.35f, 0.55f, 1f)
    );

    private final MenuButton creditsButton = new MenuButton(
        "Credits",
        new Color(0.40f, 0.25f, 0.55f, 1f)
    );

    private final MenuButton quitButton = new MenuButton(
        "Quit Game",
        new Color(0.62f, 0.20f, 0.17f, 1f)
    );

    private final MenuButton[] buttons = {
        startButton,
        leaderboardButton,
        settingsButton,
        creditsButton,
        quitButton
    };

    /**
     * Creates the main menu screen.
     *
     * @param game shared game resources
     */
    public MenuScreen(Main game) {
        this.game = game;

        MenuButton.applySkin(
            buttons,
            game.buttonNormal,
            game.buttonHover
        );
    }

    /** {@inheritDoc} */
    @Override
    public void show() {
        game.resizeCamera(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        game.soundManager.playMenuMusic();
    }

    /** {@inheritDoc} */
    @Override
    public void render(float delta) {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        ScreenUtils.clear(0.07f, 0.04f, 0.05f, 1f);

        // Enlarge the menu in fullscreen.
        float menuScale = Gdx.graphics.isFullscreen()
            ? Math.max(
            1f,
            Math.min(
                1.5f,
                Math.min(
                    width / 1280f,
                    height / 720f
                )
            )
        )
            : 1f;

        float scale = MenuButton.scaleFor(
            width,
            height
        ) * menuScale;

        float panelHeight = Math.min(
            490f * menuScale,
            height * 0.92f
        );

        float panelWidth = Math.min(
            380f * menuScale,
            width * 0.90f
        );

        float panelY = (height - panelHeight) / 2f;
        float panelX = (width - panelWidth) / 2f;

        float buttonHeight = Math.min(
            46f * menuScale,
            panelHeight * 0.09f
        );

        float gap = Math.min(
            10f * menuScale,
            panelHeight * 0.02f
        );

        float top = panelY + panelHeight * 0.66f;

        // Place the buttons in a vertical column.
        for (int i = 0; i < buttons.length; i++) {
            float buttonY =
                top
                    - buttonHeight / 2f
                    - i * (buttonHeight + gap);

            float buttonWidth = Math.min(
                210f * menuScale,
                panelWidth * 0.64f
            );

            buttons[i].setBounds(
                width / 2f,
                buttonY,
                buttonWidth,
                buttonHeight
            );
        }

        if (startButton.isClicked()) {
            game.setScreen(
                new CharacterSelectScreen(game, this)
            );
            return;
        }

        if (quitButton.isClicked()) {
            Gdx.app.exit();
            return;
        }

        if (leaderboardButton.isClicked()) {
            game.setScreen(
                new LeaderBoardScreen(game, this)
            );
            return;
        }

        if (settingsButton.isClicked()) {
            game.setScreen(
                new SettingsScreen(game, this)
            );
            return;
        }

        if (creditsButton.isClicked()) {
            game.setScreen(
                new CreditsScreen(game, this)
            );
            return;
        }

        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);

        // Draw the background and menu panel.
        game.batch.begin();

        game.drawMenuBackground(
            delta,
            width,
            height
        );

        game.batch.draw(
            game.uiPanel,
            panelX,
            panelY,
            panelWidth,
            panelHeight
        );

        game.batch.end();

        // Draw fallback button shapes when a skin is unavailable.
        game.shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        for (MenuButton button : buttons) {
            button.drawShape(game.shapeRenderer);
        }

        game.shapeRenderer.end();

        game.batch.begin();

        // Draw each title word at its own size.
        MenuButton.drawCentered(
            game.batch,
            game.menuFont,
            "Adventures",
            0.78f * scale,
            width / 2f,
            panelY + panelHeight * 0.90f
        );

        MenuButton.drawCentered(
            game.batch,
            game.menuFont,
            "of",
            0.38f * scale,
            width / 2f,
            panelY + panelHeight * 0.835f
        );

        MenuButton.drawCentered(
            game.batch,
            game.menuFont,
            "Lil",
            0.55f * scale,
            width / 2f,
            panelY + panelHeight * 0.79f
        );

        MenuButton.drawCentered(
            game.batch,
            game.menuFont,
            "Akber",
            0.78f * scale,
            width / 2f,
            panelY + panelHeight * 0.745f
        );

        for (MenuButton button : buttons) {
            button.drawText(
                game.batch,
                game.menuFont,
                scale
            );
        }

        game.batch.end();
    }

    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }

    /** {@inheritDoc} */
    @Override
    public void pause() {
    }

    /** {@inheritDoc} */
    @Override
    public void resume() {
    }

    /** {@inheritDoc} */
    @Override
    public void hide() {
    }

    /** {@inheritDoc} */
    @Override
    public void dispose() {
    }
}
