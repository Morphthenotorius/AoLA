package AoLA.game.rules;

import com.badlogic.gdx.Preferences;

public final class SaveManager {
    private final Preferences preferences;

    public SaveManager(Preferences preferences) {
        this.preferences = preferences;
    }

    public boolean hasProgress(String mapPath) {
        return !preferences.getString(mapPath, "").isEmpty();
    }

    public void loadKeys(String mapPath, GameRules rules) {
        for (String id : preferences.getString(mapPath, "").split(",")) {
            if (id.isEmpty()) continue;
            try {
                rules.collectKey(Integer.parseInt(id));
            } catch (NumberFormatException ignored) {
                // Skip invalid entries and restore the remaining keys.
            }
        }
    }

    public void saveKeys(String mapPath, GameRules rules) {
        StringBuilder keys = new StringBuilder();
        for (int id : rules.getCollectedKeyIds()) {
            if (keys.length() > 0) keys.append(',');
            keys.append(id);
        }
        preferences.putString(mapPath, keys.toString()).flush();
    }

    public void clear(String mapPath) {
        preferences.remove(mapPath);
        preferences.flush();
    }
}
