package arc.rooms.rendering;

import arc.rooms.GameConfig;
import arc.rooms.entity.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

public class GameCamera {
    private final OrthographicCamera camera;
    private final Vector3 tmp = new Vector3();
    private final Vector2 lookOffset = new Vector2();

    public GameCamera() {
        camera = new OrthographicCamera(GameConfig.VIEW_WIDTH, GameConfig.VIEW_HEIGHT);
    }

    public void update(Player player, float delta) {
        float worldW = GameConfig.GRID_SIZE * GameConfig.ROOM_WIDTH;
        float worldH = GameConfig.GRID_SIZE * GameConfig.ROOM_HEIGHT;

        float mouseWorldX = screenToWorldX(Gdx.input.getX());
        float mouseWorldY = screenToWorldY(Gdx.input.getY());
        lookOffset.set(
            (mouseWorldX - player.getCenterX()) * 0.08f,
            (mouseWorldY - player.getCenterY()) * 0.05f
        );
        if (lookOffset.len() > GameConfig.CAMERA_MOUSE_INFLUENCE) {
            lookOffset.nor().scl(GameConfig.CAMERA_MOUSE_INFLUENCE);
        }

        float targetX = player.getCenterX() + lookOffset.x;
        float targetY = player.getCenterY() + lookOffset.y + 1f;
        float alpha = 1f - (float) Math.exp(-GameConfig.CAMERA_SMOOTH * delta);
        camera.position.x = MathUtils.lerp(camera.position.x, targetX, alpha);
        camera.position.y = MathUtils.lerp(camera.position.y, targetY, alpha);

        float halfW = GameConfig.VIEW_WIDTH * 0.5f;
        float halfH = GameConfig.VIEW_HEIGHT * 0.5f;
        camera.position.x = MathUtils.clamp(camera.position.x, halfW, worldW - halfW);
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, worldH - halfH);
        camera.update();
    }

    public float screenToWorldX(int screenX) {
        tmp.set(screenX, 0f, 0f);
        camera.unproject(tmp);
        return tmp.x;
    }

    public float screenToWorldY(int screenY) {
        tmp.set(0f, screenY, 0f);
        camera.unproject(tmp);
        return tmp.y;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }
}
