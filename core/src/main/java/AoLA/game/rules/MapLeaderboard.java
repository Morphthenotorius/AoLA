package AoLA.game.rules;

import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
/** Stores the best score and its time independently for each map file. */
public final class MapLeaderboard {
    private final Preferences preferences;
    /** Creates a leaderboard backed by local preferences.
     * @param preferences storage for map results
     */
    public MapLeaderboard(Preferences preferences) {
        this.preferences = preferences;
    }
    /** Hashes file contents so maps with the same filename remain separate.
     * @param file map file to identify
     * @return hexadecimal SHA-256 identifier of the file contents
     * @throws IllegalStateException if the map cannot be read or hashing is unavailable
     */
    public static String mapId(FileHandle file) {
        try (InputStream in=file.read()){
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer  = new byte[8192];
            int count;
            while ((count=in.read(buffer)) != -1) digest.update(buffer, 0, count);
            StringBuilder id = new StringBuilder();
            for (byte b : digest.digest()) id.append(String.format("%02x", b & 0xff));
            return id.toString();
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Cannot identify map: " + file.path(), e);
        }
    }

    /** Checks whether a map has a recorded result.
     * @param mapId map content identifier
     * @return true if a result exists
     */
    public boolean hasResult(String mapId) { return preferences.contains(key(mapId, "score")); }
    /** Returns the best score for a map.
     * @param mapId map content identifier
     * @return best score, or zero if none is recorded
     */
    public int getBestScore(String mapId) { return preferences.getInteger(key(mapId, "score"), 0); }
    /** Returns the time associated with the best score.
     * @param mapId map content identifier
     * @return elapsed seconds, or -1 if none is recorded
     */
    public float getBestTime(String mapId) { return preferences.getFloat(key(mapId, "time"), -1f); }

    /** Saves a better result: higher score wins, then shorter time breaks ties.
     * @param mapId map content identifier
     * @param score non-negative coin score
     * @param seconds finite, non-negative elapsed time
     * @throws IllegalArgumentException if the score or time is invalid
     */
    public void submit(String mapId, int score, float seconds) {
        if (score < 0 || !Float.isFinite(seconds) || seconds < 0)
            throw new IllegalArgumentException("Invalid score or time");
        int oldScore = getBestScore(mapId);
        float oldTime = getBestTime(mapId);
        if (!hasResult(mapId) || score > oldScore || (score == oldScore && seconds < oldTime)) {
            preferences.putInteger(key(mapId, "score"), score);
            preferences.putFloat(key(mapId, "time"), seconds);
            preferences.flush();
        }
    }

    /** Builds a preferences key for one result field.
     * @param mapId map content identifier
     * @param suffix result field name
     * @return namespaced preferences key
     */
    private String key(String mapId, String suffix) {
        if (mapId == null || mapId.isEmpty()) throw new IllegalArgumentException("Missing map ID");
        return "leaderboard.v1." + mapId + "." + suffix;
    }
}
