package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;

/** Displays the audio and fog-of-war settings. */
public class SettingsScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previousScreen;
    private final MenuButton music = new MenuButton("Music", Color.GRAY);
    private final MenuButton effects = new MenuButton("Effects", Color.GRAY);
    private final MenuButton fog = new MenuButton("Fog", Color.GRAY);
    private final MenuButton back = new MenuButton("Back", Color.GRAY);
    private final MenuButton[] buttons = {music, effects, fog, back};
    /**
     * Creates the settings screen.
     * @param game shared game resources
     * @param previousScreen screen restored when returning
     */
    public SettingsScreen(Main game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        MenuButton.applySkin(buttons, game.buttonNormal, game.buttonHover);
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
        float panelWidth = Math.min(380f, width * 0.9f);
        float panelHeight = Math.min(470f, height * 0.9f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float buttonHeight = Math.min(55f, panelHeight * 0.12f);
        float gap = Math.min(15f, panelHeight * 0.03f);
        float buttonWidth = Math.min(240f, panelWidth * 0.72f);
        float top = panelY + panelHeight * 0.72f;
        music.setText("Music: " + (game.soundManager.isMusicEnabled() ? "ON" : "OFF"));
        effects.setText("Effects: " + (game.soundManager.isEffectsEnabled() ? "ON" : "OFF"));
        fog.setText("Fog of War: " + (game.isFogEnabled() ? "ON" : "OFF"));
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(width / 2f, top - buttonHeight / 2f - i * (buttonHeight + gap),
                buttonWidth, buttonHeight);
        }
        if (music.isClicked()) {
            game.setMusicEnabled(!game.soundManager.isMusicEnabled());
        } else if (effects.isClicked()) {
            game.setEffectsEnabled(!game.soundManager.isEffectsEnabled());
        } else if (fog.isClicked()) {
            game.setFogEnabled(!game.isFogEnabled());
        } else if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "SETTINGS",
            1.1f * scale, width / 2f, panelY + panelHeight * 0.85f);
        for (MenuButton button : buttons) {
            button.drawText(game.batch, game.menuFont, scale);
        }
        game.batch.end();
    }
    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }
}
