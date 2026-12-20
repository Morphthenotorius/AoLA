package AoLA.game;

import AoLA.game.entities.components.StaminaComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StaminaComponentTest {

    @Test
    public void sprintingDrainsStamina() {
        StaminaComponent stamina =
            new StaminaComponent(100f, 20f, 10f, 2f);

        stamina.update(1f, true, true);

        assertEquals(80f, stamina.getStamina(), 0.001f);
    }

    @Test
    public void restingRestoresStamina() {
        StaminaComponent stamina =
            new StaminaComponent(100f, 20f, 10f, 2f);

        stamina.update(1f, true, true);
        stamina.update(1f, false, false);

        assertEquals(90f, stamina.getStamina(), 0.001f);
    }

    @Test
    public void regenerationDoesNotExceedMaximum() {
        StaminaComponent stamina =
            new StaminaComponent(100f, 20f, 10f, 2f);

        stamina.update(1f, true, true);
        stamina.update(5f, false, false);

        assertEquals(100f, stamina.getStamina(), 0.001f);
    }
}
