package AoLA.game.rules;

import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.SerializationException;

/** Stores per-map snapshots and collected key IDs in local preferences. */
public final class SaveManager {
    private final Preferences preferences;
    private final Json json = new Json();
    private static final String SNAPSHOT_PREFIX = "game-state-v1:";

    /** Serializable state of a single map. */
    public static class Snapshot {
        /** Player world x-coordinate. */
        public float x;
        /** Player world y-coordinate. */
        public float y;
        /** Elapsed gameplay time in seconds. */
        public float elapsed;
        /** Player health. */
        public int health;
        /** Collected coin count. */
        public int coins;
        /** Total coins when this map was entered, for per-map scoring. */
        public int stageStartCoins;
        /** Total elapsed seconds when this map was entered. */
        public float stageStartElapsed;
        /** Whether this run started on the first campaign map. */
        public boolean campaignRun;
        /** Whether Akber10 was selected. */
        public boolean akber10;
        /** Directly selected alien sprite path, or null. */
        public String alienPath;
        /** Saved enemy records. */
        public java.util.ArrayList<EnemyData> enemies = new java.util.ArrayList<>();
        /** Creates an empty snapshot for JSON deserialization. */
        public Snapshot() { }
    }

    /** Type, position and health of one enemy. */
    public static class EnemyData {
        /** Enemy class name. */
        public String type;
        /** Enemy world x-coordinate. */
        public float x;
        /** Enemy world y-coordinate. */
        public float y;
        /** Enemy health. */
        public int health;
        /** Creates an empty enemy record for JSON deserialization. */
        public EnemyData() { }
    }

    /** Saves a snapshot immediately.
     * @param mapPath map asset path used as the save key
     * @param snapshot state to serialize
     */
    public void saveState(String mapPath, Snapshot snapshot) {
        preferences.putString(SNAPSHOT_PREFIX + mapPath, json.toJson(snapshot));
        preferences.flush();
    }

    /** Loads a saved snapshot.
     * @param mapPath map asset path
     * @return saved snapshot, or null if absent or invalid
     */
    public Snapshot loadState(String mapPath) {
        String saved = preferences.getString(SNAPSHOT_PREFIX + mapPath, "");
        if (saved.isEmpty()) return null;
        try { return json.fromJson(Snapshot.class, saved); }
        catch (SerializationException ex) { return null; }
    }


    /** Creates a save manager.
     * @param preferences local storage used for progress
     */
    public SaveManager(Preferences preferences) {
        this.preferences = preferences;
    }

    /** Checks for a snapshot or legacy key progress.
     * @param mapPath map asset path
     * @return true if stored progress exists
     */
    public boolean hasProgress(String mapPath) {
        return !preferences.getString(SNAPSHOT_PREFIX + mapPath, "").isEmpty()
            || !preferences.getString(mapPath, "").isEmpty();
    }

    /** Restores valid saved key IDs into the given rules.
     * @param mapPath map asset path
     * @param rules rules to receive collected key IDs
     */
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

    /** Persists collected key IDs for one map.
     * @param mapPath map asset path
     * @param rules current game rules
     */
    public void saveKeys(String mapPath, GameRules rules) {
        StringBuilder keys = new StringBuilder();
        for (int id : rules.getCollectedKeyIds()) {
            if (keys.length() > 0) keys.append(',');
            keys.append(id);
        }
        preferences.putString(mapPath, keys.toString()).flush();
    }

    /** Removes snapshot and key progress for a map.
     * @param mapPath map asset path
     */
    public void clear(String mapPath) {
        preferences.remove(mapPath);
        preferences.remove(SNAPSHOT_PREFIX + mapPath);
        preferences.flush();
    }
}
