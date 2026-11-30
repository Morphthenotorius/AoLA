package AoLA.game.screens;

import AoLA.game.HUD.GameTimer;
import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;

/** Displays the saved best score and time. */
public class LeaderBoardScreen implements Screen {
    private final Main game;
    private final Screen previousScreen;
    private final MenuButton timeBox =
        new MenuButton("Time: --:--", new Color(0.30f, 0.30f, 0.34f, 1f));
    private final MenuButton scoreBox =
        new MenuButton("Score: 0", new Color(0.30f, 0.30f, 0.34f, 1f));
    private final MenuButton backButton =
        new MenuButton("Back", new Color(0.15f, 0.30f, 0.60f, 1f));
    /**
     * Creates the leader board screen.
     * @param game shared game resources
     * @param previousScreen screen restored when returning
     */
    public LeaderBoardScreen(Main game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        backButton.setSkin(game.buttonNormal, game.buttonHover);
        scoreBox.setSkin(game.buttonNormal, game.buttonNormal);
        timeBox.setSkin(game.buttonNormal, game.buttonNormal);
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
        float scale = MenuButton.scaleFor(width, height);
        float panelWidth = Math.min(380f, width * 0.85f);
        float panelHeight = Math.min(430f, height * 0.85f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float buttonWidth = Math.min(220f, width * 0.75f);
        float buttonHeight = Math.min(55f, height * 0.14f);
        int trophyScale = Math.max(1, (int) (buttonHeight / game.trophyTexture.getHeight()));
        float trophyW = game.trophyTexture.getWidth() * trophyScale;
        float trophyH = game.trophyTexture.getHeight() * trophyScale;
        float gap = 12f * scale;
        float groupWidth = trophyW + gap + buttonWidth;
        float groupX = (width - groupWidth) / 2f;
        float scoreY = panelY + panelHeight * 0.45f;
        float timeY = scoreY + buttonHeight + gap;
        float boxX = groupX + trophyW + gap + buttonWidth / 2f;
        scoreBox.setBounds(boxX, scoreY, buttonWidth, buttonHeight);
        scoreBox.setText("Score: " + game.getBestScore());
        timeBox.setBounds(boxX, timeY, buttonWidth, buttonHeight);
        timeBox.setText("Time: " + GameTimer.format(game.getBestTime()));
        backButton.setBounds(width / 2f, panelY + buttonHeight * 1.7f, buttonWidth, buttonHeight);
        if (backButton.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        float sandH = buttonHeight;
        float sandW = sandH * game.sandWatchTexture.getWidth() / game.sandWatchTexture.getHeight();
        float sandX = groupX + (trophyW - sandW) / 2f;
        game.menuFont.getData().setScale(1f);
        float titleWidthAtOne = new GlyphLayout(game.menuFont, "LEADERBOARD").width;
        float titleScale = Math.min(2f * scale, panelWidth * 0.82f / titleWidthAtOne);
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "LEADERBOARD", titleScale, width / 2f, panelY + panelHeight - 90f * scale);
        game.batch.draw(game.trophyTexture, groupX, scoreY - trophyH / 2f, trophyW, trophyH);
        game.batch.draw(game.sandWatchTexture, sandX, timeY - sandH / 2f, sandW, sandH);
        timeBox.drawText(game.batch, game.menuFont, scale);
        scoreBox.drawText(game.batch, game.menuFont, scale);
        backButton.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }
    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }
    /** {@inheritDoc} */
    @Override
    public void pause() {}
    /** {@inheritDoc} */
    @Override
    public void resume() {}
    /** {@inheritDoc} */
    @Override
    public void hide() {}
    /** {@inheritDoc} */
    @Override
    public void dispose() {}
}
