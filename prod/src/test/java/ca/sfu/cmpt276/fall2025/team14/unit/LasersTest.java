package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.IntegrationTestBase;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Button;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.LaserButton;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Lasers;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LasersTest extends IntegrationTestBase {

    // laser intial state
    @Test
    public void testLaserInitialState() {

        // create a button instance to attach to laser
        Button button = new LaserButton();

        // create the laser and assign the button
        Lasers laser = new Lasers();
        laser.setButton(button); // ensure button is not null

        assertNotNull(laser.getButton());
    }

    // laser collision - should restart level
    @Test
    public void testLaserCollision() {
        Lasers laser = new Lasers();

        // apply punishment
        PunishmentsManager.TestApplyPunishment(laser);

        GameLogic.testRestartLevel();
    }
}
