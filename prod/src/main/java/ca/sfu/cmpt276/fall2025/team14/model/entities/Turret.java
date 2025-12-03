package ca.sfu.cmpt276.fall2025.team14.model.entities;

import ca.sfu.cmpt276.fall2025.team14.utils.VisionAttacher;
import de.gurkenlabs.litiengine.Direction;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.Valign;
import de.gurkenlabs.litiengine.entities.CollisionInfo;
import de.gurkenlabs.litiengine.entities.EntityInfo;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import static de.gurkenlabs.litiengine.Align.CENTER;

/**
 * The {@code Turret} class represents a stationary enemy in the game that can rotate
 * within a limited angle range and detect players using its {@link Vision} component.
 * <p>
 * This class extends Creature and implements IUpdateable, allowing
 * it to perform continuous updates at every tick of the game.
 * </p>
 *
 * <p>
 * The turret can rotate back and forth between a minimum and maximum angle.
 * If the player is caught, a collision with the {@link Player} occurs and the game restarts.
 * </p>
 *
 */

@EntityInfo(width = 16, height = 16)
@CollisionInfo(collisionBoxWidth = 12, collisionBoxHeight =12, collision = true, align = CENTER, valign = Valign.MIDDLE)
public class Turret extends Enemy {

    /**
     * The vision area attached to the turret.
     */
    private final Vision vision;
    // Rotation config (UP-based degrees)
    private final double DEFAULT_DEG_PER_SEC = 30;
    private double degPerSec = DEFAULT_DEG_PER_SEC;
    private double minRotation = 1;
    private double maxRotation = 360;
    private boolean clockwise = true;
    private Direction lastDir = Direction.UP;
    private final double HYSTERESIS_DEG = 12.0;

    // Runtime state
    private double currentDegree = minRotation;

    // LOS rays
    private final double EDGE_OFFSET_DEG = 14.0;
    private final double LOS_LENGTH = 10.0 + 32.0;
    private Line2D.Double losCenterRay = new Line2D.Double();
    private Line2D.Double losLeftRay = new Line2D.Double();
    private Line2D.Double losRightRay = new Line2D.Double();

    /**
     * Constructs a new {@code Turret} and attaches a vision to it.
     */
    public Turret() {
        super("turret");
        // Attach vision
        vision = new Vision();
        VisionAttacher.attach(this, vision);
    }

    @Override
    public void update() {
        // Frame-rate independent sweep on a linear axis
        final double dt = Game.loop().getDeltaTime() / 1000.0;
        double step = degPerSec * dt * (clockwise ? +1.0 : -1.0);
        double nextAngle = currentDegree + step;
        if (nextAngle > maxRotation) {
            double overshoot = nextAngle - maxRotation;
            nextAngle = maxRotation - overshoot;
            clockwise = false;
        }
        if (nextAngle < minRotation) {
            double overshoot = minRotation - nextAngle;
            nextAngle = minRotation + overshoot;
            clockwise = true;
        }
        currentDegree = nextAngle;
        // Sync vision sprite to current rotation
        VisionAttacher.syncTurretVision(this, vision, currentDegree);
        // Calculate base degree rotation for rays
        final Point2D center = this.getCenter();
        final double theta = Math.toRadians(currentDegree - 90.0);
        final double directionX = Math.cos(theta), directionY = Math.sin(theta);
        final double edgeOffsetRad = Math.toRadians(EDGE_OFFSET_DEG);
        // center ray
        final double centerStartX = center.getX(), centerStartY = center.getY();
        double centerEndX = centerStartX + directionX * LOS_LENGTH, centerEndY = centerStartY + directionY * LOS_LENGTH;
        losCenterRay.setLine(centerStartX, centerStartY, centerEndX, centerEndY);
        // left edge (+14°)
        double leftDirX = Math.cos(theta + edgeOffsetRad), leftDirY = Math.sin(theta + edgeOffsetRad);
        double leftEndX = centerStartX + leftDirX * LOS_LENGTH, leftEndY = centerStartY + leftDirY * LOS_LENGTH;
        losLeftRay.setLine(centerStartX, centerStartY, leftEndX, leftEndY);
        // right edge (-14°)
        double rightDirX = Math.cos(theta - edgeOffsetRad), rightDirY = Math.sin(theta - edgeOffsetRad);
        double rightEndX = centerStartX + rightDirX * LOS_LENGTH, rightEndY = centerStartY + rightDirY * LOS_LENGTH;
        losRightRay.setLine(centerStartX, centerStartY, rightEndX, rightEndY);
        // Set sprite rotation based on degree
        setDirection();
    }

    private void setDirection() {
        // Normalize degrees
        double normalizedDeg = currentDegree;
        while (normalizedDeg < 0) normalizedDeg += 360.0;
        while (normalizedDeg >= 360.0) normalizedDeg -= 360.0;
        // Quadrants
        final double h = HYSTERESIS_DEG;
        final double U_R = 45.0, R_D = 135.0, D_L = 225.0, L_U = 315.0;
        // Get direction
        Direction next = lastDir;
        final boolean inRIGHT = (normalizedDeg >= U_R + h && normalizedDeg < R_D - h);
        final boolean inDOWN = (normalizedDeg >= R_D + h && normalizedDeg < D_L - h);
        final boolean inLEFT = (normalizedDeg >= D_L + h && normalizedDeg < L_U - h);
        final boolean inUP = (normalizedDeg >= L_U + h || normalizedDeg <= U_R - h);
        switch (lastDir) {
            case UP -> next = inRIGHT ? Direction.RIGHT : inLEFT ? Direction.LEFT : Direction.UP;
            case RIGHT -> next = inDOWN ? Direction.DOWN : inUP ? Direction.UP : Direction.RIGHT;
            case DOWN -> next = inLEFT ? Direction.LEFT : inRIGHT ? Direction.RIGHT : Direction.DOWN;
            case LEFT -> next = inUP ? Direction.UP : inDOWN ? Direction.DOWN : Direction.LEFT;
        }
        // Set direction
        if (next != lastDir) {
            setFacingDirection(next);
            lastDir = next;
        }
    }

    public void pause() {
        setDegPerSec(0);
    }

    public void unpause() {
        setDegPerSec(getDefaultDegPerSec());
    }

    @Override
    public boolean playerInLos() {
        Rectangle2D playerCB = Player.instance().getCollisionBox();
        return losCenterRay.intersects(playerCB) || losLeftRay.intersects(playerCB) || losRightRay.intersects(playerCB);
    }

    public double getDefaultDegPerSec() {
        return DEFAULT_DEG_PER_SEC;
    }

    public Vision getVision() {
        return vision;
    }

    public Line2D.Double getLosCenter() {
        return losCenterRay;
    }

    public double getDegPerSec() {
        return degPerSec;
    }

    public void setDegPerSec(double degPerSec) {
        this.degPerSec = degPerSec;
    }

    public double getMinRotation() {
        return minRotation;
    }

    public void setMinRotation(double minRotation) {
        this.minRotation = minRotation;
    }

    public double getMaxRotation() {
        return maxRotation;
    }

    public void setMaxRotation(double maxRotation) {
        this.maxRotation = maxRotation;
    }

    public double getCurrentDegree() {
        return currentDegree;
    }

    public void setCurrentDegree(double currentDegree) {
        this.currentDegree = currentDegree;
    }
}
