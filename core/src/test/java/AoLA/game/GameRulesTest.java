package AoLA.game;

import AoLA.game.rules.GameRules;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameRulesTest {

    @Test
    public void doorStartsLockedWithoutKey() {
        GameRules rules = new GameRules();

        assertEquals(0, rules.getCollectedKeyCount());
        assertFalse(rules.isDoorUnlocked(1));
    }

    @Test
    public void collectingKeyUnlocksMatchingDoor() {
        GameRules rules = new GameRules();

        boolean collected = rules.collectKey(1);

        assertTrue(collected);
        assertEquals(1, rules.getCollectedKeyCount());
        assertTrue(rules.isDoorUnlocked(1));
    }

    @Test
    public void differentKeyDoesNotUnlockDoor() {
        GameRules rules = new GameRules();

        rules.collectKey(2);

        assertFalse(rules.isDoorUnlocked(1));
    }
}
