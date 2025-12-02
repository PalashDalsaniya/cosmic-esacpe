package ca.sfu.cmpt276.fall2025.team14.screens;

import ca.sfu.cmpt276.fall2025.team14.app.GameLogic;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.IUpdateable;
import de.gurkenlabs.litiengine.graphics.ImageRenderer;
import de.gurkenlabs.litiengine.gui.screens.GameScreen;
import de.gurkenlabs.litiengine.input.Input;
import de.gurkenlabs.litiengine.resources.Resources;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Main menu screen containing the title screen, transition animation,
 * scrolling background, logo, and interactive buttons for starting
 * the game or exiting. Handles transitions between the title prompt
 * and the visible Play/Exit menu.
 */
public class MainMenuScreen extends GameScreen implements IUpdateable {

    // REFACTORING: Replaced hardcoded string literal "MAIN-MENU" with a constant.
    public static final String NAME = "MAIN-MENU";

    // REFACTORING: Replaced magic numbers for screen dimensions with named constants.
    private static final int DESIGN_W = 1920;
    private static final int DESIGN_H = 1080;
    
    // REFACTORING: Replaced magic number 320 (background frames) with a constant.
    private static final int BG_FRAME_COUNT = 320;
    
    // REFACTORING: Extracted string literals for audio keys to prevent typos and ease updates.
    private static final String AUDIO_MENU_SELECTION = "menu-selection";
    private static final String AUDIO_MENU_MUSIC = "menu-music";
    private static final String AUDIO_INGAME_MUSIC = "ingame-music";
    
    // REFACTORING: Defined constants for animation timings instead of using raw numbers in logic.
    private static final int FADE_IN_TIME = 500;
    private static final int FADE_OUT_TIME = 1500;
    private static final float FLASH_UP_MS = 100f;
    private static final float FLASH_DOWN_MS = 250f;
    private static final int TEXT_FLASH_PERIOD = 120;
    private static final int TEXT_FLASH_VISIBLE = 90;

    // --- State ---
    private int bgIndex = 0;
    private MenuButton playButton;
    private MenuButton exitButton;

    // --- Caches ---
    // REFACTORING: These variables were previously scattered or "Data Clumps". Kept here but logic is now encapsulated.
    private int lastWBg = -1, lastHBg = -1, lastBgIndex = -1;
    private BufferedImage bgBase, bgScaled;
    
    private int lastWLogo = -1, lastHLogo = -1;
    private BufferedImage logoBase, logoScaled;
    private int logoScaledW, logoScaledH, xMargin;

    // --- Transition State ---
    private boolean showTitle = true;
    private boolean transitioning = false;
    private float transMs = 0f;

    public MainMenuScreen() {
        super(NAME);
    }

    @Override
    protected void initializeComponents() {
        super.initializeComponents();
        this.playButton = new MenuButton(0, 0, 0, 0, "Play");
        this.exitButton = new MenuButton(0, 0, 0, 0, "Exit");
        this.getComponents().add(playButton);
        this.getComponents().add(exitButton);
        this.logoBase = Resources.spritesheets().get("logo.png").getImage();
    }

    @Override
    public void prepare() {
        super.prepare();
        Game.loop().attach(this);
        
        // REFACTORING: Used extracted audio constants.
        this.getComponents().forEach(c ->
                c.onClicked(e -> Game.audio().playSound(AUDIO_MENU_SELECTION).setVolume(0.2f)));
        
        playButton.onClicked(e -> startGame());
        exitButton.onClicked(e -> System.exit(0));
        
        // Reset State
        playButton.setVisible(false);
        exitButton.setVisible(false);
        showTitle = true;
        transitioning = false;
        
        Input.keyboard().onKeyReleased(e -> startTitleToMenuTransition());
        Input.mouse().onClicked(e -> startTitleToMenuTransition());
        
        Game.audio().playMusic(AUDIO_MENU_MUSIC).setVolume(0.4f);
        Game.window().getRenderComponent().fadeIn(FADE_IN_TIME);
    }

    /**
     * REFACTORING: The original render method was too long (High Complexity).
     * It has been broken down into helper methods `renderBackground` and `renderFlashTransition`.
     */
    @Override
    public void render(Graphics2D g) {
        super.render(g);
        int w = (int) Game.window().getResolution().getWidth();
        int h = (int) Game.window().getResolution().getHeight();

        renderBackground(g, w, h);

        if (showTitle) {
            showTitle(g, w, h);
        } else {
            showMenu(g, w, h);
        }

        renderFlashTransition(g, w, h);
    }

    /**
     * REFACTORING: Extracted Method. Separates background scaling/drawing from the main render flow.
     */
    private void renderBackground(Graphics2D g, int w, int h) {
        // Re-scale if resolution or frame changed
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
        
        // Overlay
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, w, h);
    }

    /**
     * REFACTORING: Extracted Method. Isolates the white flash effect logic.
     */
    private void renderFlashTransition(Graphics2D g, int w, int h) {
        if (!transitioning) return;

        float a;
        if (transMs <= FLASH_UP_MS) {
            a = transMs / FLASH_UP_MS;
        } else {
            float t = (transMs - FLASH_UP_MS) / FLASH_DOWN_MS;
            a = Math.max(0f, 1f - t);
        }
        int alpha = Math.min(255, Math.max(0, (int) (a * 255)));
        g.setColor(new Color(255, 255, 255, alpha));
        g.fillRect(0, 0, w, h);
    }

    @Override
    public void update() {
        if (Game.loop().getTicks() % 4 == 0) {
            bgIndex = (bgIndex + 1) % BG_FRAME_COUNT;
        }
        if (transitioning) {
            transMs += Game.loop().getDeltaTime();
            // Switch state halfway through flash
            if (showTitle && transMs >= FLASH_UP_MS) {
                Game.audio().playSound(AUDIO_MENU_SELECTION).setVolume(0.1f);
                showTitle = false;
                playButton.setVisible(true);
                exitButton.setVisible(true);
            }
            if (transMs >= FLASH_UP_MS + FLASH_DOWN_MS) {
                transitioning = false;
                transMs = 0f;
            }
        }
    }

    @Override
    public void suspend() {
        super.suspend();
        Game.loop().detach(this);
    }

    private void startGame() {
        setEnabled(false);
        Game.window().getRenderComponent().fadeOut(FADE_OUT_TIME);
        Game.audio().fadeMusic(FADE_OUT_TIME);
        
        Game.loop().perform(FADE_OUT_TIME, () -> {
            Game.window().getRenderComponent().fadeIn(FADE_OUT_TIME);
            Game.screens().display("INGAME-SCREEN");
            GameLogic.setState(GameLogic.GameState.INGAME);
            GameLogic.loadLevel();
            Game.audio().playMusic(AUDIO_INGAME_MUSIC).setVolume(0.4f);
        });
    }

    private void startTitleToMenuTransition() {
        if (transitioning || !showTitle) return;
        transitioning = true;
        transMs = 0f;
    }

    /**
     * REFACTORING: Extracted Method. 
     * The logic to check `if (w != lastWLogo ...)` and rescale the logo was duplicated 
     * in both `showTitle` and `showMenu`. It is now centralized here (Code Duplication removal).
     */
    private void updateLogoCache(int w, int h) {
        if (w != lastWLogo || h != lastHLogo) {
            lastWLogo = w;
            lastHLogo = h;
            
            int baseLogoW = logoBase.getWidth();
            int baseLogoH = logoBase.getHeight();
            
            logoScaledW = (baseLogoW * w) / DESIGN_W;
            logoScaledH = (baseLogoH * h) / DESIGN_H;
            xMargin = (20 * w) / DESIGN_W;

            logoScaled = new BufferedImage(logoScaledW, logoScaledH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D lg = logoScaled.createGraphics();
            lg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            lg.drawImage(logoBase, 0, 0, logoScaledW, logoScaledH, null);
            lg.dispose();
        }
    }

    private void showTitle(Graphics2D g, int w, int h) {
        playButton.setVisible(false);
        exitButton.setVisible(false);

        // REFACTORING: Call to the new helper method instead of duplicate code block.
        updateLogoCache(w, h);

        int cx = w / 2 - logoScaledW / 2;
        int cy = logoScaledH / 3;
        ImageRenderer.render(g, logoScaled, cx, cy);

        // Text rendering
        double s = Math.min(w / (double) DESIGN_W, h / (double) DESIGN_H);
        float pt = Math.max(8f, (float) (100f * s));
        
        String startText = "Press any key to continue";
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Resources.fonts().get("fonts/monogram-extended-italic.ttf").deriveFont(Font.ITALIC, pt));
        
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(startText);
        int textH = fm.getAscent();
        int padY = (int) Math.round(32 * s);
        int tx = w / 2 - textW / 2;
        int ty = cy + logoScaledH + padY + textH;

        // Flash Logic
        // REFACTORING: Used constants for magic numbers 120 and 90.
        int t = (int) (Game.loop().getTicks() % TEXT_FLASH_PERIOD);
        if (t < TEXT_FLASH_VISIBLE) {
            g.setColor(new Color(2, 34, 75, 255)); // Shadow
            g.drawString(startText, tx + 2, ty + 2);
            g.setColor(Color.WHITE);
            g.drawString(startText, tx, ty);
        }
    }

    private void showMenu(Graphics2D g, int w, int h) {
        // REFACTORING: Call to the new helper method instead of duplicate code block.
        updateLogoCache(w, h);

        // Draw Menu logo (Left aligned)
        ImageRenderer.render(g, logoScaled, xMargin, 0);

        playButton.setVisible(true);
        exitButton.setVisible(true);
        playButton.setLocation(xMargin, logoScaledH);
        exitButton.setLocation(xMargin, logoScaledH + exitButton.getHeight());
        playButton.render(g);
        exitButton.render(g);
    }
}