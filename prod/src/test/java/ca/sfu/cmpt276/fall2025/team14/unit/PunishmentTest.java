package ca.sfu.cmpt276.fall2025.team14.unit;

import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Radiation;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Slime;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Lasers;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PunishmentTest {

    @Test
    public void testPunishmentEffects() {

        // slime
        Punishment slime = new Slime();
        PunishmentsManager.TestApplyPunishment(slime);
        assertTrue(PunishmentsManager.isInSlime());

        // lasers
        Punishment laser = new Lasers();
        PunishmentsManager.TestApplyPunishment(laser); // will call restartLevel safely

        // radiation
        Punishment radiation = new Radiation();
        PunishmentsManager.TestApplyPunishment(radiation);
    }
}
