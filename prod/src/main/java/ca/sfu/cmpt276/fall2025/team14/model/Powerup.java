package ca.sfu.cmpt276.fall2025.team14.model;

import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.Valign;
import de.gurkenlabs.litiengine.entities.CollisionInfo;
import de.gurkenlabs.litiengine.entities.EntityInfo;
import de.gurkenlabs.litiengine.entities.Prop;

import static de.gurkenlabs.litiengine.Align.CENTER;

/**
 * Base class for all collectible power-up items in the game.
 *
 * <p>This class handles:
 * <ul>
 *   <li>Standardized collision and sizing information via annotations</li>
 *   <li>Sprite and asset validation during construction</li>
 *   <li>Type identification through {@link #getType()}</li>
 *   <li>Optional shared behaviour for subclasses via {@link #onSpawn()}</li>
 * </ul>
 *
 * <p>How subclasses are loaded:
 * <ul>
 *   <li>LITIengine auto-instantiates subclasses based on the “type” property in Tiled</li>
 *   <li>Each subclass must implement {@link #getType()}</li>
 *   <li>Collision and power-up application are handled by GameLogic</li>
 * </ul>
 *
 * <p>The update loop remains intentionally empty because power-ups do not require
 * per-frame logic; they are static entities.
 *
 * @see PowerUpType
 */
@EntityInfo(width = Powerup.ENTITY_SIZE, height = Powerup.ENTITY_SIZE)
@CollisionInfo(
        collisionBoxWidth = Powerup.COLLISION_SIZE,
        collisionBoxHeight = Powerup.COLLISION_SIZE,
        collision = true,
        align = CENTER,
        valign = Valign.MIDDLE
)
public abstract class Powerup extends Prop implements IUpdateable {

    /** Base size for all power-up entities. */
    protected static final int ENTITY_SIZE = 16;

    /** Collision box dimension for all power-ups. */
    protected static final int COLLISION_SIZE = 14;

    /**
     * Constructs a new Powerup with the given sprite name.
     *
     * @param spriteName Name of the sprite (e.g., "prop-jetpack").
     *                   This must match a spritesheet registered with LITIengine.
     */
    public Powerup(String spriteName) {
        super(validateSpriteName(spriteName));
        onSpawn();
    }

    /**
     * Validates that the provided sprite name is not null or empty.
     * Logs a warning and prevents silent runtime failures from missing assets.
     */
    private static String validateSpriteName(String name) {
        if (name == null || name.isBlank()) {
            System.err.println("WARNING: Powerup created with an invalid sprite name.");
            return "";
        }
        return name;
    }

    /**
     * Hook method for subclasses to run logic immediately upon spawning.
     * Subclasses may override this to trigger sounds, animations, or
     * initialization behaviour.
     */
    protected void onSpawn() {
        // Default implementation does nothing.
    }

    /**
     * Identifies the specific type of this power-up.
     * Must be implemented by all subclasses.
     *
     * @return The {@link PowerUpType} representing this power-up.
     */
    public abstract PowerUpType getType();

    /**
     * Power-ups are static and do not require update logic.
     * GameLogic handles collision and pickup effects.
     */
    @Override
    public void update() {
        // No update logic needed.
    }
}
