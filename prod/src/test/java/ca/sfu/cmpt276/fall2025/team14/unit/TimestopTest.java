package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.IntegrationTestBase;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Player;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Timestop;
import ca.sfu.cmpt276.fall2025.team14.model.PowerupsManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled
public class TimestopTest extends IntegrationTestBase {

    @BeforeEach
    public void resetPlayer() {
        Player player = Player.getInstance();
        player.resetPowerUps();
    }

    // test timestop power up
    @Test
    public void testTimestop() {
        // timestop should not be active initially
        assertFalse(PowerupsManager.isTimeStopped());

        Timestop timestop = new Timestop();
        PowerupsManager.TestApplyPowerup(timestop);

        // should be active
        assertTrue(PowerupsManager.isTimeStopped());

        // deactivate
        PowerupsManager.setTimeStopped(false);
        assertFalse(PowerupsManager.isTimeStopped());
    }
}
