package ca.sfu.cmpt276.fall2025.team14.model;

import de.gurkenlabs.litiengine.entities.AnimationInfo;

/**
 * Instantly causes a fail when touched.
 * Automatically loaded by LITIengine when a Prop with type "laserbeam" is found.
 */
@AnimationInfo(spritePrefix = "prop-lasers")
public class LaserBeam extends Punishment {

    public LaserBeam() {
        super("prop-lasers");
    }

    @Override
    public PunishmentType getType() {
        return PunishmentType.LASER;
    }
}