package arc.rooms.combat;

import arc.rooms.GameConfig;
import arc.rooms.entity.Entity;
import arc.rooms.physics.PhysicsWorld;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Weapon {
    private float cooldown;

    public boolean tryFire(float originX, float originY, Vector2 aim, float accuracy, Array<Entity> targets, Entity shooter, PhysicsWorld physics) {
        if (cooldown > 0f) return false;
        cooldown = shooter.isPlayer() ? GameConfig.FIRE_RATE : GameConfig.BOT_FIRE_RATE;

        float angle = aim.angleRad();
        float spread = (1f - accuracy) * ((float) Math.random() * 0.6f - 0.3f);
        angle += spread;

        float dirX = (float) Math.cos(angle);
        float dirY = (float) Math.sin(angle);
        float endX = originX + dirX * GameConfig.WEAPON_RANGE;
        float endY = originY + dirY * GameConfig.WEAPON_RANGE;

        Entity hit = null;
        float closestEntityT = Float.MAX_VALUE;
        for (Entity target : targets) {
            if (target == shooter || !target.isAlive()) continue;
            float t = rayEntityHit(originX, originY, endX, endY, target);
            if (t >= 0f && t < closestEntityT) {
                closestEntityT = t;
                hit = target;
            }
        }

        float wallT = physics.raycastFraction(originX, originY, endX, endY);
        if (wallT >= 0f && (hit == null || wallT < closestEntityT)) {
            return true;
        }

        if (hit != null) {
            hit.damage(GameConfig.WEAPON_DAMAGE);
        }
        return true;
    }

    private static float rayEntityHit(float x1, float y1, float x2, float y2, Entity entity) {
        float ex = entity.getCenterX();
        float ey = entity.getCenterY();
        float r = Math.max(entity.getWidth(), entity.getHeight()) * 0.45f;
        return rayCircle(x1, y1, x2, y2, ex, ey, r);
    }

    private static float rayCircle(float x1, float y1, float x2, float y2, float cx, float cy, float radius) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float fx = x1 - cx;
        float fy = y1 - cy;
        float a = dx * dx + dy * dy;
        if (a < 0.0001f) return -1f;
        float b = 2f * (fx * dx + fy * dy);
        float c = fx * fx + fy * fy - radius * radius;
        float disc = b * b - 4f * a * c;
        if (disc < 0f) return -1f;
        disc = (float) Math.sqrt(disc);
        float t1 = (-b - disc) / (2f * a);
        float t2 = (-b + disc) / (2f * a);
        if (t1 >= 0f && t1 <= 1f) return t1;
        if (t2 >= 0f && t2 <= 1f) return t2;
        return -1f;
    }

    public void update(float delta) {
        if (cooldown > 0f) cooldown -= delta;
    }

    public boolean isReady() {
        return cooldown <= 0f;
    }
}
