package arc.rooms.combat;

import arc.rooms.GameConfig;

public class Health {
    private float current = GameConfig.MAX_HEALTH;
    private boolean dead;

    public void damage(float amount) {
        if (dead) return;
        current -= amount;
        if (current <= 0f) {
            current = 0f;
            dead = true;
        }
    }

    public boolean isDead() {
        return dead;
    }

    public float getCurrent() {
        return current;
    }

    public float getFraction() {
        return current / GameConfig.MAX_HEALTH;
    }

    public void kill() {
        current = 0f;
        dead = true;
    }
}
