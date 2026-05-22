package arc.rooms.rooms;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Teleporter {
    private final Rectangle bounds;
    private final int targetCol;
    private final int targetRow;
    private final Vector2 exitOffset;
    private float cooldown;

    public Teleporter(Rectangle bounds, int targetCol, int targetRow, Vector2 exitOffset) {
        this.bounds = bounds;
        this.targetCol = targetCol;
        this.targetRow = targetRow;
        this.exitOffset = exitOffset;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public int getTargetCol() {
        return targetCol;
    }

    public int getTargetRow() {
        return targetRow;
    }

    public Vector2 getExitOffset() {
        return exitOffset;
    }

    public boolean isReady() {
        return cooldown <= 0f;
    }

    public void tick(float delta) {
        if (cooldown > 0f) {
            cooldown -= delta;
        }
    }

    public void trigger() {
        cooldown = 0.6f;
    }
}
