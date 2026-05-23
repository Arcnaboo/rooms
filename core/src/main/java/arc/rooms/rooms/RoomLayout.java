package arc.rooms.rooms;

import arc.rooms.GameConfig;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

/** Procedural-ish layout for a single room cell. */
public class RoomLayout {
    private final Array<Rectangle> platforms = new Array<>();
    private final Array<Rectangle> ladders = new Array<>();
    private final Array<Teleporter> teleporters = new Array<>();

    public static RoomLayout generate(int col, int row, RoomType type, boolean doorLeft, boolean doorRight, boolean doorBottom, boolean doorTop) {
        RoomLayout layout = new RoomLayout();
        float ox = col * GameConfig.ROOM_WIDTH;
        float oy = row * GameConfig.ROOM_HEIGHT;
        float w = GameConfig.ROOM_WIDTH;
        float h = GameConfig.ROOM_HEIGHT;
        float t = 0.6f;
        float doorH = 4f;

        addWall(layout, ox, oy, w, t, doorBottom, doorH);
        addWall(layout, ox, oy + h - t, w, t, doorTop, doorH);
        addWall(layout, ox, oy, t, h, doorLeft, doorH);
        addWall(layout, ox + w - t, oy, t, h, doorRight, doorH);

        switch (type) {
            case VERTICAL:
                buildVertical(layout, ox, oy, w, h);
                break;
            case LADDER_HEAVY:
                buildLadderHeavy(layout, ox, oy, w, h);
                break;
            case NARROW:
                buildNarrow(layout, ox, oy, w, h);
                break;
            default:
                buildArena(layout, ox, oy, w, h);
                break;
        }

        if ((col + row) % 5 == 0 && col > 0 && row > 0) {
            int tCol = col - 1;
            int tRow = row;
            float exitX = tCol * GameConfig.ROOM_WIDTH + w - 3f;
            float exitY = tRow * GameConfig.ROOM_HEIGHT + 4f;
            layout.addTeleporter(new Teleporter(
                new Rectangle(ox + w * 0.5f - 1f, oy + 2f, 2f, 2.5f),
                tCol, tRow,
                new com.badlogic.gdx.math.Vector2(exitX, exitY)
            ));
        }

        return layout;
    }

    private static void addWall(RoomLayout layout, float ox, float oy, float w, float h, boolean door, float doorSize) {
        if (!door) {
            layout.addPlatform(ox, oy, w, h);
            return;
        }
        float span = w >= h ? w : h;
        float thick = w >= h ? h : w;
        float gapStart = (span - doorSize) * 0.5f;
        if (w >= h) {
            layout.addPlatform(ox, oy, gapStart, thick);
            layout.addPlatform(ox + gapStart + doorSize, oy, gapStart, thick);
        } else {
            layout.addPlatform(ox, oy, thick, gapStart);
            layout.addPlatform(ox, oy + gapStart + doorSize, thick, gapStart);
        }
    }

    private static void buildArena(RoomLayout layout, float ox, float oy, float w, float h) {
        float mid = w * 0.5f;
        layout.addPlatform(ox + mid - 15f, oy + 6f, 10f, 1f);
        layout.addPlatform(ox + mid + 5f, oy + 10f, 10f, 1f);
        layout.addPlatform(ox + mid - 5f, oy + 14f, 10f, 1f);

        // Guaranteed climbing path
        layout.addLadder(ox + mid - 10f, oy, 0.8f, 7f);
        layout.addLadder(ox + mid + 10f, oy, 0.8f, 11f);
        layout.addLadder(ox + mid, oy + 10f, 0.8f, h - 10f);
    }

    private static void buildVertical(RoomLayout layout, float ox, float oy, float w, float h) {
        float mid = w * 0.5f;
        layout.addPlatform(ox + mid - 12f, oy + 5f, 10f, 1f);
        layout.addPlatform(ox + mid + 2f, oy + 9f, 10f, 1f);
        layout.addPlatform(ox + mid - 12f, oy + 13f, 10f, 1f);
        layout.addPlatform(ox + mid + 2f, oy + 17f, 10f, 1f);

        layout.addLadder(ox + mid, oy, 0.8f, h);
    }

    private static void buildLadderHeavy(RoomLayout layout, float ox, float oy, float w, float h) {
        layout.addPlatform(ox + 3f, oy + 5f, 6f, 1f);
        layout.addPlatform(ox + w - 9f, oy + 8f, 6f, 1f);
        layout.addPlatform(ox + 3f, oy + 12f, 6f, 1f);
        layout.addPlatform(ox + w - 9f, oy + 16f, 6f, 1f);

        layout.addLadder(ox + 5f, oy, 0.8f, h);
        layout.addLadder(ox + w - 6f, oy, 0.8f, h);
    }

    private static void buildNarrow(RoomLayout layout, float ox, float oy, float w, float h) {
        float inset = 8f;
        layout.addPlatform(ox + inset, oy + 7f, w - inset * 2f, 1f);
        layout.addPlatform(ox + inset + 4f, oy + 12f, w - inset * 2f - 8f, 1f);
        layout.addPlatform(ox + inset, oy + 17f, w - inset * 2f, 1f);

        layout.addLadder(ox + w * 0.5f, oy, 0.8f, h);
    }

    private void addPlatform(float x, float y, float width, float height) {
        platforms.add(new Rectangle(x, y, width, height));
    }

    private void addLadder(float x, float y, float width, float height) {
        ladders.add(new Rectangle(x, y, width, height));
    }

    private void addTeleporter(Teleporter teleporter) {
        teleporters.add(teleporter);
    }

    public Array<Rectangle> getPlatforms() {
        return platforms;
    }

    public Array<Rectangle> getLadders() {
        return ladders;
    }

    public Array<Teleporter> getTeleporters() {
        return teleporters;
    }
}
