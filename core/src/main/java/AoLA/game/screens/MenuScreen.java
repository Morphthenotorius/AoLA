package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

/** Main menu with navigation to the game and other screens. */
public class MenuScreen implements Screen {
    private final Main game;
    private final MenuButton startButton=new MenuButton("Start",new Color(0.16f,0.48f,0.24f,1f));
    private final MenuButton leaderboardButton=new MenuButton("Leaderboard",new Color(0.15f,0.30f,0.60f,1f));
    private final MenuButton settingsButton=new MenuButton("Settings",new Color(0.20f,0.35f,0.55f,1f));
    private final MenuButton creditsButton=new MenuButton("Credits",new Color(0.40f,0.25f,0.55f,1f));
    private final MenuButton quitButton=new MenuButton("Quit Game", new Color(0.62f, 0.20f, 0.17f, 1f));
    private final MenuButton[] buttons={startButton,leaderboardButton,settingsButton,creditsButton,quitButton};
    /** Creates the screen.
     * @param game shared game resources
     */
    public MenuScreen(Main game) {
        this.game=game;
        MenuButton.applySkin(buttons,game.buttonNormal,game.buttonHover);
    }
    /** {@inheritDoc} */
    @Override
    public void show() {
        game.resizeCamera(Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        game.soundManager.playMenuMusic();
    }
    /** {@inheritDoc} */
    @Override
    public void render(float delta) {
        int width=Gdx.graphics.getWidth();
        int height=Gdx.graphics.getHeight();
        ScreenUtils.clear(0.07f, 0.04f, 0.05f, 1f);
        float scale=MenuButton.scaleFor(width,height);
        float panelHeight = Math.min(490f, height * 0.92f);
        float panelWidth = Math.min(380f, width * 0.90f);
        float panelY = (height - panelHeight) / 2f;
        float buttonHeight = Math.min(46f, panelHeight * 0.09f);
        float gap = Math.min(12f, panelHeight * 0.025f);
        float top = panelY + panelHeight * 0.70f;
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(width / 2f, top - buttonHeight / 2f - i * (buttonHeight + gap),
                Math.min(210f, panelWidth * 0.64f), buttonHeight);
        }
        if (startButton.isClicked()){
            game.setScreen(new CharacterSelectScreen(game, this));
            return;
        }
        if (quitButton.isClicked()) {
            Gdx.app.exit();
            return;
        }
        if (leaderboardButton.isClicked()){
            game.setScreen(new LeaderBoardScreen(game,this));
            return;
        }
        if (settingsButton.isClicked()) {
            game.setScreen(new SettingsScreen(game, this));
            return;
        }
        if (creditsButton.isClicked()){
            game.setScreen(new CreditsScreen(game,this));
            return;
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        float panelX = (width - panelWidth) / 2f;
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        game.batch.end();
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for(MenuButton button:buttons){
            button.drawShape(game.shapeRenderer);
        }
        game.shapeRenderer.end();
        game.batch.begin();
        MenuButton.drawCentered(game.batch, game.menuFont, "AoLA", 1.05f * scale, width / 2f, panelY + panelHeight * 0.86f);
        for (MenuButton button:buttons){
            button.drawText(game.batch,game.menuFont,scale);
        }
        game.batch.end();}
    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width,height);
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
