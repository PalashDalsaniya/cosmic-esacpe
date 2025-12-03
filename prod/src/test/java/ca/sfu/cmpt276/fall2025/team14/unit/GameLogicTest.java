package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.IntegrationTestBase;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Button;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Crystal;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Teleporter;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Jetpack;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.LaserButton;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import ca.sfu.cmpt276.fall2025.team14.model.CollisionManager;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Slime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class GameLogicTest extends IntegrationTestBase {

    @Test
    public void testCollisionHelper() {

        // button
        Button button = new LaserButton();
        button.setName("button-laser1");
        CollisionManager.testCollisionHelper(button); // first press
        CollisionManager.testCollisionHelper(button); // already pressed branch

        // crystal
        Crystal crystal = new Crystal();
        CollisionManager.testCollisionHelper(crystal);

        // powerup
        Powerup jetpack = new Jetpack();
        CollisionManager.testCollisionHelper(jetpack);

        // powerup with null type
        Powerup unknownPowerup = new Powerup("unknown") {
            @Override
            public PowerUpType getType() { return null; }
        };
        CollisionManager.testCollisionHelper(unknownPowerup); // should safely do nothing

        // punishment
        Punishment slime = new Slime();
        CollisionManager.testCollisionHelper(slime);

        // teleporter
        Teleporter t = new Teleporter();
        t.tryOpen(1, 1); // still has remaining crystals, should not open
        CollisionManager.testCollisionHelper(t);

        // teleporter open
        Teleporter t2 = new Teleporter();
        t2.tryOpen(0, 1); // conditions met, should open
        CollisionManager.testCollisionHelper(t2);
    }

    @Test
    public void testCollisionHelperDoesNotThrow() {

        assertDoesNotThrow(() -> {
            LaserButton button = new LaserButton();
            button.setName("button-laser1");
            CollisionManager.testCollisionHelper(button);
            CollisionManager.testCollisionHelper(new Crystal());
            CollisionManager.testCollisionHelper(new Jetpack());
            CollisionManager.testCollisionHelper(new Slime());
            CollisionManager.testCollisionHelper(new Teleporter());
        });
    }
}
