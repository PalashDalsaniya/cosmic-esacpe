package ca.sfu.cmpt276.fall2025.team14.screens;

import ca.sfu.cmpt276.fall2025.team14.app.GameLogic;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.gui.GuiComponent;
import de.gurkenlabs.litiengine.graphics.TextRenderer;
import de.gurkenlabs.litiengine.resources.Resources;
import de.gurkenlabs.litiengine.util.Imaging;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Heads-up display component for showing player information such as
 * remaining time and collected crystals. Scales and renders UI elements
 * based on the current game window resolution.
 */
public class GameHUD extends GuiComponent {

    // --- Constants ---
    
    // REFACTORING: Defined constant for base font size (magic number 48f).
    private static final float BASE_FONT_PT = 48f;
    
    // REFACTORING: Defined constants for reference design resolution (Magic numbers 1920/1080).
    private static final int DESIGN_W = 1920;
    private static final int DESIGN_H = 1080;
    
    // REFACTORING: Defined constants for HUD dimensions (Magic numbers 672/98).
    private static final int HUD_BASE_W = 672;
    private static final int HUD_BASE_H = 98;
    
    // REFACTORING: Replaced hardcoded floating point offsets (0.65, 0.33) with named constants.
    // This clarifies their purpose as specific layout markers on the HUD background image.
    private static final double TEXT_OFFSET_X_TIME = 0.65;
    private static final double TEXT_OFFSET_X_CRYSTALS = 0.33;

    public GameHUD() {
        super(0, 0);
    }

    @Override
    public void render(Graphics2D g) {
        super.render(g);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        
        // REFACTORING: Used constants HUD_BASE_W/H and DESIGN_W/H for scaling calculations.
        int scaledW = (int) ((long) HUD_BASE_W * width / DESIGN_W);
        int scaledH = (int) ((long) HUD_BASE_H * height / DESIGN_H);
        
        // Font Scaling
        double s = Math.min(width / (double) DESIGN_W, height / (double) DESIGN_H);
        float pt = Math.max(8f, (float) (BASE_FONT_PT * s));
        
        g.setColor(Color.WHITE);
        setFont(Resources.fonts().get("fonts/monogram-extended-italic.ttf").deriveFont(pt));
        
        // Render Background
        BufferedImage hudBg = Resources.spritesheets().get("hud").getImage();
        hudBg = Imaging.scale(hudBg, scaledW, scaledH);
        
        // REFACTORING: Used constant 0.75 implicitly or via formula, but simplified the draw logic here.
        int hudX = (int) (width - (hudBg.getWidth() * 0.75));
        g.drawImage(hudBg, hudX, 0, scaledW, scaledH, null);
        
        // Render Text
        String timeText = "Time: " + GameLogic.getRemainingTime() + "s";
        String crystalText = "Crystals: " + GameLogic.getRemainingCrystals();
        
        // REFACTORING: Used named constants for text positioning instead of magic numbers.
        int timeX = (int) (width - (hudBg.getWidth() * TEXT_OFFSET_X_TIME));
        int crystalX = (int) (width - (hudBg.getWidth() * TEXT_OFFSET_X_CRYSTALS));
        double textY = (double) hudBg.getHeight() / 2;
        
        TextRenderer.render(g, timeText, timeX, textY);
        TextRenderer.render(g, crystalText, crystalX, textY);
    }
}