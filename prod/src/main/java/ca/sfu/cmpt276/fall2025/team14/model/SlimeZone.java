package ca.sfu.cmpt276.fall2025.team14.model;

import de.gurkenlabs.litiengine.entities.AnimationInfo;

/**
 * Slows the player while inside the zone.
 * Automatically loaded by LITIengine when a Prop with type "slimezone" is found.
 */
@AnimationInfo(spritePrefix = "prop-slime")
public final class SlimeZone extends Punishment {
  private int slowPercent = 40; // default slow

  public SlimeZone() { super("prop-slime"); }
  public SlimeZone(int slowPercent) {
    this(); this.slowPercent = Math.max(1, Math.min(80, slowPercent));
  }

  public int getSlowPercent() { return slowPercent; }
  @Override public PunishmentType getType() { return PunishmentType.SLIME; }
}