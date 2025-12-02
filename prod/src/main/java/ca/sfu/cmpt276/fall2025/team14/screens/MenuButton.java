package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.gui.ImageComponent;
import de.gurkenlabs.litiengine.resources.Resources;
import de.gurkenlabs.litiengine.util.Imaging;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A scalable animated menu button used on the main menu screen.
 * The button adjusts its size based on window resolution, updates
 * its font dynamically, and plays a hover animation with sounds.
 */
public class MenuButton extends ImageComponent implements IUpdateable {

    // REFACTORING: Extracted constants for Asset paths and Audio keys
    private static final String FONT_PATH = "fonts/monogram.ttf";
    private static final String SPRITE_NAME = "menu-button";
    private static final String AUDIO_HOVER = "menu-hover";

    // REFACTORING: Named constants for magic numbers (Design resolution & Button size)
    private static final int DESIGN_W = 1920;
    private static final int DESIGN_H = 1080;
    private static final int BTN_BASE_W = 950;
    private static final int BTN_BASE_H = 284;
    private static final float BASE_FONT_PT = 120f;

    // REFACTORING: Constant for animation speed control
    private static final int ANIM_THROTTLE = 6; 

    private int index = 0;           
    private boolean wasHovered = false;
    private int step = 0;            

    public MenuButton(double x, double y, double width, double height, String text) {
        super(x, y, width, height, text);
        this.setText(text);
        Game.loop().attach(this);
    }

    @Override
    public BufferedImage getImage() {
        double winW = Game.window().getWidth();
        double winH = Game.window().getHeight();

        // REFACTORING: Calculation now uses named constants
        int scaledW = (int) ((long) BTN_BASE_W * winW / DESIGN_W);
        int scaledH = (int) ((long) BTN_BASE_H * winH / DESIGN_H);
        
        this.setWidth(scaledW);
        this.setHeight(scaledH);

        double s = Math.min(winW / (double) DESIGN_W, winH / (double) DESIGN_H);
        float pt = Math.max(8f, (float) (BASE_FONT_PT * s));
        
        this.setFont(Resources.fonts().get(FONT_PATH).deriveFont(pt));

        int frame = this.isHovered() ? index : 0;
        BufferedImage src = Resources.spritesheets().get(SPRITE_NAME).getSprite(frame);

        return Imaging.scale(src, scaledW, scaledH);
    }

    @Override
    public void update() {
        if (this.isHovered()) {
            if (!wasHovered) {
                wasHovered = true;
                index = 1;
                step = 0;
                // REFACTORING: Used audio constant
                Game.audio().playSound(AUDIO_HOVER).setVolume(0.5f);
                return;
            }
            // REFACTORING: Used named constant for throttle
            if (++step % ANIM_THROTTLE != 0) return;
            
            // Animation loop logic
            if (index < 3) {
                index++; 
            } else if (index < 5) {
                index = 5;
            } else {
                index = 5 + ((index - 5 + 1) % 4);
            }
        } else {
            wasHovered = false;
            index = 0;
            step = 0;
        }
    }
}