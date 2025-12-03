package ca.sfu.cmpt276.fall2025.team14.screens;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.IUpdateable;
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

    //Screen name
    /** Name identifier for the win screen. */
    public final String NAME = "WIN-SCREEN";

    /**
     * Creates a win screen instance.
     */
    public WinScreen() {
        super("WIN-SCREEN");
    }

    /**
     * Initializes screen components including the logo image and
     * the initial background frame.
     */
    @Override
    protected void initializeComponents() {
        super.initializeComponents();
    }

    /**
     * Prepares the win screen by attaching update logic, fading in,
     * and binding ESC to exit the game.
     */
    @Override
    public void prepare() {
        super.prepare();
        Game.loop().attach(this);
        // Fade in
        Game.window().getRenderComponent().fadeIn(500);
        Game.loop().perform(1000, () -> Input.keyboard().onKeyReleased(KeyEvent.VK_ESCAPE, e-> System.exit(0)));
    }

    /**
     * Renders the animated background, scaled logo, and flashing
     * end-game message centered beneath the logo.
     *
     * @param g the graphics context used for drawing
     */
    @Override
    public void render(Graphics2D g) {
        // Set width and height based on current window size
        int w = (int) Game.window().getResolution().getWidth();
        int h = (int) Game.window().getResolution().getHeight();
        // Draw background
        BackgroundRenderer.renderScrollingBG(g);
        // Background overlay to darken
        OverlayRenderer.backgroundOverlay(g);
        // Draw logo
        BufferedImage logo = LogoRenderer.renderCenterLogo(g);
        // Get text placement based on logo
        int cy = logo.getHeight() / 3;
        // Calculate font size based on default of 1920x1080
        double s  = Math.min(w / 1920.0, h / 1080.0);
        float pt  = Math.max(8f, (float) (100f * s));
        // Set scaling font under logo
        String endingMessage = "Thanks for playing!";
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Resources.fonts().get("fonts/monogram-extended-italic.ttf").deriveFont(Font.ITALIC, pt));
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(endingMessage);
        int textH = fm.getAscent();
        int padY  = (int) Math.round(32 * s);
        int tx = w / 2 - textW / 2;
        int ty = cy + logo.getHeight() + padY + textH;
        // Animate text to flash
        int period = 120;        // total ticks in a cycle
        int onWindow = 90;       // ticks to stay visible
        int t = (int) (Game.loop().getTicks() % period);
        if (t < onWindow) {
            g.setColor(new Color(2, 34, 75, 255));
            g.drawString(endingMessage, tx + 2, ty + 2);
            g.setColor(Color.WHITE);
            g.drawString(endingMessage, tx, ty);
        }
    }

    /**
     * Update method required by {@link IUpdateable}.  
     * Currently unused but kept for future expansion.
     */
    @Override
    public void update() {

    }
}
