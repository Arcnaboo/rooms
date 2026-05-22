package arc.rooms;

/** Global tuning constants for the MVP prototype. */
public final class GameConfig {
    public static final int GRID_SIZE = 7;
    public static final float ROOM_WIDTH = 42f;
    public static final float ROOM_HEIGHT = 28f;

    public static final float PLAYER_WIDTH = 0.9f;
    public static final float PLAYER_HEIGHT = 1.75f;
    public static final float MOVE_SPEED = 9f;
    public static final float LADDER_SPEED = 5f;
    public static final float JUMP_VELOCITY = 13.5f;
    public static final float GRAVITY = -38f;
    public static final float MAX_FALL_SPEED = -22f;
    public static final float GROUND_FRICTION = 18f;
    public static final float AIR_CONTROL = 0.65f;

    public static final float FIRE_RATE = 0.22f;
    public static final float WEAPON_RANGE = 28f;
    public static final int WEAPON_DAMAGE = 18;
    public static final float MAX_HEALTH = 100f;

    public static final float COLLAPSE_INTERVAL = 14f;
    public static final float COLLAPSE_WARNING = 2.5f;
    public static final float COLLAPSE_DAMAGE_PER_SEC = 200f;

    public static final int BOT_COUNT = 5;
    public static final float BOT_VIEW_RANGE = 18f;
    public static final float BOT_FIRE_RATE = 0.55f;
    public static final float BOT_AIM_ERROR = 0.35f;
    public static final float BOT_REACTION_DELAY = 0.4f;
    public static final float BOT_JUMP_FAIL_CHANCE = 0.12f;

    public static final float CAMERA_SMOOTH = 6f;
    public static final float CAMERA_MOUSE_INFLUENCE = 2.5f;
    public static final float VIEW_WIDTH = 26f;
    public static final float VIEW_HEIGHT = 16f;

    private GameConfig() {}
}
