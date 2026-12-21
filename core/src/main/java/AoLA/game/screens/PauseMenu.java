package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Presents the pause menu and reports selected actions. */
public class PauseMenu {
    /** Actions that can be selected from the pause menu. */
    public enum Action {
        /** No action selected. */ NONE,
        /** Resume the current game. */ RESUME,
        /** Open map selection. */ LOAD_MAP,
        /** Open settings. */ SETTINGS,
        /** Restart the current game. */ RESTART,
        /** Show the leaderboard. */ LEADERBOARD,
        /** Exit to the main menu. */ EXIT
    }
    /** Creates a pause menu using the shared UI skin.
     * @param game shared game resources
     */
    public PauseMenu(Main game){
        MenuButton.applySkin(
            pauseButtons,
            game.buttonNormal,
            game.buttonHover
        );

        pausePanel = new TextureRegion(game.uiPanel);
    }
    private final TextureRegion pausePanel;

    private final MenuButton resumeButton =
        new MenuButton("Resume", new Color(0.16f, 0.48f, 0.24f, 1f));

    private final MenuButton loadMapButton =
        new MenuButton("Load Map", new Color(0.15f, 0.30f, 0.60f, 1f));

    private final MenuButton settingsButton =
        new MenuButton("Settings", new Color(0.20f, 0.35f, 0.55f, 1f));

    private final MenuButton restartButton =
        new MenuButton("Restart", new Color(0.62f, 0.20f, 0.17f, 1f));

    private final MenuButton leaderboardButton =
        new MenuButton("Leaderboard", new Color(0.15f, 0.30f, 0.60f, 1f));

    private final MenuButton exitButton =
        new MenuButton("Exit to Menu", new Color(0.30f, 0.30f, 0.34f, 1f));

    private final MenuButton[] pauseButtons = {
        resumeButton,
        loadMapButton,
        settingsButton,
        restartButton,
        leaderboardButton,
        exitButton
    };

    /** Updates button positions and checks for an action.
     * @param width viewport width
     * @param height viewport height
     * @return selected action, or NONE
     */
    public Action update(int width,int height){
        float panelHeight = Math.min(490f, height * 0.92f);
        float panelWidth = Math.min(380f, width * 0.90f);
        float panelY = (height - panelHeight) / 2f;
        float buttonHeight = Math.min(40f, panelHeight * 0.08f);
        float gap = Math.min(8f, panelHeight * 0.016f);
        float buttonWidth = Math.min(220f, panelWidth * 0.72f);
        float pauseTop = panelY + panelHeight * 0.70f;
        for (int i = 0; i < pauseButtons.length; i++) {
            float centerY = pauseTop - buttonHeight / 2f - i * (buttonHeight + gap);
            pauseButtons[i].setBounds(width / 2f, centerY, buttonWidth, buttonHeight);
        }
        if (resumeButton.isClicked()) return Action.RESUME;
        if (loadMapButton.isClicked()) return Action.LOAD_MAP;
        if (settingsButton.isClicked()) return Action.SETTINGS;
        if (restartButton.isClicked()) return Action.RESTART;
        if (leaderboardButton.isClicked()) return Action.LEADERBOARD;
        if (exitButton.isClicked()) return Action.EXIT;
        return Action.NONE;
    }

    /** Draws the pause overlay and menu.
     * @param batch sprite batch used for UI
     * @param shapeRenderer renderer for the overlay and buttons
     * @param font menu text font
     * @param width viewport width
     * @param height viewport height
     */
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font,int width,int height){
            float scale = MenuButton.scaleFor(
                width,
                height
            );

            Gdx.gl.glEnable(GL20.GL_BLEND);

            Gdx.gl.glBlendFunc(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA
            );

            shapeRenderer.begin(
                ShapeRenderer.ShapeType.Filled
            );

            shapeRenderer.setColor(
                0f,
                0f,
                0f,
                0.7f
            );

            shapeRenderer.rect(
                0f,
                0f,
                width,
                height
            );

            shapeRenderer.end();

            float panelWidth = Math.min(
                380f,
                width * 0.90f
            );

            float panelHeight = Math.min(
                490f,
                height * 0.92f
            );

            float panelX = (width - panelWidth) / 2f;
            float panelY = (height - panelHeight) / 2f;

            batch.begin();

            batch.draw(
                pausePanel,
                panelX,
                panelY,
                panelWidth,
                panelHeight
            );

            batch.end();

            shapeRenderer.begin(
                ShapeRenderer.ShapeType.Filled
            );

            for (MenuButton button : pauseButtons) {
                button.drawShape(shapeRenderer);
            }

            shapeRenderer.end();

            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.begin();

            MenuButton.drawCentered(
                batch,
                font,
                "PAUSED",
                1.15f * Math.min(scale, panelWidth / 380f),
                width / 2f,
                panelY + panelHeight * 0.84f
            );

            for (MenuButton button : pauseButtons) {
                button.drawText(
                    batch,
                    font,
                    scale
                );
            }

            batch.end();
        }
    }


