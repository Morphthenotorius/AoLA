package AoLA.game;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TrapTest {

    @Test
    public void trapOpensAfterClosedDuration() {
        Trap trap = new Trap(0, 0, 32, 32, 10, 2f, 1f);

        assertFalse(trap.isOpen());

        trap.update(1f);
        assertFalse(trap.isOpen());

        trap.update(1f);
        assertTrue(trap.isOpen());
    }
    @Test
    public void trapStartsClosedAndCannotDamage() {
        Trap trap = new Trap(0, 0, 32, 32, 10, 2f, 1f);

        assertFalse(trap.isOpen());
        assertFalse(trap.canDamage());
    }

    @Test
    public void trapClosesAfterOpenDuration() {
        Trap trap = new Trap(0, 0, 32, 32, 10, 2f, 1f);

        trap.update(2f);
        assertTrue(trap.isOpen());

        trap.update(1f);
        assertFalse(trap.isOpen());
        assertFalse(trap.canDamage());
    }

    @Test
    public void cooldownTemporarilyPreventsDamage() {
        Trap trap = new Trap(0, 0, 32, 32, 10, 2f, 3f);

        trap.update(2f);
        assertTrue(trap.canDamage());

        trap.triggerCooldown(1f);
        assertFalse(trap.canDamage());

        trap.update(0.5f);
        assertFalse(trap.canDamage());

        trap.update(0.5f);
        assertTrue(trap.canDamage());
    }
}
