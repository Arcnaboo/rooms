package arc.rooms.physics;

public final class CollisionCategory {
    public static final short GROUND = 0x0001;
    public static final short LADDER = 0x0002;
    public static final short TELEPORTER = 0x0004;
    public static final short PLAYER = 0x0008;
    public static final short ENTITY = 0x0010;

    private CollisionCategory() {}
}
