package ca.sfu.cmpt276.fall2025.team14.app;

import ca.sfu.cmpt276.fall2025.team14.model.*;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.ICollisionEntity;
import de.gurkenlabs.litiengine.entities.Spawnpoint;
import de.gurkenlabs.litiengine.environment.Environment;
import de.gurkenlabs.litiengine.environment.EnvironmentListener;
import de.gurkenlabs.litiengine.graphics.Camera;
import de.gurkenlabs.litiengine.graphics.LocationLockCamera;
import de.gurkenlabs.litiengine.input.Input;
import de.gurkenlabs.litiengine.resources.Resources;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;

public final class GameLogic {

    // ----------------------- FIELDS -----------------------

    // map file name for different levels
    private static final String[] LEVELS = {"tutorial"};  // "level1", "level2", "level3"};
    private static int currentLevelIndex = 0;
    private static int remainingTime = 120; // start time in seconds
    private static long lastTimeUpdate = System.currentTimeMillis(); // timer counter
    private static int remainingCrystals = 1; // we start with 1 crystal for tutorial level

    // --- NEW FIELDS FOR POWER-UPS ---
    private static boolean isTimeStopped = false;
    private static final int TIMESTOP_DURATION = 5000; // 5 seconds
    // --- END NEW FIELDS ---

    // --- PUNISHMENT SYSTEM SETUP (FROM PREVIOUS STEP) ---
    // ---- punishment state ----
    private static boolean inSlime = false;
    private static float originalSpeed = -1f;

    private static boolean inRadiation = false;
    private static int radiationZoneDepth = 0;
    private static float timePenaltyMultiplier = 1f;

    // Route ALL time changes here so radiation can double deductions.
    public static void addTime(int deltaSeconds) {
        int effective = deltaSeconds;
        if (deltaSeconds < 0) effective = Math.round(deltaSeconds * timePenaltyMultiplier);
        remainingTime = Math.max(0, remainingTime + effective);
        if (remainingTime <= 0) {
            remainingTime = 0;
            restartLevel(); // same path as timeout
        }
    }

    public static void enterRadiationZone() { radiationZoneDepth++; recomputeTimePenaltyMultiplier(); }
    public static void exitRadiationZone()  { radiationZoneDepth = Math.max(0, radiationZoneDepth - 1); recomputeTimePenaltyMultiplier(); }
    private static void recomputeTimePenaltyMultiplier() { timePenaltyMultiplier = (radiationZoneDepth > 0) ? 2f : 1f; }
    // --- END PUNISHMENT SYSTEM SETUP ---


    // ----------------------- MAIN METHODS -----------------------

    // getters for HUD
    public static int getRemainingCrystals() {

        return remainingCrystals;
    }

    public static int getRemainingTime() {

        return remainingTime;
    }

    public static void init() {
        // Add default game logic for when a level is loaded
        Game.world().addListener(new EnvironmentListener() {
            @Override
            public void initialized(Environment environment) {
                // Initialize camera to lock onto player
                Camera camera = new LocationLockCamera(Player.instance());
                camera.setClampToMap(true);
                camera.setZoom(1, 0); // default zoom is 3
                Game.world().setCamera(camera);
            }

            @Override
            public void loaded(Environment environment) {
                // Load player and turrets from spawn points when loaded
                // Aliens are spawned with path, so no need to check
                if (environment != null) {
                    // Player
                    Spawnpoint enter = environment.getSpawnpoint("player-spawn");
                    if (enter != null) {
                        enter.spawn(Player.instance());
                    }
                    // Turret
                    Spawnpoint turrets = environment.getSpawnpoint("turret-spawn");
                    if (turrets != null) {
                        turrets.spawn(new Turret());
                    }

                    Spawnpoint crystal = environment.getSpawnpoint("crystal-spawn");
                    if (crystal != null) {
                        crystal.spawn(new Crystal());
                    }
                }
            }
        });
        // attach main update to LITI game loop
        Game.loop().attach(GameLogic::update);
    }

    private static void update() {
        // R to restart level for debugging
        Input.keyboard().onKeyPressed(KeyEvent.VK_R, e -> Game.loop().perform(1, GameLogic::restartLevel));
        // Load non null level
        if (Game.world().environment() == null) {
            loadLevel();
        }
        // Handle collisions
        handleCollisions();

        // timer countdown for every second
        long now = System.currentTimeMillis();
        if (now - lastTimeUpdate >= 1000) {
            addTime(-1); // allows radiation to double time loss
            lastTimeUpdate = now;
        }
    }

    private static void handleCollisions() {
        boolean touchingSlimeThisFrame = false;
        boolean touchingRadiationThisFrame = false;

        // Get player collision box
        Rectangle2D playerBox = Player.instance().getCollisionBox();
        if (playerBox == null) return;

        // for loop will get every collisionable entity and check it against player
        for (ICollisionEntity entity : Game.physics().getCollisionEntities()) {
            if (!playerBox.intersects(entity.getBoundingBox())) {
                continue;
            }

            // ========================
            // Hazards (Punishment zones)
            // ========================
            if (entity instanceof ca.sfu.cmpt276.fall2025.team14.model.Punishment p) {
                switch (p.getType()) {
                    case LASER -> {
                        // Touching a laser is immediate fail (same path as timeout)
                        addTime(-9999);
                    }
                    case RADIATION -> {
                        // Flag radiation for this frame; enter/exit handled after loop
                        touchingRadiationThisFrame = true;
                    }
                    case SLIME -> {
                        // Enter slime: apply slow once
                        touchingSlimeThisFrame = true;
                        if (!inSlime) {
                            inSlime = true;
                            if (originalSpeed < 0) {
                                originalSpeed = Player.instance().getVelocity().get();
                            }
                            int slowPct = (p instanceof ca.sfu.cmpt276.fall2025.team14.model.SlimeZone)
                            ? ((ca.sfu.cmpt276.fall2025.team14.model.SlimeZone) p).getSlowPercent()
                            : 40;
                            float slowed = Math.max(10f, originalSpeed * (1f - slowPct / 100f));
                            Player.instance().getVelocity().setBaseValue(slowed);
                        }
                    }
                }
            }

            // =====================================
            // Existing collisions (enemies & others)
            // =====================================
            // Restart level on any enemy collision
            if (entity instanceof Alien || entity instanceof Turret || entity instanceof Vision) {
                if (Player.instance().isInvulnerable()) {
                    // protected by recent charm use
                } else if (Player.instance().isInvisible()) {
                    // invisible to enemies
                } else if (Player.instance().hasAlienCharm()) {
                    Player.instance().useAlienCharm();
                } else {
                    restartLevel();
                }
            }

            // Door
            if (entity instanceof Door) {
                ((Door) entity).open();
            }

            // Teleporter
            if (entity instanceof Teleporter) {
                if (getRemainingCrystals() == 0) {
                    System.out.println("Level complete!");
                    // nextLevel(); // later
                }
            }

            // Crystal collection
            if (entity instanceof Crystal) {
                Game.world().environment().remove(entity);
                remainingCrystals--;
            }

            // Powerups
            if (entity instanceof Powerup) {
                Powerup powerup = (Powerup) entity;
                applyPowerUpEffect(powerup);
                Game.world().environment().remove(powerup);
            }
        }

        // ===== post-loop: handle leaving/entering zone states =====

        // Leaving slime: restore speed
        if (inSlime && !touchingSlimeThisFrame) {
            inSlime = false;
            if (originalSpeed > 0) {
                Player.instance().getVelocity().setBaseValue(originalSpeed);
            }
            originalSpeed = -1f;
        }

        // Radiation enter/exit toggles the time penalty multiplier
        if (touchingRadiationThisFrame && !inRadiation) {
            inRadiation = true;
            enterRadiationZone();
        } else if (!touchingRadiationThisFrame && inRadiation) {
            inRadiation = false;
            exitRadiationZone();
        }
    }
    // ----------- Level Handling -----------

    private static void loadLevel() {
        // Fade out
        Game.window().getRenderComponent().fadeIn(500);
        // Load environment
        Game.world().loadEnvironment(LEVELS[currentLevelIndex]);
    }

    public static void restartLevel() {
        // Stop player movement
        Player.instance().stopMovement();
        // --- NEW: Reset power-up states ---
        Player.instance().resetPowerUps();
        if (isTimeStopped) {
            // Ensure enemies are unpaused if level restarts during a timestop
            isTimeStopped = false;
            pauseEnemies(false);
        }
        // Fade in
        Game.window().getRenderComponent().fadeIn(500);
        // Reset environment
        Game.world().reset(Resources.maps().get(LEVELS[currentLevelIndex]));
        Game.world().loadEnvironment(LEVELS[currentLevelIndex]);
    }

    /**
     * Applies the effect of a collected power-up.
     * @param powerup The Powerup entity collided with.
     */
    private static void applyPowerUpEffect(Powerup powerup) {
        Player player = Player.instance();
        PowerUpType type = powerup.getType();

        if (type == null) return; // Invalid powerup from map

        // Apply player-specific effects (speed, invisibility, charm)
        player.applyPowerUp(type);

        // Apply global effects (timestop)
        if (type == PowerUpType.TIMESTOP) {
            if (!isTimeStopped) { // Prevent stacking durations
                isTimeStopped = true;
                pauseEnemies(true);

                // Set timer to unpause enemies
                Game.loop().perform(TIMESTOP_DURATION, () -> {
                    isTimeStopped = false;
                    pauseEnemies(false);
                });
            }
        }
    }

    /**
     * Pauses or unpauses all enemies in the world for the TIMESTOP power-up.
     * @param paused true to pause enemies, false to unpause.
     */
    private static void pauseEnemies(boolean paused) {
        if (Game.world().environment() == null) {
            return;
        }

        // Pause/unpause all Aliens
        for (Alien alien : Game.world().environment().getEntities(Alien.class)) {
            // Get default velocity from Alien.java's @MovementInfo annotation
            float defaultAlienVelocity = 20;
            alien.getVelocity().setBaseValue(paused ? 0 : defaultAlienVelocity);
        }

        // Pause/unpause all Turrets
        for (Turret turret : Game.world().environment().getEntities(Turret.class)) {
            // TO DO: Once turret rotation implemented
            //turret.setRotating(!paused); // setRotating(true) means it rotates
        }
    }
}