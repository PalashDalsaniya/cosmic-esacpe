package ca.sfu.cmpt276.fall2025.team14.model.punishments;

import ca.sfu.cmpt276.fall2025.team14.model.entities.Button;
import de.gurkenlabs.litiengine.entities.AnimationInfo;

/**
 * Represents a laser-based punishment hazard that disappears once its
 * associated {@link Button} is pressed. Lasers attach their button on the
 * first update tick and remove themselves from the environment when disabled.
 */
@AnimationInfo(spritePrefix = "prop-lasers")
public class Lasers extends Punishment{

    private boolean active = true; // track laser state

    /**
     * Constructs a new Lasers punishment using the "prop-lasers" spritesheet.
     */
    public Lasers() {
        super("prop-lasers");
    }

    /**
     * Returns the punishment type for lasers.
     *
     * @return {@link PunishmentType#LASER}
     */
    @Override
    public PunishmentType getPunishmentType() {
        return PunishmentType.LASER;
    }

    /**
     * Updates the laser hazard each tick.
     * On first update, attaches the corresponding button.
     * When the button is pressed, the lasers remove themselves from the environment.
     */
    @Override
    public void update() { }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
