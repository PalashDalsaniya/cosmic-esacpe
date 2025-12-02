package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.graphics.ImageRenderer;
import de.gurkenlabs.litiengine.gui.screens.GameScreen;
import de.gurkenlabs.litiengine.input.Input;
import de.gurkenlabs.litiengine.resources.Resources;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

/**
 * Win screen displayed after the player completes the game.
 * Shows an animated scrolling background, the game logo,
 * and a flashing end message. Also listens for user input
 * to exit the game.
 */
public class WinScreen extends GameScreen implements IUpdateable {

    public final String NAME = "WIN-SCREEN";

    // REFACTORING: Extracted constants for Magic Numbers and Strings
    private static final String FONT_PATH = "fonts/monogram-extended-italic.ttf";
    private static final int DESIGN_W = 1920;
    private static final int DESIGN_H = 1080;
    
    // Animation/Fade Constants
    private static final int FADE_TIME = 500;
    private static final int DELAY_EXIT = 1000;
    private static final int TEXT_FLASH_PERIOD = 120;
    private static final int TEXT_FLASH_WINDOW = 90;

    private int bgIndex = 0;

    // Caches
    private int lastWBg = -1, lastHBg = -1, lastBgIndex = -1;
    private BufferedImage bgBase, bgScaled;
    private int lastWLogo = -1, lastHLogo = -1;
    private boolean lastShowTitle = true;
    private BufferedImage logoBase, logoScaled;
    private int logoScaledW, logoScaledH;

    public WinScreen() {
        super("WIN-SCREEN");
    }

    @Override
    protected void initializeComponents() {
        super.initializeComponents();
        this.logoBase = Resources.spritesheets().get("logo.png").getImage();
        this.bgBase = Resources.spritesheets().get("scrolling_bg.png").getSprite(bgIndex);
    }

    @Override
    public void prepare() {
        super.prepare();
        Game.loop().attach(this);
        // REFACTORING: Used constants for timings
        Game.window().getRenderComponent().fadeIn(FADE_TIME);
        Game.loop().perform(DELAY_EXIT, () -> Input.keyboard().onKeyReleased(KeyEvent.VK_ESCAPE, e-> System.exit(0)));
    }

    @Override
    public void render(Graphics2D g) {
        int w = (int) Game.window().getResolution().getWidth();
        int h = (int) Game.window().getResolution().getHeight();
        
        // REFACTORING: Extracted methods to reduce duplication and complexity
        renderBackground(g, w, h);
        renderLogo(g, w, h);
        renderText(g, w, h);
    }

    /**
     * REFACTORING: Extracted logic. Note: This is duplicative of MainMenuScreen logic.
     * In a larger refactor, this should move to a shared utility class.
     */
    private void renderBackground(Graphics2D g, int w, int h) {
        if (w != lastWBg || h != lastHBg || bgIndex != lastBgIndex) {
            lastWBg = w; lastHBg = h; lastBgIndex = bgIndex;
            bgBase = Resources.spritesheets().get("scrolling_bg.png").getSprite(bgIndex);
            bgScaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = bgScaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(bgBase, 0, 0, w, h, null);
            g2.dispose();
        }
        g.drawImage(bgScaled, 0, 0, null);
    }

    private void renderLogo(Graphics2D g, int w, int h) {
        if (w != lastWLogo || h != lastHLogo || lastShowTitle != true) {
            lastWLogo = w; lastHLogo = h; lastShowTitle = true;
            
            int baseLogoW = logoBase.getWidth();
            int baseLogoH = logoBase.getHeight();
            logoScaledW = (baseLogoW * w) / DESIGN_W;
            logoScaledH = (baseLogoH * h) / DESIGN_H;
            
            logoScaled = new BufferedImage(logoScaledW, logoScaledH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D lg = logoScaled.createGraphics();
            lg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            lg.drawImage(logoBase, 0, 0, logoScaledW, logoScaledH, null);
            lg.dispose();
        }
        
        int cx = w / 2 - logoScaledW / 2;
        int cy = logoScaledH / 3;
        ImageRenderer.render(g, logoScaled, cx, cy);
    }

    private void renderText(Graphics2D g, int w, int h) {
        double s = Math.min(w / (double) DESIGN_W, h / (double) DESIGN_H);
        float pt = Math.max(8f, (float) (100f * s));
        
        String endingMessage = "Thanks for playing!";
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Resources.fonts().get(FONT_PATH).deriveFont(Font.ITALIC, pt));
        
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(endingMessage);
        int textH = fm.getAscent();
        
        // REFACTORING: Magic number 32 is padding, could be constant
        int padY = (int) Math.round(32 * s);
        
        // Position relative to logo
        int cx = w / 2 - logoScaledW / 2;
        int cy = logoScaledH / 3;
        
        int tx = w / 2 - textW / 2;
        int ty = cy + logoScaledH + padY + textH;
        
        // Animation
        int t = (int) (Game.loop().getTicks() % TEXT_FLASH_PERIOD);
        if (t < TEXT_FLASH_WINDOW) {
            g.setColor(new Color(2, 34, 75, 255));
            g.drawString(endingMessage, tx + 2, ty + 2);
            g.setColor(Color.WHITE);
            g.drawString(endingMessage, tx, ty);
        }
    }

    @Override
    public void update() { }
}