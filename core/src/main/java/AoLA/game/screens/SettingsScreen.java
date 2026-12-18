package AoLA.game.screens;

import AoLA.game.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
/** Lets the player change audio and fog settings. */
public class SettingsScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previousScreen;
    private final MenuButton effects = new MenuButton("Effects", Color.GRAY);
    private final MenuButton fog = new MenuButton("Fog", Color.GRAY);
    private final MenuButton back = new MenuButton("Back", Color.GRAY);
    private final MenuButton[] buttons = {effects, fog, back};
    private boolean draggingMusic;
    /** Creates the screen.
     * @param game shared game resources
     * @param previousScreen screen to restore when going back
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
        float menuScale = Gdx.graphics.isFullscreen()
            ? Math.max(1f, Math.min(1.5f, Math.min(width / 1280f, height / 720f)))
            : 1f;
        float scale = MenuButton.scaleFor(width, height) * menuScale;
        float panelWidth = Math.min(380f * menuScale, width * 0.9f);
        float panelHeight = Math.min(470f * menuScale, height * 0.9f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float buttonHeight = Math.min(55f * menuScale, panelHeight * 0.12f);
        float gap = Math.min(15f * menuScale, panelHeight * 0.03f);
        float buttonWidth = Math.min(240f * menuScale, panelWidth * 0.72f);
        float top = panelY + panelHeight * 0.55f;
        float barWidth = Math.min(220f * menuScale, panelWidth * 0.64f);
        float barX = (width - barWidth) / 2f;
        float barY = panelY + panelHeight * 0.66f;
        float barHeight = Math.max(8f, 12f * scale);
        float mouseX = Gdx.input.getX();
        float mouseY = height - Gdx.input.getY();
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
            && mouseX >= barX - 12f && mouseX <= barX + barWidth + 12f
            && mouseY >= barY - 12f && mouseY <= barY + barHeight + 12f) {
            draggingMusic = true;
        }
        if (draggingMusic && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            game.soundManager.setMusicVolume((mouseX - barX) / barWidth);
        } else if (draggingMusic) {
            draggingMusic = false;
            game.setMusicVolume(game.soundManager.getMusicVolume());
        }
        effects.setText("Effects: " + (game.soundManager.isEffectsEnabled() ? "ON" : "OFF"));
        fog.setText("Fog of War: " + (game.isFogEnabled() ? "ON" : "OFF"));
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(width / 2f, top - buttonHeight / 2f - i * (buttonHeight + gap),
                buttonWidth, buttonHeight);
        }
        if (effects.isClicked()) {
            game.setEffectsEnabled(!game.soundManager.isEffectsEnabled());
        } else if (fog.isClicked()) {
            game.setFogEnabled(!game.isFogEnabled());
        } else if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "SETTINGS", 1.1f * scale, width / 2f, panelY + panelHeight * 0.85f);
        MenuButton.drawCentered(game.batch, game.menuFont,
            "Music: " + Math.round(game.soundManager.getMusicVolume() * 100f) + "%",
            0.5f * scale, width / 2f, panelY + panelHeight * 0.76f);
        for (MenuButton button : buttons) {
            button.drawText(game.batch, game.menuFont, scale);
        }
        game.batch.end();
        float level = game.soundManager.getMusicVolume();
        game.shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0.08f, 0.12f, 0.20f, 1f);
        game.shapeRenderer.rect(barX, barY, barWidth, barHeight);
        game.shapeRenderer.setColor(0.10f, 0.80f, 0.95f, 1f);
        game.shapeRenderer.rect(barX + 2f, barY + 2f, Math.max(0f, (barWidth - 4f) * level), barHeight - 4f);
        game.shapeRenderer.setColor(Color.WHITE);
        game.shapeRenderer.rect(barX + (barWidth - 4f) * level - 4f, barY - 3f, 8f, barHeight + 6f);
        game.shapeRenderer.end();
    }
    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }
}
