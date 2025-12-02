package ca.sfu.cmpt276.fall2025.team14.model;

import ca.sfu.cmpt276.fall2025.team14.model.CollisionManager;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Alien;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Player;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Turret;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup.PowerUpType;
import de.gurkenlabs.litiengine.Game;

public class PowerupsManager {

    /**
     * Whether the TIMESTOP power-up is currently active.
     */
    private static boolean isTimeStopped = false;

    /**
     * Duration of the TIMESTOP power-up in milliseconds.
     */
    private static final int TIMESTOP_DURATION = 5000; // 5 seconds

    /**
     * The increased movement speed when the Jetpack power-up is active.
     */
    private static final float JETPACK_VELOCITY = Player.getPlayerDefaultVelocity() * 1.5f; // 1.5x speed boost

    /**
     * Duration for the Jetpack power-up in milliseconds.
     */
    private static final int JETPACK_DURATION = 5000; // 5 seconds

    /**
     * Duration for the Invisibility power-up in milliseconds.
     */
    private static final int INVISIBILITY_DURATION = 5000; // 5 seconds

    /**
     * Duration for the temporary invulnerability after using Alien Charm in milliseconds.
     */
    private static final int CHARM_INVULNERABILITY_DURATION = 2000;

    /**
     * Applies the gameplay effect of a collected power-up.
     * <p>
     * Handles:
     * <ul>
     *   <li>TIMESTOP — freezes all enemies temporarily</li>
     *   <li>JETPACK — boosts player speed temporarily</li>
     *   <li>INVISIBILITY — player cannot be seen by enemies</li>
     *   <li>ALIEN_CHARM — single-use protection against alien detection</li>
     * </ul>
     *
     * @param powerup the power-up entity picked up by the player
     */
    public static void applyPowerUpEffect(Powerup powerup) {
        if (Game.world().environment() == null) {
            return;
        }
        // Get powerup type
        PowerUpType type = powerup.getType();
        if (type == null) return; // Invalid powerup from map
        // Play audio cue
        Game.audio().playSound("powerup-pickup").setVolume(0.5f);
        // Apply effects
        Player p = Player.instance();
        switch (type) {
            case TIMESTOP -> {
                if (!isTimeStopped) { // Prevent stacking durations
                    isTimeStopped = true;
                    pauseEnemies(true);

                    // Set timer to unpause enemies
                    Game.loop().perform(TIMESTOP_DURATION, () -> {
                        isTimeStopped = false;
                        pauseEnemies(false);
                    });
                }
            }
            case JETPACK -> {
                // Apply speed boost
                p.getVelocity().setBaseValue(JETPACK_VELOCITY);
                // Set a timer to remove the speed boost after the duration
                Game.loop().perform(JETPACK_DURATION, () -> {
                    // Check if another jetpack was picked up in the meantime.
                    // Only reset to default if the current velocity is still the jetpack velocity.
                    if (p.getVelocity().get() == JETPACK_VELOCITY) {
                        p.getVelocity().setBaseValue(Player.getPlayerDefaultVelocity());
                    }
                });
            }
            case INVISIBILITY -> {
                // Make player invisible
                p.setInvisible(true);
                // Set a timer to become visible again
                Game.loop().perform(INVISIBILITY_DURATION, () -> p.setInvisible(false));
            }
            case ALIEN_CHARM -> p.setHasAlienCharm(true);
        }
    }

    /**
     * Pauses or unpauses all relevant enemies.
     * <p>
     * Used during the TIMESTOP power-up. This method:
     * <ul>
     *   <li>Freezes/unfreezes alien animations</li>
     *   <li>Stops/starts alien movement</li>
     *   <li>Freezes/unfreezes turret rotation speed</li>
     * </ul>
     *
     * @param paused true to pause all enemies, false to resume them
     */
    private static void pauseEnemies(boolean paused) {
        if (Game.world().environment() == null) {
            return;
        }
        // Pause/unpause all Aliens
        for (Alien alien : Game.world().environment().getEntities(Alien.class)) {
            // Pause animation
            if (paused) alien.animations().getCurrent().pause();
            else alien.animations().getCurrent().unpause();
            // Stop movement
            alien.setTurnOnMove(!paused);
            alien.getVelocity().setBaseValue(paused ? 0 : Alien.getDefaultVelocity());
        }

        // Pause/unpause all Turrets
        for (Turret turret : Game.world().environment().getEntities(Turret.class)) {
            // Animations and movement handled in class
            turret.setDegPerSec(paused ? 0: Turret.getDefaultDegPerSec());
        }
    }

    // Helpers

    public static void testPauseEnemies(boolean paused) {
        pauseEnemies(paused);
    }

    public static void TestApplyPowerup(Powerup pu) {

        applyPowerUpEffect(pu);
    }

    public static int getCharmInvulnerabilityDuration() {
        return CHARM_INVULNERABILITY_DURATION;
    }

    public static boolean isTimeStopped() {
        return isTimeStopped;
    }

    public static void setTimeStopped(boolean value) {
        isTimeStopped = value;
    }

    public static void forceStopTimeStop() {
        isTimeStopped = false;
        pauseEnemies(false);
    }
}