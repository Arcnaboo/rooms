package arc.rooms.entity;

import arc.rooms.GameConfig;
import arc.rooms.combat.Health;
import arc.rooms.combat.Weapon;
import arc.rooms.physics.PlatformerController;
import arc.rooms.physics.PhysicsWorld;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomWorld;
import arc.rooms.rooms.Teleporter;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {
    protected final Rectangle bounds;
    protected final PlatformerController controller;
    protected final Health health;
    protected final Weapon weapon;
    protected final Vector2 aim = new Vector2(1f, 0f);
    protected boolean player;

    protected Entity(float x, float y) {
        bounds = new Rectangle(x, y, GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
        controller = new PlatformerController();
        health = new Health();
        weapon = new Weapon();
    }

    public void updateMovement(PhysicsWorld physics, float delta, float moveX, boolean jump, float ladderInput) {
        if (!isAlive()) return;
        controller.update(bounds, physics, delta, moveX, jump, ladderInput);
        tickTeleporters(physics, delta);
    }

    public void tickTeleporters(PhysicsWorld physics, float delta) {
        for (Teleporter other : physics.getTeleporters()) {
            other.tick(delta);
        }
        Teleporter tp = physics.teleporterAt(bounds);
        if (tp != null && tp.isReady()) {
            bounds.setPosition(tp.getExitOffset());
            tp.trigger();
        }
    }

    public void applyCollapseDamage(float delta, Room room, boolean deadly) {
        if (!isAlive() || !deadly) return;
        health.damage(GameConfig.COLLAPSE_DAMAGE_PER_SEC * delta);
    }

    public Room currentRoom(RoomWorld world) {
        int col = (int) (getCenterX() / GameConfig.ROOM_WIDTH);
        int row = (int) (getCenterY() / GameConfig.ROOM_HEIGHT);
        col = Math.min(Math.max(col, 0), GameConfig.GRID_SIZE - 1);
        row = Math.min(Math.max(row, 0), GameConfig.GRID_SIZE - 1);
        return world.get(col, row);
    }

    public boolean tryShoot(ArrayLike targets, PhysicsWorld physics) {
        if (!isAlive() || !weapon.isReady()) return false;
        float ox = getCenterX();
        float oy = getCenterY() + bounds.height * 0.15f;
        return weapon.tryFire(ox, oy, aim, getAccuracy(), targets.getEntities(), this, physics);
    }

    protected float getAccuracy() {
        return 1f;
    }

    public void damage(float amount) {
        health.damage(amount);
    }

    public void kill() {
        health.kill();
    }

    public boolean isAlive() {
        return !health.isDead();
    }

    public float getCenterX() {
        return bounds.x + bounds.width * 0.5f;
    }

    public float getCenterY() {
        return bounds.y + bounds.height * 0.5f;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public PlatformerController getController() {
        return controller;
    }

    public Health getHealth() {
        return health;
    }

    public Vector2 getAim() {
        return aim;
    }

    public void setAim(Vector2 direction) {
        if (direction.len2() > 0.0001f) {
            aim.set(direction).nor();
        }
    }

    public float getWidth() {
        return bounds.width;
    }

    public float getHeight() {
        return bounds.height;
    }

    public boolean isPlayer() {
        return player;
    }

    public void setPlayer(boolean player) {
        this.player = player;
    }

    public void updateWeapon(float delta) {
        weapon.update(delta);
    }

    public Weapon getWeapon() {
        return weapon;
    }

    /** Small indirection so Weapon does not depend on game-specific entity list type. */
    public interface ArrayLike {
        com.badlogic.gdx.utils.Array<Entity> getEntities();
    }
}
