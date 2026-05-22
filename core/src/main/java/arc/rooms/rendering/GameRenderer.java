package arc.rooms.rendering;

import arc.rooms.GameConfig;
import arc.rooms.collapse.CollapseSystem;
import arc.rooms.entity.Bot;
import arc.rooms.entity.Entity;
import arc.rooms.entity.EntityManager;
import arc.rooms.entity.Player;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomLayout;
import arc.rooms.rooms.RoomWorld;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class GameRenderer {
    private final ShapeRenderer shapes = new ShapeRenderer();

    private static final Color ROOM_SAFE = new Color(0.14f, 0.17f, 0.22f, 1f);
    private static final Color ROOM_WARN = new Color(0.5f, 0.14f, 0.14f, 1f);
    private static final Color ROOM_DEAD = new Color(0.28f, 0.06f, 0.06f, 1f);
    private static final Color ROOM_BORDER = new Color(0.28f, 0.34f, 0.42f, 0.6f);
    private static final Color PLATFORM = new Color(0.38f, 0.42f, 0.5f, 1f);
    private static final Color PLATFORM_TOP = new Color(0.52f, 0.58f, 0.66f, 1f);
    private static final Color LADDER = new Color(0.62f, 0.48f, 0.22f, 1f);
    private static final Color TELEPORT = new Color(0.25f, 0.7f, 0.95f, 0.55f);

    private static final Color PLAYER_COLOR = new Color(0.25f, 0.92f, 0.5f, 1f);
    private static final Color BOT_COLOR = new Color(0.95f, 0.38f, 0.28f, 1f);
    private static final Color BOT_DEAD = new Color(0.45f, 0.22f, 0.18f, 0.5f);

    public void render(
        OrthographicCamera camera,
        RoomWorld world,
        CollapseSystem collapse,
        EntityManager entities,
        Vector2 crosshair,
        float animTime
    ) {
        shapes.setProjectionMatrix(camera.combined);
        drawRooms(world, collapse);
        drawGeometry(world);
        drawEntities(entities, animTime);
        drawCrosshair(crosshair);
    }

    private void drawRooms(RoomWorld world, CollapseSystem collapse) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Room room : world.getRooms()) {
            float x = room.getCol() * GameConfig.ROOM_WIDTH;
            float y = room.getRow() * GameConfig.ROOM_HEIGHT;
            CollapseSystem.Phase phase = collapse.getRoomPhase(room);
            Color c;
            if (phase == CollapseSystem.Phase.WARNING) {
                float pulse = (float) (0.5f + 0.5f * Math.sin(collapse.getWarningTimer() * 12f));
                c = ROOM_WARN.cpy().lerp(ROOM_SAFE, pulse * 0.35f);
            } else if (phase == CollapseSystem.Phase.COLLAPSED) {
                c = ROOM_DEAD;
            } else {
                c = ROOM_SAFE;
            }
            shapes.setColor(c);
            shapes.rect(x + 0.5f, y + 0.5f, GameConfig.ROOM_WIDTH - 1f, GameConfig.ROOM_HEIGHT - 1f);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(ROOM_BORDER);
        for (Room room : world.getRooms()) {
            float x = room.getCol() * GameConfig.ROOM_WIDTH;
            float y = room.getRow() * GameConfig.ROOM_HEIGHT;
            shapes.rect(x + 0.5f, y + 0.5f, GameConfig.ROOM_WIDTH - 1f, GameConfig.ROOM_HEIGHT - 1f);
        }
        shapes.end();
    }

    private void drawGeometry(RoomWorld world) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Room room : world.getRooms()) {
            RoomLayout layout = room.getLayout();
            for (Rectangle p : layout.getPlatforms()) {
                shapes.setColor(PLATFORM);
                shapes.rect(p.x, p.y, p.width, p.height);
            }
            for (Rectangle l : layout.getLadders()) {
                shapes.setColor(0.35f, 0.28f, 0.14f, 0.35f);
                shapes.rect(l.x - 0.15f, l.y, l.width + 0.3f, l.height);
            }
            layout.getTeleporters().forEach(tp -> {
                Rectangle b = tp.getBounds();
                shapes.setColor(TELEPORT);
                shapes.circle(b.x + b.width * 0.5f, b.y + b.height * 0.5f, b.width * 0.55f);
            });
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        for (Room room : world.getRooms()) {
            RoomLayout layout = room.getLayout();
            shapes.setColor(PLATFORM_TOP);
            for (Rectangle p : layout.getPlatforms()) {
                if (p.height < 1.5f) {
                    shapes.line(p.x, p.y + p.height, p.x + p.width, p.y + p.height);
                }
            }
            shapes.setColor(LADDER);
            for (Rectangle l : layout.getLadders()) {
                float railL = l.x + l.width * 0.2f;
                float railR = l.x + l.width * 0.8f;
                shapes.line(railL, l.y, railL, l.y + l.height);
                shapes.line(railR, l.y, railR, l.y + l.height);
                int rungs = Math.max(2, (int) (l.height / 1.2f));
                for (int i = 0; i <= rungs; i++) {
                    float ry = l.y + l.height * i / rungs;
                    shapes.line(railL, ry, railR, ry);
                }
            }
            layout.getTeleporters().forEach(tp -> {
                Rectangle b = tp.getBounds();
                float cx = b.x + b.width * 0.5f;
                float cy = b.y + b.height * 0.5f;
                shapes.setColor(0.5f, 0.9f, 1f, 0.8f);
                shapes.circle(cx, cy, b.width * 0.55f);
            });
        }
        shapes.end();
    }

    private void drawEntities(EntityManager entities, float animTime) {
        Player player = entities.getPlayer();
        StickmanRenderer.draw(shapes, player, PLAYER_COLOR, animTime);
        for (Bot bot : entities.getBots()) {
            Color c = bot.isAlive() ? BOT_COLOR : BOT_DEAD;
            StickmanRenderer.draw(shapes, bot, c, animTime + bot.getId() * 0.7f);
        }

        shapes.begin(ShapeRenderer.ShapeType.Line);
        for (Entity e : entities.getEntities()) {
            if (!e.isAlive()) continue;
            float cx = e.getCenterX();
            float cy = e.getBounds().y + e.getHeight() * 0.68f;
            float len = 0.9f;
            shapes.setColor(1f, 1f, 1f, 0.35f);
            shapes.line(cx, cy, cx + e.getAim().x * len, cy + e.getAim().y * len);
        }
        shapes.end();
    }

    private void drawCrosshair(Vector2 crosshair) {
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(1f, 1f, 1f, 0.75f);
        float s = 0.3f;
        shapes.line(crosshair.x - s, crosshair.y, crosshair.x + s, crosshair.y);
        shapes.line(crosshair.x, crosshair.y - s, crosshair.x, crosshair.y + s);
        shapes.circle(crosshair.x, crosshair.y, 0.08f);
        shapes.end();
    }

    public void dispose() {
        shapes.dispose();
    }
}
