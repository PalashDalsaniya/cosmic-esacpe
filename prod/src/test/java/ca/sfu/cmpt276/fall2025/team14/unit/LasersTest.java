package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.IntegrationTestBase;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Button;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.LaserButton;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Lasers;
import ca.sfu.cmpt276.fall2025.team14.utils.ButtonListener;
import de.gurkenlabs.litiengine.Game;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.*;

public class LasersTest extends IntegrationTestBase {

    // laser intial state
    @Test
    public void testLaserInitialState() {

        // create a button instance to attach to laser
        Button button = new LaserButton();
        button.setName("button-laser1");

        // create the laser
        Lasers laser = new Lasers();
        laser.setName("laser1");

        // Add to the environment and press button to remove it
        Game.world().environment().add(laser);
        ButtonListener.pressButton(button);
        GameLogic.testUpdate();

        // Pressing button should remove laser
        assertFalse(Game.world().environment().contains(laser));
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
