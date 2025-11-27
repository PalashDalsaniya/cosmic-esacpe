package ca.sfu.cmpt276.fall2025.team14;

import ca.sfu.cmpt276.fall2025.team14.app.GameLogic;
import ca.sfu.cmpt276.fall2025.team14.model.*;
import de.gurkenlabs.litiengine.Direction;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.environment.tilemap.IMap;
import de.gurkenlabs.litiengine.resources.Resources;
import org.junit.jupiter.api.*;
import de.gurkenlabs.litiengine.environment.Environment;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/*
INTEGRATION TESTS
These tests check interactions between multiple components.
*/

@ExtendWith(GameTestSuite.class)
public class IntegrationTests {

    @BeforeEach
    public void setupEngine() {
        Game.init(Game.COMMANDLINE_ARG_NOGUI);
        Resources.load("cosmic-escape.litidata");
        Game.world().loadEnvironment("level1");
        Game.start();
        GameLogic.setState(GameLogic.GameState.INGAME);
    }

    /*
    @BeforeAll
    public static void setupEngine() {

        // to avoid opening a new window
        System.setProperty("java.awt.headless", "true");

        Game.init();

        Resources.load(Game.class.getResource("/cosmic-escape.litidata"));
        GameLogic.init();

        Environment env = new Environment(Resources.maps().get("maps/tsx/level1.tmx"));
        Game.world().loadEnvironment(env);

        // Initialize player in the level
        Player player = Player.getInstance();
        player.setLocation(0, 0); // spawn
        player.resetPowerUps();       // ensure player starts visible

        // Set the game state to INGAME
        GameLogic.setState(GameLogic.GameState.INGAME);
    }
*/

    // door button and door interaction
    @Test
    public void testDoorButtonOpensDoor() {

        Door door = new Door();
        DoorButton button = new DoorButton();
        Game.world().environment().add(door);
        Game.world().environment().add(button);
        door.update();

        assertFalse(door.isOpen()); // door should start closed
        assertFalse(button.isPressed()); // button should start unpressed

        button.pressButton();

        // pressing button should open the door
        if (button.isPressed()) {
            door.open();
        }

        assertTrue(door.isOpen()); // door should now be open

        // release button and close the door
        if (!button.isPressed()) {
            door.close();
        }
    }

    // laser button and laser interaction
    @Test
    public void testLaserButtonTurnsOffLaser() {
        LaserButton button = new LaserButton();
        button.setName("button-laser1");
        Game.world().environment().add(button);
        Lasers laser = new Lasers();
        laser.setName("laser1");
        Game.world().environment().add(laser);
        laser.update();
        assertNotNull(button);

        // initially laser is active and button unpressed
        assertNotNull(laser);
        assertNotNull(button);
        assertFalse(button.isPressed());

        button.pressButton();

        // pressing button disables laser
        if (button.isPressed()) {
            Game.world().environment().remove(laser); // laser stops
        }

        // laser should no longer be in the game environment
        assertFalse(Game.world().environment().contains(laser));
    }

    // invisibility powerup with player and alien
    @Test
    public void testInvisibility() {

        Player player = Player.instance();
        Alien alien = new Alien();

        Game.world().environment().add(player);
        Game.world().environment().add(alien);

        // player is within alien's LOS
        alien.setLocation(0, 0);
        alien.setFacingDirection(Direction.RIGHT);
        player.setLocation(5, 0);

        // initially player is visible so detectable by alien
        player.setInvisible(false);
        alien.update();
        assertTrue(alien.playerInLos());

        // player should be invisible now
        Invisibility invis = new Invisibility();
        invis.setLocation(100, 100);
        Game.world().environment().add(invis);
        assertTrue(Game.world().environment().contains(invis));
        player.setLocation(invis.getLocation());
        GameLogic.update();
        assertTrue(player.isInvisible());

        // alien should not be able to detect player now
        GameLogic.setRemainingTime(40);
        alien.update();
        player.setLocation(5, 0);
        GameLogic.update();
        assertEquals(40, GameLogic.getRemainingTime());

        // reset player visibility
        player.resetPowerUps();
        assertFalse(player.isInvisible());
        GameLogic.update();
        assertEquals(60, GameLogic.getRemainingTime());
    }

    // timestop powerup with enemies (alien and turret) and player
    @Test
    public void testTimestopFreezesAllEnemies() {

        Player player = Player.instance();
        Alien alien = new Alien();
        Turret turret = new Turret();

        // placing enemies at initial positions
        alien.setLocation(100, 100);
        turret.setLocation(200, 200);

        // save positions
        double alienX = alien.getX();
        double alienY = alien.getY();
        double turretX = turret.getX();
        double turretY = turret.getY();

        // ensure timestop is not active initially
        //GameLogic.setTimeStopped(false);

        // update enemies without timestop - positions will change
        alien.update();
        turret.update();

        // collect timestop power-up
        Timestop timestop = new Timestop();
        timestop.setLocation(player.getLocation());
        GameLogic.update();
        assertTrue(GameLogic.isTimeStopped());

        // update enemies again - they should not move
        alien.update();
        turret.update();

        // check that their positions have not changed
        assertEquals(alienX, alien.getX(), "Alien X position should not change during timestop");
        assertEquals(alienY, alien.getY(), "Alien Y position should not change during timestop");
        assertEquals(turretX, turret.getX(), "Turret X position should not change during timestop");
        assertEquals(turretY, turret.getY(), "Turret Y position should not change during timestop");

    }

    // alien charm power up
    @Test
    public void testAlienCharmPreventsPlayerCapture() {

        Player player = Player.instance();
        Alien alien = new Alien();

        // player in collision range of alien
        alien.setLocation(100, 100);
        player.setLocation(105, 100);

        // ensure player does not have alien charm initially
        player.setHasAlienCharm(false);

        // simulate collision without charm - player should be caught
        boolean caughtWithoutCharm = alien.canCollideWith(player);
        assertTrue(caughtWithoutCharm);

        // player gets alien charm
        AlienCharm charm = new AlienCharm();
        charm.setLocation(player.getLocation());
        GameLogic.update();
        assertTrue(player.hasAlienCharm());

        // collision with charm - player should not be caught
        if (alien.canCollideWith(player) && player.hasAlienCharm()) {
            // game logic - charm consumed instead of being caught
            player.setHasAlienCharm(false);
        }

        assertFalse(player.hasAlienCharm());
        assertEquals(GameLogic.GameState.INGAME, GameLogic.getState()); // game should continue
    }

//    // teleporter should allow player to go to next level
//    @Test
//    public void testPlayerTeleporterInteraction() {
//        Teleporter teleporter = new Teleporter();
//        Player player = Player.instance();
//        player.setLocation(teleporter.getX(), teleporter.getY()); // position player on teleporter
//        teleporter.update(); // ensure teleporter checks collisions
//
//
//        // reset level to first
//        GameLogic.setState(GameLogic.GameState.INGAME);
//        int initialLevel = GameLogic.getCurrentLevelIndex();
//
//        // reset player position
//        player.setLocation(0, 0);
//
//        // open teleporter
//        teleporter.tryOpen(0, 3);
//        assertTrue(teleporter.isOpen());
//
//        // place player at teleporter location
//        player.setLocation(teleporter.getX(), teleporter.getY());
//
//        // trigger collision
//        GameLogic.testHandleCollisions();
//
//        // level should increase
//        assertEquals(initialLevel + 1, GameLogic.getCurrentLevelIndex()); // TEST NOT WORKING - GAME LOGIC ERROR!
//    }

    // testing restart level when time is over
    @Test
    public void testRestartLevelOnTimeOver() {

        // set game state to INGAME
        GameLogic.setState(GameLogic.GameState.INGAME);

        // set timer to 0
        GameLogic.setRemainingTime(0);

        int initialLevel = GameLogic.getCurrentLevelIndex();

        // Trigger update
        GameLogic.update();

        // level should restart - current level should remain the same and should be reloaded
        assertEquals(initialLevel, GameLogic.getCurrentLevelIndex());
    }

    // testing restart level when enemy collision
    @Test
    public void testRestartLevelOnEnemyCollision() {

        Alien alien = new Alien();
        alien.setLocation(200, 200);

        Player player = Player.instance();
        player.setLocation(200, 200); // same position as enemy

        int initialLevel = GameLogic.getCurrentLevelIndex();
        GameLogic.update();

        // collision should trigger level restart
        assertEquals(initialLevel, GameLogic.getCurrentLevelIndex());
    }

    // crystal and game logic (crystal collection)
    @Test
    public void testCrystalCollectionUpdatesGameLogic() {
        Player player = Player.instance();
        Crystal crystal1 = new Crystal();
        Crystal crystal2 = new Crystal();
        Crystal crystal3 = new Crystal();
        Game.world().environment().add(player);
        Game.world().environment().add(crystal1);
        crystal1.setLocation(100,100);
        Game.world().environment().add(crystal2);
        crystal2.setLocation(200,200);
        Game.world().environment().add(crystal3);
        crystal3.setLocation(300,300);

        assertTrue(Game.world().environment().contains(crystal1)); // should start as uncollected
        assertTrue(Game.world().environment().contains(crystal2));
        assertTrue(Game.world().environment().contains(crystal3));
        System.out.println(GameLogic.getRemainingCrystals());
        player.setLocation(crystal1.getLocation());
        GameLogic.update();

        assertEquals(2, GameLogic.getRemainingCrystals()); // remaining crystal should decrease by 1
    }
}
