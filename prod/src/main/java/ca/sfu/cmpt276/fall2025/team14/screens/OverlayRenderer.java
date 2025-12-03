package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import java.awt.*;

public class OverlayRenderer {

    public static void backgroundOverlay(Graphics2D g) {
        // Get window resolution
        int width  = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        // Draw overlay
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, width, height);
    }
}
