package arc.rooms.entity;

import com.badlogic.gdx.utils.Array;

public class EntityManager implements Entity.ArrayLike {
    private final Player player;
    private final Array<Bot> bots = new Array<>();
    private final Array<Entity> all = new Array<>();

    public EntityManager(Player player) {
        this.player = player;
        all.add(player);
    }

    public void addBot(Bot bot) {
        bots.add(bot);
        all.add(bot);
    }

    public Player getPlayer() {
        return player;
    }

    public Array<Bot> getBots() {
        return bots;
    }

    @Override
    public Array<Entity> getEntities() {
        return all;
    }

    public int countAlive() {
        int n = 0;
        for (Entity e : all) {
            if (e.isAlive()) n++;
        }
        return n;
    }

    public Entity getWinner() {
        Entity winner = null;
        for (Entity e : all) {
            if (e.isAlive()) {
                if (winner != null) return null;
                winner = e;
            }
        }
        return winner;
    }
}
