package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.IntegrationTestBase;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Player;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Slime;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SlimeTest extends IntegrationTestBase {

    @BeforeEach
    public void resetPlayer() {
        Player player = Player.getInstance();
        player.resetPowerUps();
    }

    @Test
    void testSlimeConstructor() {
        Slime s = new Slime();
        assertNotNull(s);
    }

    @Test
    void testGetPunishmentType() {
        Slime s = new Slime();
        assertEquals(Punishment.PunishmentType.SLIME, s.getPunishmentType());
    }

    @Test
    void testUpdateDoesNothing() {
        Slime s = new Slime();
        assertDoesNotThrow(s::update);
    }

    // test slime collision - should slow down player
    @Test
    public void testSlimeCollision() {

        Player p = Player.instance();
        Slime slime = new Slime();

        float defaultSpeed = p.getVelocity().getBase(); // read actual default
        PunishmentsManager.TestApplyPunishment(slime);

        // player should be slowed
        assertEquals(20, p.getVelocity().getBase().intValue());;
        assertTrue(PunishmentsManager.isInSlime());
    }
}
