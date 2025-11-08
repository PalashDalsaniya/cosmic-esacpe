package ca.sfu.cmpt276.fall2025.team14.model;

import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.Valign;
import de.gurkenlabs.litiengine.entities.CollisionInfo;
import de.gurkenlabs.litiengine.entities.EntityInfo;
import de.gurkenlabs.litiengine.entities.Prop;

import static de.gurkenlabs.litiengine.Align.CENTER;

/**
 * Abstract base class for all punishment zones (hazards).
 * Follows the same design as Powerup.
 */
@EntityInfo(width = 16, height = 16)
@CollisionInfo(collisionBoxWidth = 14, collisionBoxHeight = 14, collision = true, align = CENTER, valign = Valign.MIDDLE)
public abstract class Punishment extends Prop implements IUpdateable {

    /**
     * Constructs a new Punishment object.
     * @param spriteName The sprite prefix (e.g., "prop-slime").
     */
    protected Punishment(String spriteName) {
        super(spriteName);
    }

    /** Each hazard defines its own type. */
    public abstract PunishmentType getType();

    @Override
    public void update() {
        // Hazards are passive, collision handled by GameLogic.
    }
}