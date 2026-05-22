package arc.rooms.collapse;

import arc.rooms.GameConfig;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomWorld;

public class CollapseSystem {
    public enum Phase {
        SAFE,
        WARNING,
        COLLAPSED
    }

    private int collapsedRing = -1;
    private float timer;
    private Phase phase = Phase.SAFE;
    private float warningTimer;

    public void update(float delta) {
        timer += delta;
        if (phase == Phase.WARNING) {
            warningTimer -= delta;
            if (warningTimer <= 0f) {
                collapsedRing++;
                phase = Phase.COLLAPSED;
                timer = 0f;
            }
        } else if (phase == Phase.COLLAPSED) {
            if (timer >= GameConfig.COLLAPSE_INTERVAL) {
                timer = 0f;
                beginWarning();
            }
        } else if (timer >= GameConfig.COLLAPSE_INTERVAL) {
            timer = 0f;
            beginWarning();
        }
    }

    private void beginWarning() {
        int nextRing = collapsedRing + 1;
        int maxRing = GameConfig.GRID_SIZE / 2;
        if (nextRing > maxRing) {
            phase = Phase.COLLAPSED;
            return;
        }
        phase = Phase.WARNING;
        warningTimer = GameConfig.COLLAPSE_WARNING;
    }

    public Phase getRoomPhase(Room room) {
        int ring = room.getRing();
        if (ring <= collapsedRing) {
            return Phase.COLLAPSED;
        }
        if (phase == Phase.WARNING && ring == collapsedRing + 1) {
            return Phase.WARNING;
        }
        return Phase.SAFE;
    }

    public int getCollapsedRing() {
        return collapsedRing;
    }

    public Phase getPhase() {
        return phase;
    }

    public float getTimer() {
        return timer;
    }

    public float getWarningTimer() {
        return warningTimer;
    }

    public float secondsUntilNextEvent(RoomWorld world) {
        if (phase == Phase.WARNING) {
            return warningTimer;
        }
        return Math.max(0f, GameConfig.COLLAPSE_INTERVAL - timer);
    }

    public boolean isDeadly(Room room) {
        return getRoomPhase(room) == Phase.COLLAPSED;
    }

    public boolean matchShouldEnd(RoomWorld world, int aliveCount) {
        int maxRing = GameConfig.GRID_SIZE / 2;
        return collapsedRing >= maxRing || aliveCount <= 1;
    }
}
