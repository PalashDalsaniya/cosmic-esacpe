package ca.sfu.cmpt276.fall2025.team14.model.powerups;

import ca.sfu.cmpt276.fall2025.team14.model.GameLogic;
import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.Valign;
import de.gurkenlabs.litiengine.entities.CollisionInfo;
import de.gurkenlabs.litiengine.entities.EntityInfo;
import de.gurkenlabs.litiengine.entities.Prop;
import static de.gurkenlabs.litiengine.Align.CENTER;

/**
 * This is the abstract base class for all power-up items in the game.
 * It provides the common collision setup and requires subclasses to specify
 * their {@link PowerUpType}.
 * Subclasses (e.g., {@link Jetpack}) will be loaded automatically by LITIengine
 * based on the "type" property set in the Tiled map editor.
 */
@EntityInfo(width = 16, height = 16)
@CollisionInfo(collisionBoxWidth = 14, collisionBoxHeight = 14, collision = true, align = CENTER, valign = Valign.MIDDLE)
public abstract class Powerup extends Prop implements IUpdateable {

    /**
     * Defines the different types of power-ups available in the game.
     * This enum is used to identify power-ups and apply their specific effects.
     */
    public enum PowerUpType {
        /**
         * Increases the player's movement speed for a short duration.
         */
        JETPACK,

        /**
         * Makes the player invisible to enemies for a short duration.
         */
        INVISIBILITY,

        /**
         * Temporarily stops all enemies (Aliens and Turrets) from moving.
         */
        TIMESTOP,

        /**
         * A one-time use item that saves the player from being caught by an enemy.
         */
        ALIEN_CHARM
    }

    /**
     * Constructs a new Powerup.
     *
     * @param spriteName The sprite prefix (e.g., "prop-jetpack") for this prop.
     */
    public Powerup(String spriteName) {
        super(spriteName);
    }

    /**
     * Gets the specific type of this power-up.
     * Subclasses must implement this to identify themselves.
     *
     * @return The {@link PowerUpType} of this instance.
     */
    public abstract PowerUpType getType();

    /**
     * The main update loop for the power-up.
     * This is intentionally left empty, as power-ups are static items
     * and all collision logic is handled by {@link GameLogic}.
     */
    @Override
    public void update() {
        // Power-ups themselves don't need update logic,
        // GameLogic will handle collision and effects.
    }
}