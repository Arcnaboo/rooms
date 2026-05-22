package arc.rooms.rooms;

import arc.rooms.GameConfig;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class RoomWorld {
    private final Room[][] grid;
    private final Array<Room> rooms = new Array<>();
    private final Random random;

    public RoomWorld(long seed) {
        random = new Random(seed);
        grid = new Room[GameConfig.GRID_SIZE][GameConfig.GRID_SIZE];
        build();
    }

    private void build() {
        int size = GameConfig.GRID_SIZE;
        for (int col = 0; col < size; col++) {
            for (int row = 0; row < size; row++) {
                RoomType type = pickType(col, row);
                boolean left = col > 0;
                boolean right = col < size - 1;
                boolean bottom = row > 0;
                boolean top = row < size - 1;
                RoomLayout layout = RoomLayout.generate(col, row, type, left, right, bottom, top);
                Room room = new Room(col, row, type, layout);
                grid[col][row] = room;
                rooms.add(room);
            }
        }
    }

    private RoomType pickType(int col, int row) {
        int ring = Room.ringDistance(col, row);
        int hash = (col * 17 + row * 31) % 4;
        if (ring == 0) {
            return RoomType.ARENA;
        }
        switch (hash) {
            case 0:
                return RoomType.VERTICAL;
            case 1:
                return RoomType.LADDER_HEAVY;
            case 2:
                return RoomType.NARROW;
            default:
                return RoomType.ARENA;
        }
    }

    public Room get(int col, int row) {
        if (col < 0 || row < 0 || col >= GameConfig.GRID_SIZE || row >= GameConfig.GRID_SIZE) {
            return null;
        }
        return grid[col][row];
    }

    public Room getCenterRoom() {
        int mid = GameConfig.GRID_SIZE / 2;
        return grid[mid][mid];
    }

    public Array<Room> getRooms() {
        return rooms;
    }

    public Array<Room> getSpawnRooms() {
        Array<Room> spawns = new Array<>();
        for (Room room : rooms) {
            if (room.getRing() == 0) {
                spawns.add(room);
            }
        }
        return spawns;
    }

    public Room randomSpawnRoom() {
        Array<Room> spawns = getSpawnRooms();
        return spawns.get(random.nextInt(spawns.size));
    }

    public Room safestRoomAfterCollapse(int collapsedRing) {
        Room best = getCenterRoom();
        int bestRing = Integer.MIN_VALUE;
        for (Room room : rooms) {
            if (room.getRing() > collapsedRing && room.getRing() >= bestRing) {
                if (room.getRing() > bestRing || random.nextBoolean()) {
                    bestRing = room.getRing();
                    best = room;
                }
            }
        }
        return best;
    }
}
