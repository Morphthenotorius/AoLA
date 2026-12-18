package AoLA.game.rules;

import com.badlogic.gdx.Preferences;

/** Stores which campaign maps are unlocked on this device. */
public final class CampaignProgress {
    private static final String[] MAPS = {
        "maps/STATION.properties",
        "maps/CORRIDORS.properties",
        "maps/BRITAIN.properties"
    };
    /** Stable identifier for completed runs across all three campaign maps. */
    public static final String LEADERBOARD_ID = "complete-campaign-v1";
    private static final String UNLOCKED = "highestUnlockedStage";
    private final Preferences preferences;

    /** Creates campaign progress backed by local preferences.
     * @param preferences local storage for unlocks
     */
    public CampaignProgress(Preferences preferences) {
        this.preferences = preferences;
    }

    /** Returns the order of a campaign map, or -1 for an unrelated map.
     * @param path map asset path
     * @return zero-based campaign index, or -1
     */
    public static int stageIndex(String path) {
        for (int i = 0; i < MAPS.length; i++) {
            if (MAPS[i].equals(path)) return i;
        }
        return -1;
    }

    /** Returns the map after the given campaign map.
     * @param path completed map path
     * @return next map path, or null for the final or an unrelated map
     */
    public static String nextMap(String path) {
        int stage = stageIndex(path);
        return stage >= 0 && stage + 1 < MAPS.length ? MAPS[stage + 1] : null;
    }

    /** Checks whether a map may be selected.
     * @param path map asset path
     * @return true for unlocked campaign stages and unrelated maps
     */
    public boolean isUnlocked(String path) {
        int stage = stageIndex(path);
        return stage < 0 || stage <= Math.max(0, preferences.getInteger(UNLOCKED, 0));
    }

    /** Unlocks the next stage after a completed map, without lowering progress.
     * @param path completed map asset path
     */
    public void complete(String path) {
        int stage = stageIndex(path);
        if (stage >= 0 && stage + 1 < MAPS.length) {
            int current = Math.max(0, preferences.getInteger(UNLOCKED, 0));
            preferences.putInteger(UNLOCKED, Math.max(current, stage + 1));
            preferences.flush();
        }
    }
}
