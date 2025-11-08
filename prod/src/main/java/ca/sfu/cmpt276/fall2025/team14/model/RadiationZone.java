package ca.sfu.cmpt276.fall2025.team14.model;

import de.gurkenlabs.litiengine.entities.AnimationInfo;

/**
 * Doubles time loss while the player is inside.
 * Automatically loaded by LITIengine when a Prop with type "radiationzone" is found.
 */
@AnimationInfo(spritePrefix = "prop-radiation")
public class RadiationZone extends Punishment {

    public RadiationZone() {
        super("prop-radiation");
    }

    @Override
    public PunishmentType getType() {
        return PunishmentType.RADIATION;
    }
}