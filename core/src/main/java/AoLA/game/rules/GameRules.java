package AoLA.game.rules;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Tracks collected key IDs and the matching unlocked doors. */
public class GameRules {
    /** Creates an empty set of collected keys. */
    public GameRules() { }
    private final Set<Integer> collectedKeyIds = new HashSet<>();

    /** Records a key.
     * @param keyId identifier of the key
     * @return true only when the key is newly collected
     */
    public boolean collectKey(int keyId) {
        return collectedKeyIds.add(keyId);
    }

    /** Checks whether the key for a door has been collected.
     * @param keyId identifier of the matching key
     * @return true when the key has been collected
     */
    public boolean isDoorUnlocked(int keyId) {
        return collectedKeyIds.contains(keyId);
    }
    /** Returns an unmodifiable view of collected key IDs.
     * @return collected key IDs
     */
    public Set<Integer> getCollectedKeyIds() {
        return Collections.unmodifiableSet(collectedKeyIds);
    }

    /** Returns the number of distinct keys collected.
     * @return collected key count
     */
    public int getCollectedKeyCount() {
        return collectedKeyIds.size();
    }
}
