package ca.sfu.cmpt276.fall2025.team14.screens;

import ca.sfu.cmpt276.fall2025.team14.app.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.Radiation;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.graphics.ShapeRenderer;
import de.gurkenlabs.litiengine.gui.screens.GameScreen;
import de.gurkenlabs.litiengine.resources.Resources;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * The main gameplay screen used to render the world, background,
 * HUD components, and radiation hazard effects. Handles scaling,
 * background selection, updating game state visuals, and pause display.
 */
public class InGameScreen extends GameScreen implements IUpdateable {
    
    public final String NAME = "INGAME-SCREEN";
    
    // REFACTORING: Extracted constants to remove Magic Numbers and duplicate Strings
    private static final String FONT_PATH = "fonts/monogram-extended-italic.ttf";
    private static final int OVERLAY_ALPHA = 150;
    private static final int DESIGN_W = 1920;
    private static final int DESIGN_H = 1080;

    // Background list for random backgrounds
    private static final ArrayList<BufferedImage> backgrounds = new ArrayList<>();
    private static BufferedImage bgScaled;
    private static int chosenBgIndex = -1;
    private static int lastW = -1, lastH = -1;
    private GameHUD hud;
    
    public InGameScreen() {
        super("INGAME-SCREEN");
        Game.loop().attach(this);
        for (int i = 0; i < 5; i++) {
            var sheet = Resources.spritesheets().get("bg" + i);
            if (sheet != null) {
                backgrounds.add(sheet.getImage());
            }
        }
        if (!backgrounds.isEmpty()) {
            chosenBgIndex = Game.random().nextInt(backgrounds.size());
        }
    }
    
    @Override
    protected void initializeComponents() {
        super.initializeComponents();
        hud = new GameHUD();
        this.getComponents().add(hud);
    }
   
    @Override
    public void render(Graphics2D g) {
        int width = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        
        // REFACTORING: Extracted Method to clean up render()
        renderBackground(g, width, height);
        
        // Dark overlay
        g.setColor(new Color(0, 0, 0, OVERLAY_ALPHA));
        g.fillRect(0, 0, width, height);
        
        super.render(g);
        
        // REFACTORING: Extracted Method for Radiation logic
        renderRadiationOverlay(g, width, height);

        if (GameLogic.getState() == GameLogic.GameState.PAUSE) {
            displayPause(g);
        }
        if (GameLogic.getState() == GameLogic.GameState.WIN) {
            endGame();
        }
    }
    
    /**
     * REFACTORING: Extracted background scaling logic to reduce complexity.
     */
    private void renderBackground(Graphics2D g, int width, int height) {
        if (bgScaled == null || width != lastW || height != lastH) {
            lastW = width; lastH = height;
            if (chosenBgIndex >= 0 && chosenBgIndex < backgrounds.size()) {
                BufferedImage bg = backgrounds.get(chosenBgIndex);
                bgScaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = bgScaled.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(bg, 0, 0, width, height, null);
                g2.dispose();
            }
        }
        if (bgScaled != null) {
            g.drawImage(bgScaled, 0, 0, null);
        }
    }

    /**
     * REFACTORING: Extracted Radiation visual logic to separate logic from main view.
     */
    private void renderRadiationOverlay(Graphics2D g, int width, int height) {
        if (Radiation.isCountdownStarted()) {
            long r = Game.loop().getTicks() * 3 % 200L;
            int alpha = (int) (r <= 100 ? r : 200 - r);
            g.setColor(new Color(0, 100, 0, alpha));
            ShapeRenderer.render(g, new Rectangle2D.Double(0, 0, width, height));
        }
    }
   
    @Override
    public void update() { }
    
    private void endGame() {
        setEnabled(false);
        Game.loop().detach(this);
    }
   
    private void displayPause(Graphics2D g) {
        int width = (int) Game.window().getResolution().getWidth();
        int height = (int) Game.window().getResolution().getHeight();
        
        g.setColor(new Color(0, 0, 0, OVERLAY_ALPHA));
        g.fillRect(0, 0, width, height);
        
        double s  = Math.min(width / (double) DESIGN_W, height / (double) DESIGN_H);
        float pt  = Math.max(8f, (float) (100f * s));
        
        String pause = "Paused";
        String prompt = "Press ESC to continue";
        
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Resources.fonts().get(FONT_PATH).deriveFont(Font.ITALIC, pt));
        
        FontMetrics fm = g.getFontMetrics();
        
        int pauseTextW = fm.stringWidth(pause);
        int pauseTextH = fm.getAscent();
        int pauseX = width/2 - pauseTextW / 2;
        int pauseY = height/2;
        
        int promptTextW = fm.stringWidth(prompt);
        int promptTextH = fm.getAscent();
        int promptX = width/2 - promptTextW / 2;
        int promptY = height/2 + pauseTextH;
        
        // Blink logic
        int period = 120;
        int onWindow = 90;
        int t = (int) (Game.loop().getTicks() % period);
        
        if (t < onWindow) {
            g.setColor(new Color(2, 34, 75, 255));
            g.drawString(pause, pauseX + 2, pauseY + 2);
            g.drawString(prompt, promptX + 2, promptY + pauseTextH + 2);
            g.setColor(Color.WHITE);
            g.drawString(pause, pauseX, pauseY);
            g.drawString(prompt, promptX, promptY + promptTextH);
        }
    }
    
    public static void pickNewBackground() {
        if (!backgrounds.isEmpty()) {
            chosenBgIndex = Game.random().nextInt(backgrounds.size());
            lastW = lastH = -1;
        }
    }
}