package arc.rooms.physics;

import arc.rooms.GameConfig;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Custom platformer movement — not full rigid-body simulation. */
public class PlatformerController {
    private final Vector2 velocity = new Vector2();
    private boolean onGround;
    private boolean onLadder;
    private boolean facingRight = true;

    public void update(
        Rectangle bounds,
        PhysicsWorld physics,
        float delta,
        float moveX,
        boolean jumpPressed,
        float ladderInput
    ) {
        PhysicsWorld.LadderInfo ladderInfo = physics.ladderAt(bounds);
        onLadder = ladderInfo.onLadder;
        onGround = physics.isOnGround(bounds, 0.12f);

        if (moveX != 0f) {
            facingRight = moveX > 0f;
        }

        if (onLadder) {
            velocity.x = moveX * GameConfig.LADDER_SPEED;
            velocity.y = ladderInput * GameConfig.LADDER_SPEED;
            if (jumpPressed) {
                onLadder = false;
                velocity.y = GameConfig.JUMP_VELOCITY * 0.85f;
            }
        } else {
            float targetVx = moveX * GameConfig.MOVE_SPEED;
            float accel = onGround ? GameConfig.GROUND_FRICTION : GameConfig.GROUND_FRICTION * GameConfig.AIR_CONTROL;
            velocity.x = approach(velocity.x, targetVx, accel * delta);

            if (onGround && jumpPressed) {
                velocity.y = GameConfig.JUMP_VELOCITY;
                onGround = false;
            } else if (!onGround) {
                velocity.y += GameConfig.GRAVITY * delta;
                velocity.y = Math.max(velocity.y, GameConfig.MAX_FALL_SPEED);
            } else if (velocity.y < 0f) {
                velocity.y = 0f;
            }
        }

        float dx = velocity.x * delta;
        if (dx != 0f && physics.resolveHorizontal(bounds, dx)) {
            velocity.x = 0f;
            dx = 0f;
        }
        bounds.x += dx;

        float dy = velocity.y * delta;
        dy = physics.resolveVertical(bounds, dy);
        if (dy == 0f && velocity.y != 0f) {
            velocity.y = 0f;
            onGround = velocity.y <= 0f;
        }
        bounds.y += dy;

        onGround = physics.isOnGround(bounds, 0.12f);
        if (onGround && velocity.y < 0f) {
            velocity.y = 0f;
        }
    }

    public void knockback(float impulseX, float impulseY) {
        velocity.set(impulseX, impulseY);
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isOnLadder() {
        return onLadder;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    private static float approach(float current, float target, float maxDelta) {
        if (current < target) {
            return Math.min(current + maxDelta, target);
        }
        return Math.max(current - maxDelta, target);
    }
}
