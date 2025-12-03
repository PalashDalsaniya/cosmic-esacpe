package ca.sfu.cmpt276.fall2025.team14.model;

import ca.sfu.cmpt276.fall2025.team14.model.*;
import ca.sfu.cmpt276.fall2025.team14.model.entities.*;
import ca.sfu.cmpt276.fall2025.team14.model.powerups.Powerup;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Punishment;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Radiation;
import ca.sfu.cmpt276.fall2025.team14.model.punishments.Slime;
import ca.sfu.cmpt276.fall2025.team14.screens.InGameScreen;
import ca.sfu.cmpt276.fall2025.team14.model.PunishmentsManager;
import ca.sfu.cmpt276.fall2025.team14.model.PowerupsManager;
import ca.sfu.cmpt276.fall2025.team14.model.CollisionManager;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.IEntity;
import de.gurkenlabs.litiengine.entities.Spawnpoint;
import de.gurkenlabs.litiengine.environment.Environment;
import de.gurkenlabs.litiengine.environment.EnvironmentListener;
import de.gurkenlabs.litiengine.graphics.Camera;
import de.gurkenlabs.litiengine.graphics.LocationLockCamera;
import de.gurkenlabs.litiengine.input.Input;
import de.gurkenlabs.litiengine.resources.Resources;

import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * Core game logic handler for Cosmic Escape.
 * <p>
 * This class manages:
 * <ul>
 *   <li>Game state transitions (menu, in-game, pause, win)</li>
 *   <li>Level loading and restarting</li>
 *   <li>Player interactions and collisions</li>
 *   <li>Timers, power-ups, and punishments</li>
 *   <li>Enemy pausing and behavior logic</li>
 * </ul>
 *
 * All methods and fields are static, as this class acts as a global
 * controller invoked by the LITIengine game loop.
 */
public final class GameLogic {

    // ----------------------- GAME STATE -----------------------

    /**
     * All possible states the game can be in.
     */
    public enum GameState {
        LOADING,
        MENU,
        INGAME,
        PAUSE,
        WIN
    }

    /**
     * Current active game state. Defaults to the MENU state.
     */
    private static GameState STATE = GameState.MENU;

    /**
     * Whether test mode is active. When true, certain logic may be bypassed.
     */
    public static boolean TEST_MODE = false; // for tests

    // ----------------------- FIELDS -----------------------

    // --- LEVELS ---

    /**
     * List of all playable level names in order.
     */
    private static final ArrayList<String> LEVELS = new ArrayList<>();

    /**
     * The index of the currently loaded level inside {@link #LEVELS}.
     */
    private static int currentLevelIndex = 0;

    /**
     * Number of crystals remaining in the level.
     * When it reaches 0, the teleporter can be used.
     */
    private static int remainingCrystals = 1;

    // --- TIMER ---

    /**
     * Maximum allowed level time in seconds.
     */
    private static final int TIMER_MAX = 60;

    /**
     * Remaining time before the player is forced to restart.
     */
    private static int remainingTime = TIMER_MAX;

    /**
     * Timestamp of the last time update, used for 1-second countdown logic.
     */
    private static long lastTimeUpdate = System.currentTimeMillis();


    // ----------------------- MAIN METHODS -----------------------

    // ----------- Initialization -----------

    /**
     * Initializes all game logic:
     * <ul>
     *   <li>Registers level list</li>
     *   <li>Sets up environment listeners</li>
     *   <li>Attaches update loop</li>
     *   <li>Configures pause keybind</li>
     * </ul>
     */
    public static void init() {
        // Add levels
        LEVELS.add("tutorial");
        LEVELS.add("level1");
        LEVELS.add("level2");
        // Add default game logic for when a level is loaded
        Game.world().addListener(new EnvironmentListener() {
            @Override
            public void initialized(Environment environment) {
                /**
                 * Initializes the camera each time the environment starts.
                 * Locks onto the Player and clamps to map boundaries.
                 */
                Camera camera = new LocationLockCamera(Player.instance());
                camera.setClampToMap(true);
                camera.setZoom(3, 0); // default zoom is 3
                Game.world().setCamera(camera);
            }

            @Override
            public void loaded(Environment environment) {
                /**
                 * Called once the map has fully loaded.
                 * Spawns player and turrets and counts initial crystals.
                 */
                if (environment != null) {
                    // Set crystal amounts
                    remainingCrystals = Game.world().environment().getEntities(Crystal.class).size();
                    //--- Load player and turrets from spawn points when loaded ---
                    // Aliens are spawned with path, so no need to check
                    // Player
                    Spawnpoint playerSpawn = environment.getSpawnpoint("player-spawn");
                    if (playerSpawn != null) {
                        playerSpawn.spawn(Player.instance());
                    }
                    // Turret
                    for (Spawnpoint spawnpoint : environment.getSpawnpoints()) {
                        if (spawnpoint.getName().equals("turret-spawn")) {
                            Turret turret = new Turret();
                            // Rotation set in utiLITI
                            double minRot = spawnpoint.getProperties().getDoubleValue("minRotation");
                            double maxRot = spawnpoint.getProperties().getDoubleValue("maxRotation");
                            // Rotations
                            turret.setMinRotation(minRot);
                            turret.setMaxRotation(maxRot);
                            spawnpoint.spawn(turret);
                        }
                    }
                }
            }
        });

        // Attach main update to LITI game loop
        Game.loop().attach(GameLogic::update);
        // Pause with Esc key
        Input.keyboard().onKeyReleased(KeyEvent.VK_ESCAPE, e -> {
            if (STATE == GameState.PAUSE || STATE == GameState.INGAME) {
                pauseGame();
            }
        });
    }

    // ----------- Main Game Loop -----------

    /**
     * Main game update loop, attached to LITIengine.
     * <p>
     * This method:
     * <ul>
     *   <li>Runs collision handling</li>
     *   <li>Updates countdown timer</li>
     *   <li>Triggers level restarts when time expires</li>
     *   <li>Checks win condition when final level is passed</li>
     * </ul>
     */
    private static void update() {
        if (Game.world().environment() == null || STATE != GameState.INGAME) {
            return;
        }
        // Handle collisions
        CollisionManager.handleCollisions();

        // Countdown Timer
        if ((!Game.world().environment().getMap().getName().equals("tutorial")) && STATE != GameState.PAUSE) {
            // timer countdown for every second
            long now = System.currentTimeMillis();
            if (now - lastTimeUpdate >= 1000) {
                remainingTime = Math.max(remainingTime - 1, 0); // to prevent negative time
                lastTimeUpdate = now;
                if (remainingTime == 0) {
                    restartLevel();
                }
            }
        }
        // Win condition
        if (currentLevelIndex >= LEVELS.size()) {
            endGame();
        }
    }

    /**
     * Toggles between PAUSE and INGAME states.
     * <p>
     * Pausing sets time scale to zero, freezing all update-driven entities.
     * Unpausing restores time scale to normal.
     */
    private static void pauseGame() {
        if (STATE == GameState.INGAME) {
            Game.loop().setTimeScale(0);
            STATE = GameState.PAUSE;
        } else {
            Game.loop().setTimeScale(1);
            STATE = GameState.INGAME;
        }
    }

    /**
     * Handles ending the game.
     * <ul>
     *   <li>Sets WIN state</li>
     *   <li>Detaches update loop</li>
     *   <li>Fades out screen</li>
     *   <li>Plays victory sound</li>
     *   <li>Transitions to win screen</li>
     * </ul>
     */
    private static void endGame() {
        // Set game state
        STATE = GameState.WIN;
        // Detach from loop
        Game.loop().detach(GameLogic::update);
        // Fade out
        Game.window().getRenderComponent().fadeOut(1000);
        // Audio cue
        Game.audio().playSound("level-up").setVolume(0.5f);
        // Transition to game
        Game.loop().perform(1000, () -> Game.screens().display("WIN-SCREEN"));
    }

    // ----------- Level Handling -----------

    /**
     * Loads the current level:
     * <ul>
     *   <li>Sets LOADING state</li>
     *   <li>Resets player power-up state</li>
     *   <li>Handles paused enemies if TIMESTOP was active</li>
     *   <li>Fades screen</li>
     *   <li>Loads environment</li>
     *   <li>Stops player movement</li>
     *   <li>Begins INGAME state</li>
     * </ul>
     */
    public static void loadLevel() {
        STATE = GameState.LOADING;
        InGameScreen.pickNewBackground();
        // --- NEW: Reset power-up states ---
        Player.instance().resetPowerUps();
        if (PowerupsManager.isTimeStopped()) {
            // Ensure enemies are unpaused if level restarts during a timestop
            PowerupsManager.forceStopTimeStop();
        }
        // Fade in
        Game.window().getRenderComponent().fadeIn(1000);
        // Load environment
        Game.world().loadEnvironment(LEVELS.get(currentLevelIndex));
        remainingTime = TIMER_MAX;
        // Stop player movement
        Player.instance().stopMovement();
        STATE = GameState.INGAME;
    }

    /**
     * Restarts the current level:
     * <ul>
     *   <li>Plays game-over sound</li>
     *   <li>Resets the environment</li>
     *   <li>Reloads the same level</li>
     * </ul>
     */
    private static void restartLevel() {
        if (STATE != GameState.INGAME) {
            return;
        }
        Game.audio().playSound("game-over");
        Game.world().reset(Resources.maps().get(LEVELS.get(currentLevelIndex)));
        loadLevel();
    }

    /**
     * Attempts to progress to the next level.
     * Only succeeds if all crystals are collected and game is in progress.
     *
     * @return true if level progression started, false otherwise
     */
    public static boolean nextLevel() {
        if (getRemainingCrystals() != 0 || STATE != GameState.INGAME) {
            return false;
        }

        Game.loop().perform(1, () -> {
            currentLevelIndex++;
            if (currentLevelIndex >= LEVELS.size()) {
                return;
            }
            loadLevel();
            Game.audio().playSound("level-up").setVolume(0.5f);
        });

        return true;
    }

    // ----------- Getters & Setters -----------
    // HELPERS

    public static int getLevelCount() {
        return LEVELS.size();
    }

    public static int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public static void setCurrentLevelIndex(int currentLevelIndex) {
        GameLogic.currentLevelIndex = currentLevelIndex;
    }

    public static void setRemainingTime(int time) { remainingTime = time; }

    public static Environment getEnvironment() { return Game.world().environment(); }

    public static void testUpdate() {
        update();
    }

    public static int getRemainingCrystals() { return remainingCrystals; }

    public static void setRemainingCrystals(int value) { remainingCrystals = value; }

    public static void decrementCrystalCount() {
        remainingCrystals--;
    }

    public static int getRemainingTime() { return remainingTime; }

    public static GameState getState() {
        return STATE;
    }

    public static void setState(GameState state) {
        GameLogic.STATE = state;
    }

    public static void testPauseGame() {
        pauseGame();
    }

    public static void testEndGame() {
        endGame();
    }

    public static void testAddEnemy(IEntity enemy) {
        if (Game.world().environment() != null) {
            Game.world().environment().add(enemy);
        }
    }

    public static void testRestartLevel() {
        restartLevel();
    }
}