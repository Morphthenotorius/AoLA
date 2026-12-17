package AoLA.game.screens;

import AoLA.game.HUD.GameTimer;
import AoLA.game.Main;
import AoLA.game.rules.MapLeaderboard;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
/** Displays a separate saved score and time for each available properties map. */
public class LeaderBoardScreen extends ScreenAdapter {
    private final Main game;
    private final Screen previousScreen;
    private final FileHandle[] maps;
    private final MenuButton previous = new MenuButton("Previous", Color.GRAY);
    private final MenuButton next = new MenuButton("Next", Color.GRAY);
    private final MenuButton back = new MenuButton("Back", Color.GRAY);
    private final MenuButton[] buttons = {previous, next, back};
    private int selected;
    private String selectedId;
    private String loadError;

    /** Opens the board at the first map.
     * @param game shared game resources
     * @param previousScreen screen to return to
     */
    public LeaderBoardScreen(Main game, Screen previousScreen) {
        this(game, previousScreen, null);
    }
    /** Opens the board at the currently played map when provided.
     * @param game shared game resources
     * @param previousScreen screen to return to
     * @param mapPath initially selected map path, or null for the first map
     */
    public LeaderBoardScreen(Main game, Screen previousScreen, String mapPath) {
        this.game = game;
        this.previousScreen = previousScreen;
        maps = findMaps();
        Arrays.sort(maps, Comparator.comparing(FileHandle::name));
        for (int i = 0; i < maps.length; i++) {
            if (maps[i].path().equals(mapPath)) selected = i;
        }
        MenuButton.applySkin(buttons, game.buttonNormal, game.buttonHover);
        updateSelectedId();
    }
    /** Finds properties maps in the assets directory or packaged asset list.
     * @return available map files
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
                    FileHandle file = Gdx.files.internal(path);
                    if (file.exists()) result.add(file);
                }
            }
        }
        return result.toArray(new FileHandle[0]);
    }
    /** Recomputes the selected map identifier and records read errors. */
    private void updateSelectedId() {
        selectedId = null;
        loadError = null;
        if (maps.length == 0) return;
        try { selectedId = MapLeaderboard.mapId(maps[selected]); }
        catch (RuntimeException ex) { loadError = "Cannot read map"; }
    }
    /** {@inheritDoc} */
    @Override public void show() {
        game.resizeCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }
    /** {@inheritDoc} */
    @Override public void render(float delta) {
        int width = Gdx.graphics.getWidth(), height = Gdx.graphics.getHeight();
        float scale = MenuButton.scaleFor(width, height);
        float panelWidth = Math.min(520f, width * 0.92f);
        float panelHeight = Math.min(570f, height * 0.94f);
        float panelX = (width - panelWidth) / 2f;
        float panelY = (height - panelHeight) / 2f;
        float buttonWidth = panelWidth * 0.65f;
        float buttonHeight = panelHeight * 0.085f;
        previous.setBounds(width / 2f, panelY + panelHeight * 0.34f, buttonWidth, buttonHeight);
        next.setBounds(width / 2f, panelY + panelHeight * 0.24f, buttonWidth, buttonHeight);
        back.setBounds(width / 2f, panelY + panelHeight * 0.14f, buttonWidth, buttonHeight);
        if (previous.isClicked() && maps.length > 0) {
            selected = (selected + maps.length - 1) % maps.length;
            updateSelectedId();
        } else if (next.isClicked() && maps.length > 0) {
            selected = (selected + 1) % maps.length;
            updateSelectedId();
        } else if (back.isClicked() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(previousScreen);
            return;
        }
        String name = maps.length == 0 ? "No maps found" : maps[selected].nameWithoutExtension();
        String score = "Score: --", time = "Time: --:--";
        if (selectedId != null && game.mapLeaderboard.hasResult(selectedId)) {
            score = "Score: " + game.mapLeaderboard.getBestScore(selectedId);
            time = "Time: " + GameTimer.format(game.mapLeaderboard.getBestTime(selectedId));
        }
        ScreenUtils.clear(0.025f, 0.03f, 0.045f, 1f);
        game.batch.begin();
        game.drawMenuBackground(delta, width, height);
        game.batch.draw(game.uiPanel, panelX, panelY, panelWidth, panelHeight);
        MenuButton.drawCentered(game.batch, game.menuFont, "LEADERBOARD", 0.8f * scale, width / 2f, panelY + panelHeight * 0.86f);
        MenuButton.drawCentered(game.batch, game.menuFont, name, 0.7f * scale, width / 2f, panelY + panelHeight * 0.72f);
        MenuButton.drawCentered(game.batch, game.menuFont, score, 0.65f * scale, width / 2f, panelY + panelHeight * 0.61f);
        MenuButton.drawCentered(game.batch, game.menuFont, loadError == null ? time : loadError, 0.65f * scale, width / 2f, panelY + panelHeight * 0.52f);
        for (MenuButton button : buttons) button.drawText(game.batch, game.menuFont, scale);
        game.batch.end();
    }
    /** {@inheritDoc} */
    @Override public void resize(int width, int height) { game.resizeCamera(width, height); }
}
