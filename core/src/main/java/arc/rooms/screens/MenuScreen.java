package arc.rooms.screens;

import arc.rooms.Main;
import arc.rooms.rendering.StickmanRenderer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MenuScreen extends ScreenAdapter {
    private static final float WORLD_W = 1280f;
    private static final float WORLD_H = 720f;

    private final Main game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Vector3 touchTmp = new Vector3();
    private final Rectangle playBounds = new Rectangle(WORLD_W * 0.5f - 140f, 220f, 280f, 56f);
    private final Rectangle quitBounds = new Rectangle(WORLD_W * 0.5f - 140f, 150f, 280f, 48f);
    private float animTime;

    public MenuScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        Gdx.input.setCursorCatched(false);
    }

    @Override
    public void render(float delta) {
        animTime += delta;
        Gdx.gl.glClearColor(0.06f, 0.07f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        camera.update();

        shapes.setProjectionMatrix(camera.combined);
        drawBackground();
        drawMenuStickmen();
        drawButtons();

        game.getUiBatch().setProjectionMatrix(camera.combined);
        game.getUiBatch().begin();
        game.getUiFont().setColor(1f, 1f, 1f, 1f);
        game.getUiFont().getData().setScale(2.8f);
        game.getUiFont().draw(game.getUiBatch(), "ROOMS", WORLD_W * 0.5f - 115f, WORLD_H - 120f);
        game.getUiFont().getData().setScale(1.15f);
        game.getUiFont().setColor(0.75f, 0.82f, 0.9f, 0.9f);
        game.getUiFont().draw(game.getUiBatch(), "Survive inward as the arena collapses", WORLD_W * 0.5f - 195f, WORLD_H - 175f);

        boolean hoverPlay = playBounds.contains(mouseX(), mouseY());
        boolean hoverQuit = quitBounds.contains(mouseX(), mouseY());
        game.getUiFont().setColor(hoverPlay ? 0.3f : 0.15f, hoverPlay ? 1f : 0.85f, hoverPlay ? 0.55f : 0.45f, 1f);
        game.getUiFont().draw(game.getUiBatch(), "PLAY", playBounds.x + 108f, playBounds.y + 38f);
        game.getUiFont().setColor(hoverQuit ? 1f : 0.7f, hoverQuit ? 0.45f : 0.35f, hoverQuit ? 0.4f : 0.32f, 1f);
        game.getUiFont().draw(game.getUiBatch(), "QUIT", quitBounds.x + 108f, quitBounds.y + 32f);

        game.getUiFont().setColor(0.55f, 0.6f, 0.68f, 0.85f);
        game.getUiFont().getData().setScale(0.95f);
        game.getUiFont().draw(game.getUiBatch(), "WASD move  |  Space jump  |  W/S ladders  |  Mouse shoot", WORLD_W * 0.5f - 248f, 72f);
        game.getUiFont().draw(game.getUiBatch(), "Click PLAY or press Enter", WORLD_W * 0.5f - 118f, 48f);
        game.getUiBatch().end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.startGame();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            Gdx.app.exit();
        }
        if (Gdx.input.justTouched()) {
            if (playBounds.contains(mouseX(), mouseY())) {
                game.startGame();
            } else if (quitBounds.contains(mouseX(), mouseY())) {
                Gdx.app.exit();
            }
        }
    }

    private void drawBackground() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.1f, 0.12f, 0.16f, 1f);
        shapes.rect(0f, 0f, WORLD_W, WORLD_H);
        shapes.setColor(0.14f, 0.16f, 0.22f, 0.5f);
        for (int i = 0; i < 7; i++) {
            float s = 80f + i * 36f;
            shapes.rect(WORLD_W * 0.5f - s * 3.5f, WORLD_H * 0.5f - s * 2f, s * 7f, s * 4f);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.25f, 0.3f, 0.38f, 0.35f);
        for (int col = 0; col < 7; col++) {
            for (int row = 0; row < 4; row++) {
                float x = 180f + col * 130f;
                float y = 90f + row * 80f;
                shapes.rect(x, y, 110f, 65f);
            }
        }
        shapes.end();
    }

    private void drawMenuStickmen() {
        StickmanRenderer.drawMenuPreview(shapes, WORLD_W * 0.5f - 180f, 280f, 120f, animTime);
        StickmanRenderer.draw(
            shapes, WORLD_W * 0.5f + 200f, 280f, 110f, false,
            new com.badlogic.gdx.math.Vector2(-0.8f, 0.1f),
            new Color(0.9f, 0.4f, 0.3f, 1f),
            StickmanRenderer.Pose.WALK,
            animTime,
            true
        );
    }

    private void drawButtons() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        boolean hoverPlay = playBounds.contains(mouseX(), mouseY());
        boolean hoverQuit = quitBounds.contains(mouseX(), mouseY());
        shapes.setColor(hoverPlay ? 0.22f : 0.16f, hoverPlay ? 0.55f : 0.4f, hoverPlay ? 0.32f : 0.24f, 1f);
        shapes.rect(playBounds.x, playBounds.y, playBounds.width, playBounds.height);
        shapes.setColor(hoverQuit ? 0.5f : 0.35f, hoverQuit ? 0.2f : 0.14f, hoverQuit ? 0.18f : 0.12f, 1f);
        shapes.rect(quitBounds.x, quitBounds.y, quitBounds.width, quitBounds.height);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(1f, 1f, 1f, 0.25f);
        shapes.rect(playBounds.x, playBounds.y, playBounds.width, playBounds.height);
        shapes.rect(quitBounds.x, quitBounds.y, quitBounds.width, quitBounds.height);
        shapes.end();
    }

    private float mouseX() {
        touchTmp.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(touchTmp);
        return touchTmp.x;
    }

    private float mouseY() {
        return touchTmp.y;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
