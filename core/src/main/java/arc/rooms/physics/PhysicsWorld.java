package arc.rooms.physics;

import arc.rooms.GameConfig;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomLayout;
import arc.rooms.rooms.RoomWorld;
import arc.rooms.rooms.Teleporter;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

/** Box2D world for static geometry only; entities use custom movement. */
public class PhysicsWorld implements ContactListener {
    private static final int VELOCITY_ITERATIONS = 8;
    private static final int POSITION_ITERATIONS = 3;

    private final World world;
    private final Array<Rectangle> ladderZones = new Array<>();
    private final Array<Teleporter> teleporters = new Array<>();
    private final Vector2 rayHit = new Vector2();

    public PhysicsWorld() {
        world = new World(new Vector2(0, GameConfig.GRAVITY), true);
        world.setContactListener(this);
    }

    public void buildFromRoomWorld(RoomWorld roomWorld) {
        clear();
        for (Room room : roomWorld.getRooms()) {
            RoomLayout layout = room.getLayout();
            for (Rectangle platform : layout.getPlatforms()) {
                createStaticBox(platform);
            }
            ladderZones.addAll(layout.getLadders());
            teleporters.addAll(layout.getTeleporters());
        }
    }

    private void clear() {
        Array<Body> bodies = new Array<>();
        world.getBodies(bodies);
        for (Body body : bodies) {
            world.destroyBody(body);
        }
        ladderZones.clear();
        teleporters.clear();
    }

    private void createStaticBox(Rectangle rect) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(rect.x + rect.width * 0.5f, rect.y + rect.height * 0.5f);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(rect.width * 0.5f, rect.height * 0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.friction = 0.4f;
        fixtureDef.filter.categoryBits = CollisionCategory.GROUND;
        fixtureDef.filter.maskBits = (short) (CollisionCategory.PLAYER | CollisionCategory.ENTITY);

        world.createBody(bodyDef).createFixture(fixtureDef);
        shape.dispose();
    }

    public void step(float delta) {
        world.step(delta, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
    }

    public boolean isOnGround(Rectangle bounds, float epsilon) {
        float footY = bounds.y;
        float left = bounds.x + 0.1f;
        float right = bounds.x + bounds.width - 0.1f;
        float mid = bounds.x + bounds.width * 0.5f;
        return rayHitsGround(left, footY, epsilon)
            || rayHitsGround(mid, footY, epsilon)
            || rayHitsGround(right, footY, epsilon);
    }

    private boolean rayHitsGround(float x, float footY, float epsilon) {
        return raycast(x, footY, x, footY - epsilon - 0.05f);
    }

    public boolean raycast(float x1, float y1, float x2, float y2) {
        return raycastFraction(x1, y1, x2, y2) >= 0f;
    }

    /** Returns hit fraction along segment, or -1 if no ground hit. */
    public float raycastFraction(float x1, float y1, float x2, float y2) {
        final float[] hit = {-1f};
        world.rayCast((fixture, point, normal, fraction) -> {
            if ((fixture.getFilterData().categoryBits & CollisionCategory.GROUND) != 0) {
                hit[0] = fraction;
                rayHit.set(point);
                return fraction;
            }
            return -1f;
        }, new Vector2(x1, y1), new Vector2(x2, y2));
        return hit[0];
    }

    public boolean resolveHorizontal(Rectangle bounds, float dx) {
        if (dx == 0f) return false;
        float dir = Math.signum(dx);
        float sideX = dir > 0 ? bounds.x + bounds.width : bounds.x;
        float top = bounds.y + bounds.height * 0.25f;
        float bottom = bounds.y + 0.15f;
        if (raycast(sideX, top, sideX + dir * 0.08f, top)
            || raycast(sideX, bottom, sideX + dir * 0.08f, bottom)) {
            return true;
        }
        return false;
    }

    public float resolveVertical(Rectangle bounds, float dy) {
        if (dy == 0f) return 0f;
        float dir = Math.signum(dy);
        float top = dir > 0 ? bounds.y + bounds.height : bounds.y;
        float left = bounds.x + 0.12f;
        float right = bounds.x + bounds.width - 0.12f;
        float mid = bounds.x + bounds.width * 0.5f;
        float checkDist = Math.abs(dy) + 0.02f;
        if (raycast(left, top, left, top + dir * checkDist)
            || raycast(mid, top, mid, top + dir * checkDist)
            || raycast(right, top, right, top + dir * checkDist)) {
            return 0f;
        }
        return dy;
    }

    public LadderInfo ladderAt(Rectangle bounds) {
        for (Rectangle ladder : ladderZones) {
            if (ladder.overlaps(bounds)) {
                return new LadderInfo(true, ladder);
            }
        }
        return LadderInfo.NONE;
    }

    public Teleporter teleporterAt(Rectangle bounds) {
        for (Teleporter tp : teleporters) {
            if (tp.getBounds().overlaps(bounds)) {
                return tp;
            }
        }
        return null;
    }

    public World getWorld() {
        return world;
    }

    public Array<Teleporter> getTeleporters() {
        return teleporters;
    }

    @Override
    public void beginContact(Contact contact) {}

    @Override
    public void endContact(Contact contact) {}

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {}

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {}

    public void dispose() {
        clear();
        world.dispose();
    }

    public static final class LadderInfo {
        public static final LadderInfo NONE = new LadderInfo(false, null);

        public final boolean onLadder;
        public final Rectangle zone;

        public LadderInfo(boolean onLadder, Rectangle zone) {
            this.onLadder = onLadder;
            this.zone = zone;
        }
    }
}
