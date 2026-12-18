package AoLA.game.screens;

import AoLA.game.HUD.GameTimer;
import AoLA.game.Main;
import AoLA.game.rules.CampaignProgress;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;

/** Displays the best result for a completed three-map campaign. */
public class LeaderBoardScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previousScreen;
    private final MenuButton back = new MenuButton("Back", Color.GRAY);

    /** Opens the campaign leaderboard.
     * @param game shared game resources
     * @param previousScreen screen to return to
     */
    public LeaderBoardScreen(Main game, Screen previousScreen) {
        this(game, previousScreen, null);
    }

    /** Opens the campaign leaderboard from any screen.
     * @param game shared game resources
     * @param previousScreen screen to return to
     * @param mapPath current map; retained for existing callers
     */
    public LeaderBoardScreen(Main game, Screen previousScreen, String mapPath) {
        this.game = game;
        this.previousScreen = previousScreen;
        back.setSkin(game.buttonNormal, game.buttonHover);
    }

    @Override public void show() {
        game.resizeCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override public void render(float delta) {
        int width = Gdx.graphics.getWidth(), height = Gdx.graphics.getHeight();
        float scale = MenuButton.scaleFor(width, height);
        float panelWidth = Math.min(520f, width * 0.92f);
        float panelHeight = Math.min(570f, height * 0.94f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        back.setBounds(width / 2f, panelY + panelHeight * 0.20f,
            panelWidth * 0.65f, panelHeight * 0.085f);
        if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        String score = "Coins: --", time = "Time: --:--";
        String id = CampaignProgress.LEADERBOARD_ID;
        if (game.mapLeaderboard.hasResult(id)) {
            score = "Coins: " + game.mapLeaderboard.getBestScore(id);
            time = "Time: " + GameTimer.format(game.mapLeaderboard.getBestTime(id));
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "LEADERBOARD", 0.8f * scale,
            width / 2f, panelY + panelHeight * 0.86f);
        MenuButton.drawCentered(game.batch, game.menuFont, "Full campaign", 0.65f * scale,
            width / 2f, panelY + panelHeight * 0.68f);
        MenuButton.drawCentered(game.batch, game.menuFont, score, 0.65f * scale,
            width / 2f, panelY + panelHeight * 0.56f);
        MenuButton.drawCentered(game.batch, game.menuFont, time, 0.65f * scale,
            width / 2f, panelY + panelHeight * 0.46f);
        back.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }

    @Override public void resize(int width, int height) { game.resizeCamera(width, height); }
}
