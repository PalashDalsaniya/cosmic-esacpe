package ca.sfu.cmpt276.fall2025.team14.model;

import ca.sfu.cmpt276.fall2025.team14.model.entities.*;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.IEntity;
import ca.sfu.cmpt276.fall2025.team14.model.PowerupsManager;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;
import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;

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
        // for loop will get every entity and check it against player
        for (IEntity entity : Game.world().environment().getEntities()) {
            boolean isColliding = isCollidingWithPlayer(entity);
            // Enemies
            if (entity instanceof Enemy) {
                if (( (Enemy) entity).playerInLos() || isColliding) {
                    if (!isPlayerProtected()) {
                        GameLogic.testRestartLevel();
                    }
                    continue;
                }
                continue;
            }
            // All other entities
            if (isColliding) {
                collisionHelper(entity);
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
        // Button
        if (entity instanceof Button) {
            if (!((Button) entity).isPressed()) {
                ((Button) entity).pressButton();
                Game.audio().playSound("button").setVolume(0.5f);
            }
        }
        // Teleporter (only activated when all crystals collected)
        if (entity instanceof Teleporter) {
            // teleporter will open only if player collides and all crystals are collected
            if (GameLogic.getRemainingCrystals() == 0 && GameLogic.getState() == GameLogic.GameState.INGAME) {
                Game.loop().perform(1, () -> {
                    int nextLevel = GameLogic.getCurrentLevelIndex() + 1;
                    GameLogic.setCurrentLevelIndex(nextLevel);
                    if (GameLogic.getCurrentLevelIndex() >= GameLogic.getLevelCount()) {
                        return;
                    }
                    GameLogic.loadLevel();
                    Game.audio().playSound("level-up").setVolume(0.5f);
                });
            }
        }
        // Crystals
        if (entity instanceof Crystal) {
            Game.audio().playSound("crystal-pickup").setVolume(0.5f);
            Game.world().environment().remove(entity);
            GameLogic.setRemainingCrystals(
                    Game.world().environment().getEntities(Crystal.class).size()
            );
        }
        // Powerups
        if (entity instanceof Powerup) {
            PowerupsManager.applyPowerUpEffect((Powerup)  entity);
            // Remove the powerup from the world after it's collected
            Game.world().environment().remove(entity);
        }
        // Punishments
        if (entity instanceof Punishment) {
            PunishmentsManager.applyPunishmentEffect((Punishment) entity);
        }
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

    public static void testHandleCollisions() { handleCollisions(); }
}