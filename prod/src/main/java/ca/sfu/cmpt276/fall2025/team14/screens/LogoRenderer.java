package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.graphics.ImageRenderer;
import de.gurkenlabs.litiengine.resources.Resources;

import java.awt.*;
import java.awt.image.BufferedImage;

public class LogoRenderer {

    /** Cached logo scaling values. */
    private static int lastWLogo = -1, lastHLogo = -1;
    private final static BufferedImage logoBase = Resources.spritesheets().get("logo.png").getImage();
    private static BufferedImage logoScaled;
    private static int logoScaledW, logoScaledH;
    private static final int xMargin = 20;

    public static BufferedImage renderCenterLogo(Graphics2D g) {
        // Check if window was resized
        checkResizing();
        // Center logo
        int width = (int) Game.window().getResolution().getWidth();
        int cx = width / 2 - logoScaledW / 2;
        int cy = logoScaledH / 3;
        // Draw centered logo
        ImageRenderer.render(g, logoScaled, cx, cy);
        return logoScaled;
    }

    public static BufferedImage renderMenuLogo(Graphics2D g) {
        // Check if window was resized
        checkResizing();
        // Draw menu logo
        ImageRenderer.render(g, logoScaled, xMargin, 0);
        return logoScaled;
    }

    private static void checkResizing() {
        // Get window resolution
        int width = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        // Check if window size has changed and resize
        if (width != lastWLogo || height != lastHLogo ) {
            lastWLogo = width; lastHLogo = height;
            rescaleLogo(width, height);
        }
    }

    // Rescale logo helper
    private static void rescaleLogo(int w, int h) {
        int baseW = logoBase.getWidth();
        int baseH = logoBase.getHeight();
        logoScaledW = (baseW * w) / 1920;
        logoScaledH = (baseH * h) / 1080;
        logoScaled = new BufferedImage(logoScaledW, logoScaledH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = logoScaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(logoBase, 0, 0, logoScaledW, logoScaledH, null);
        g2.dispose();
    }
}
