package arc.rooms.entity;

import arc.rooms.GameConfig;

public class Bot extends Entity {
    private final int id;

    public Bot(int id, float x, float y) {
        super(x, y);
        this.id = id;
        player = false;
    }

    public int getId() {
        return id;
    }

    @Override
    protected float getAccuracy() {
        return 1f - GameConfig.BOT_AIM_ERROR;
    }
}
