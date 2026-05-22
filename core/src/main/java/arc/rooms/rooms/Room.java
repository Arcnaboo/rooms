package arc.rooms.rooms;

import arc.rooms.GameConfig;

public class Room {
    private final int col;
    private final int row;
    private final int ring;
    private final RoomType type;
    private final RoomLayout layout;

    public Room(int col, int row, RoomType type, RoomLayout layout) {
        this.col = col;
        this.row = row;
        this.ring = ringDistance(col, row);
        this.type = type;
        this.layout = layout;
    }

    public static int ringDistance(int col, int row) {
        int max = GameConfig.GRID_SIZE - 1;
        return Math.min(Math.min(col, row), Math.min(max - col, max - row));
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    public int getRing() {
        return ring;
    }

    public RoomType getType() {
        return type;
    }

    public RoomLayout getLayout() {
        return layout;
    }

    public float getCenterX() {
        return col * GameConfig.ROOM_WIDTH + GameConfig.ROOM_WIDTH * 0.5f;
    }

    public float getCenterY() {
        return row * GameConfig.ROOM_HEIGHT + GameConfig.ROOM_HEIGHT * 0.5f;
    }

    public boolean isSafe(int collapsedRing) {
        return ring > collapsedRing;
    }

    public boolean isWarning(int collapsedRing, int warningRing) {
        return ring == warningRing;
    }

    public boolean isCollapsed(int collapsedRing) {
        return ring <= collapsedRing;
    }
}
