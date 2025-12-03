package ca.sfu.cmpt276.fall2025.team14.utils;

import ca.sfu.cmpt276.fall2025.team14.model.entities.Button;
import ca.sfu.cmpt276.fall2025.team14.model.entities.Door;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Lasers;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.Prop;

/**
 * Listener class responsible for pressing a {@link Button} and activating a {@link Prop}
 * based on its configured name in utiLITI.
 */
public class ButtonListener {

    /**
     * Presses the associated {@link Button}.
     * @param button the button to be pushed
     */
    public static void pressButton(Button button) {
        button.pressButton();
        Prop p = getEntity(button);
        switch (p) {
            case null -> {
                return;
            }
            case Door door -> door.open();
            case Lasers laser -> Game.world().environment().remove(laser);
            default -> {
            }
        }
    }

    /**
     * Helper method for finding and returning the entity associated with the provided {@link Button}.
     *
     * @param button the button for which the corresponding entity should be retrieved
     * @return the associated entity
     */
    private static Prop getEntity(Button button) {
        String btnName = button.getName();
        String[] splitName = btnName.split("-");
        String entityName = splitName[1];
        return Game.world().environment().getProp(entityName);
    }
}