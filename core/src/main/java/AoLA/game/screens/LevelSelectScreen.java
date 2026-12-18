package AoLA.game.screens;

import AoLA.game.Main;
import AoLA.game.rules.CampaignProgress;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.Arrays;
import java.util.ArrayList;
/** Lists and opens the available properties maps. */
public class LevelSelectScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previousScreen;
    private final FileHandle[] maps;
    private final MenuButton previous = new MenuButton("Previous", Color.GRAY);
    private final MenuButton next = new MenuButton("Next", Color.GRAY);
    private final MenuButton play = new MenuButton("Play", Color.GREEN);
    private final MenuButton newGame = new MenuButton("New Game", Color.GREEN);
    private final MenuButton back = new MenuButton("Back", Color.GRAY);
    private final MenuButton[] buttons = {previous, next, play, newGame, back};
    private int selected;
    private String error;
    /** Creates the screen.
     * @param game shared game resources
     * @param previousScreen screen to restore when going back
     */
    public LevelSelectScreen(Main game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        maps = findMaps();
        Arrays.sort(maps, (first, second) -> {
            int a = CampaignProgress.stageIndex(first.path());
            int b = CampaignProgress.stageIndex(second.path());
            if (a < 0) a = Integer.MAX_VALUE;
            if (b < 0) b = Integer.MAX_VALUE;
            return a != b ? Integer.compare(a, b) : first.name().compareTo(second.name());
        });
        MenuButton.applySkin(buttons, game.buttonNormal, game.buttonHover);
    }
    /** Finds properties maps in the asset folder or the packaged asset list.
     * @return available map handles
     */
    private FileHandle[] findMaps() {
        FileHandle[] found = Gdx.files.internal("maps").list(".properties");
        if (found.length > 0) return found;
        ArrayList<FileHandle> result = new ArrayList<>();
        FileHandle assetList = Gdx.files.internal("assets.txt");
        if (assetList.exists()) {
            for (String line : assetList.readString("UTF-8").split("\r?\n")) {
                String path = line.trim().replace('\\', '/');
                if (path.startsWith("maps/") && path.endsWith(".properties")
                    && path.indexOf('/', 5) == -1) {
                    FileHandle map = Gdx.files.internal(path);
                    if (map.exists()) result.add(map);
                }
            }
        }
        return result.toArray(new FileHandle[0]);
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
        float panelWidth = Math.min(400f * menuScale, width * 0.90f);
        float panelHeight = Math.min(490f * menuScale, height * 0.92f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float buttonWidth = Math.min(220f * menuScale, panelWidth * 0.65f);
        float buttonHeight = Math.min(43f * menuScale, panelHeight * 0.09f);
        float gap = Math.min(11f * menuScale, panelHeight * 0.025f);
        float top = panelY + panelHeight * 0.72f;
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(width / 2f, top - buttonHeight / 2f - i * (buttonHeight + gap),
                buttonWidth, buttonHeight);
        }
        if (previous.isClicked() && maps.length > 0) {
            selected = (selected + maps.length - 1) % maps.length;
            error = null;
        } else if (next.isClicked() && maps.length > 0) {
            selected = (selected + 1) % maps.length;
            error = null;
        } else if ((play.isClicked() || newGame.isClicked()) && maps.length > 0) {
            error = null;
            if (!game.campaign.isUnlocked(maps[selected].path())) {
                error = "Complete the previous map first";
            }
            MazeMap check = null;
            try {
                if (error == null) {
                    check = new MazeMap(game.batch, maps[selected].path());
                    check.getExitPosition();
                    check.getPlayerSpawn();
                }
            } catch (RuntimeException exception) {
                error = "Could not load this map";
                Gdx.app.error("LevelSelect", "Invalid map " + maps[selected].path(), exception);
            } finally {
                if (check != null) check.dispose();
            }
            if (error == null) {
                String mapPath = maps[selected].path();
                if (newGame.isClicked()) {
                    game.saves.clear(mapPath);
                }
                game.setScreen(new GameScreen(game, mapPath));
                if (previousScreen instanceof GameScreen || previousScreen instanceof CharacterSelectScreen) {
                    previousScreen.dispose();
                }
                return;
            }
        } else if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        play.setText(maps.length > 0 && !game.campaign.isUnlocked(maps[selected].path()) ? "Locked"
            : maps.length > 0 && game.saves.hasProgress(maps[selected].path()) ? "Continue" : "Play");
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        String title = maps.length == 0 ? "No maps found" : maps[selected].nameWithoutExtension();
        if (maps.length > 0 && !game.campaign.isUnlocked(maps[selected].path())) {
            title += " (Locked)";
        }
        float titleScale = 0.55f * scale;
        game.menuFont.getData().setScale(titleScale);
        float titleWidth = new com.badlogic.gdx.graphics.g2d.GlyphLayout(game.menuFont, title).width;
        if (titleWidth > panelWidth * 0.78f) titleScale *= panelWidth * 0.78f / titleWidth;
        MenuButton.drawCentered(game.batch, game.menuFont, title, titleScale, width / 2f,
            panelY + panelHeight * 0.85f);
        if (error != null) {
            MenuButton.drawCentered(game.batch, game.menuFont, error, 0.55f * scale, width / 2f, panelY + panelHeight * 0.78f);
        }
        for (MenuButton button : buttons) button.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }
    /** {@inheritDoc} */
    @Override
    public void resize(int width, int height) {
        game.resizeCamera(width, height);
    }
}
