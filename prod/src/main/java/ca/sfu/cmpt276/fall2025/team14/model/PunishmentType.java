package ca.sfu.cmpt276.fall2025.team14.model;

/**
 * Defines the types of punishments/hazards in the game.
 */
public enum PunishmentType {
    /** Slows the player while inside the zone. */
    SLIME,

    /** Doubles time deduction while inside. */
    RADIATION,

    /** Causes instant failure on touch. */
    LASER
}