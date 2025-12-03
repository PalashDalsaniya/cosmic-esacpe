package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.resources.Resources;
import java.awt.*;
import java.awt.image.BufferedImage;

public class BackgroundRenderer {

    //----- SCROLLING BG STATE -----
    /** Index of the currently displayed scrolling background frame. */
    private static int bgIndex = 0;
    /** Cached previously used screen dimensions for background scaling. */
    private static int lastWidthBg = -1, lastHeightBg = -1, lastBgIndex = -1;
    /** Base and scaled versions of the background. */
    private static BufferedImage bgBase, bgScaled;

    //----- STATIC BG STATE -----
    private static int lastWidthStatic = -1, lastHeightStatic = -1;
    private static BufferedImage lastStaticSrc = null;
    private static int lastStaticW = -1, lastStaticH = -1;
    private static BufferedImage staticScaled = null;

    /** Draw a scrolling background. Re-scales when window changes. */
    public static void renderScrollingBG(Graphics2D g) {
        // Get window resolution
        int width  = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        // Check if window has been rescaled and redraw
        if (width != lastWidthBg || height != lastHeightBg || bgIndex != lastBgIndex) {
            lastWidthBg = width; lastHeightBg = height; lastBgIndex = bgIndex;
            bgBase = Resources.spritesheets().get("scrolling_bg.png").getSprite(bgIndex);
            bgScaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = bgScaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(bgBase, 0, 0, width, height, null);
            g2.dispose();
        }
        // Draw bg
        g.drawImage(bgScaled, 0, 0, null);
        // Increment frame
        if (Game.loop().getTicks() % 4 == 0) {
            bgIndex = (bgIndex + 1) % 320;
        }
    }

    /** Draw a static background. Re-scales when window or source image changes. */
    public static void renderStaticBG(Graphics2D g, BufferedImage bg) {
        if (bg == null) return;
        // Get window resolution
        int width  = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        // Check if window has been rescaled or new background has been chosen
        boolean windowChanged = (width != lastWidthStatic) || (height != lastHeightStatic);
        boolean sourceChanged = (bg != lastStaticSrc) || (bg.getWidth() != lastStaticW) || (bg.getHeight() != lastStaticH);
        if (windowChanged || sourceChanged || staticScaled == null) {
            lastWidthStatic = width; lastHeightStatic = height;
            lastStaticSrc = bg; lastStaticW = bg.getWidth(); lastStaticH = bg.getHeight();
            staticScaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = staticScaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(bg, 0, 0, width, height, null);
            g2.dispose();
        }
        // Draw bg
        g.drawImage(staticScaled, 0, 0, null);
    }
}
