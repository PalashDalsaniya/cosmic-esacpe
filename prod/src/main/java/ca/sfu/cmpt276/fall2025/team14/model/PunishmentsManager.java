package ca.sfu.cmpt276.fall2025.team14.model;

import ca.sfu.cmpt276.fall2025.team14.model.CollisionManager;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Player;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.*;
import de.gurkenlabs.litiengine.entities.IEntity;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment.PunishmentType;
import de.gurkenlabs.litiengine.Game;

public class PunishmentsManager {

    /**
     * Whether the player is currently inside slime (slowed).
     */
    private static boolean inSlime = false;

    /**
     * Applies the effects of various punishment zones (Slime, Radiation, Laser).
     * <p>
     * Slime:
     * <ul><li>Slows the player until they exit slime tiles</li></ul>
     * Radiation:
     * <ul><li>Starts a countdown that kills the player if fully exposed</li></ul>
     * Laser:
     * <ul><li>Instantly restarts the level</li></ul>
     *
     * @param punishment the punishment entity the player has collided with
     */
    public static void applyPunishmentEffect(Punishment punishment) {
        if (Game.world().environment() == null) {
            return;
        }
        // Get punishment type
        PunishmentType type = punishment.getPunishmentType();
        if (type == null) return;
        // Apply punishment
        switch (type) {
            case SLIME -> {
                inSlime = true;
                Player.instance().getVelocity().setBaseValue(inSlime ? 20 : Player.getPlayerDefaultVelocity());
                Game.loop().perform(500, () -> {
                    boolean stillInSlime = Game.world().environment().getEntities(Slime.class)
                            .stream()
                            .anyMatch(slime -> CollisionManager.isCollidingWithPlayer(slime));

                    if (!stillInSlime) {
                        inSlime = false;
                        Player.instance().getVelocity().setBaseValue(Player.getPlayerDefaultVelocity());
                    }
                });
            }
            case RADIATION ->  {
                if (!Radiation.isCountdownStarted()) {
                    Radiation.startCountdown();
                }
                if (Radiation.getCountdownTimer() <= 0) {
                    GameLogic.testRestartLevel();
                }
                Game.loop().perform(500, () -> {
                    boolean stillInRadiation = Game.world().environment().getEntities(Radiation.class)
                            .stream()
                            .anyMatch(radiation -> CollisionManager.isCollidingWithPlayer(radiation));

                    if (!stillInRadiation) {
                        Radiation.stopCountdown();
                    }
                });
            }
            case LASER -> GameLogic.testRestartLevel();
        }
    }

    // Helpers

    public static void TestApplyPunishment(Punishment p) {
        applyPunishmentEffect(p);
    }

    public static boolean isInSlime() {
        return inSlime;
    }

    public static void setInSlime(boolean value) {
        inSlime = value;
    }
}