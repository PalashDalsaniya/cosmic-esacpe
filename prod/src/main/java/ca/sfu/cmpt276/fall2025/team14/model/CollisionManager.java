package ca.sfu.cmpt276.fall2025.team14.model;

import ca.sfu.cmpt276.fall2025.team14.model.entities.*;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import ca.sfu.cmpt276.fall2025.team14.utils.ButtonListener;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.IEntity;

public  class CollisionManager {

    /**
     * Central collision management function.
     * <p>
     * Loops through all entities in the environment and:
     * <ul>
     *   <li>Checks if they intersect with the player</li>
     *   <li>Handles enemy LOS (line-of-sight) detection</li>
     *   <li>Delegates collision responses to helper methods</li>
     * </ul>
     */
    public static void handleCollisions() {
        if (Game.world().environment() == null) {
            return;
        }

        // check enemies
        for (Enemy enemy : Game.world().environment().getEntities(Enemy.class)) {
            boolean isColliding = isCollidingWithPlayer(enemy);
            if (enemy.playerInLos() || isColliding) {
                if (!isPlayerProtected()) {
                    GameLogic.testRestartLevel();
                    return; // player died so no need to check other collisions
                }
            }
        }

        // check buttons
        for (Button button : Game.world().environment().getEntities(Button.class)) {
            if (isCollidingWithPlayer(button)) {
                buttonCollision(button);
            }
        }

        // check teleporter
        for (Teleporter teleporter : Game.world().environment().getEntities(Teleporter.class)) {
            if (isCollidingWithPlayer(teleporter)) {
                teleporterCollision(teleporter);
            }
        }

        // check crystals
        for (Crystal crystal : Game.world().environment().getEntities(Crystal.class)) {
            if (isCollidingWithPlayer(crystal)) {
                crystalCollision(crystal);
            }
        }

        // check powerups
        for (Powerup powerup : Game.world().environment().getEntities(Powerup.class)) {
            if (isCollidingWithPlayer(powerup)) {
                powerupCollision(powerup);
            }
        }

        // check punishments
        for (Punishment punishment : Game.world().environment().getEntities(Punishment.class)) {
            if (isCollidingWithPlayer(punishment)) {
                punishmentCollision(punishment);
            }
        }
    }

    /**
     * Resolves specific interactions when the player collides with an entity.
     * Handles:
     * <ul>
     *   <li>Button presses</li>
     *   <li>Teleporter activation</li>
     *   <li>Crystal pickups</li>
     *   <li>Power-up pickups</li>
     *   <li>Punishment effects</li>
     * </ul>
     *
     * @param entity the entity colliding with the player
     */
    private static void collisionHelper(IEntity entity) {
        if (entity instanceof Button) {
            buttonCollision((Button) entity);
        } else if (entity instanceof Teleporter) {
            teleporterCollision((Teleporter) entity);
        } else if (entity instanceof Crystal) {
            crystalCollision((Crystal) entity);
        } else if (entity instanceof Powerup) {
            powerupCollision((Powerup) entity);
        } else if (entity instanceof Punishment) {
            punishmentCollision((Punishment) entity);
        }
    }

    // button
    private static void buttonCollision(Button button) {
        if (!button.isPressed()) {
            ButtonListener.pressButton(button);
            Game.audio().playSound("button").setVolume(0.5f);
        }
    }

    // teleporter
    private static void teleporterCollision(Teleporter teleporter) {
       GameLogic.nextLevel();
    }

    // crystal
    private static void crystalCollision(Crystal crystal) {
        Game.audio().playSound("crystal-pickup").setVolume(0.5f);
        Game.world().environment().remove(crystal);
        GameLogic.setRemainingCrystals(
                Game.world().environment().getEntities(Crystal.class).size()
        );
    }

    // powerups
    private static void powerupCollision(Powerup powerup) {
        PowerupsManager.applyPowerUpEffect(powerup);
        // Remove the powerup from the world after it's collected
        Game.world().environment().remove(powerup);
    }

    // punishments
    private static void punishmentCollision(Punishment punishment) {
        PunishmentsManager.applyPunishmentEffect(punishment);
    }

    /**
     * Determines whether the player avoids enemy collision effects due to:
     * <ul>
     *   <li>Invisibility</li>
     *   <li>Invulnerability</li>
     *   <li>Alien Charm (consumed on use)</li>
     * </ul>
     *
     * @return true if protected, false otherwise
     */
    private static boolean isPlayerProtected() {
        Player p = Player.instance();
        if (p.isInvulnerable()) return true;
        if (p.isInvisible())    return true;
        if (p.hasAlienCharm()) {
            p.setHasAlienCharm(false);
            // Apply brief invulnerability to prevent immediate double-kill
            p.setInvulnerable(true);
            Game.loop().perform(PowerupsManager.getCharmInvulnerabilityDuration(), () -> p.setInvulnerable(false));
            return true;
        }
        return false;
    }

    /**
     * Returns whether the given entity’s bounding box intersects the player.
     *
     * @param entity any world entity
     * @return true if colliding, false otherwise
     */
    public static boolean isCollidingWithPlayer(IEntity entity) {
        return Player.instance().getCollisionBox().intersects(entity.getBoundingBox());
    }

    // Helpers

    public static boolean testIsPlayerProtected() {
        return isPlayerProtected();
    }

    public static void testCollisionHelper(IEntity entity) {
        collisionHelper(entity);
    }
}