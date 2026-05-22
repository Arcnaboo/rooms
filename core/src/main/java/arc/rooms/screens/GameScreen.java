package arc.rooms.screens;

import arc.rooms.GameConfig;
import arc.rooms.Main;
import arc.rooms.ai.BotAI;
import arc.rooms.collapse.CollapseSystem;
import arc.rooms.entity.Bot;
import arc.rooms.entity.Entity;
import arc.rooms.entity.EntityManager;
import arc.rooms.entity.Player;
import arc.rooms.physics.PhysicsWorld;
import arc.rooms.rendering.GameCamera;
import arc.rooms.rendering.GameRenderer;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomWorld;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class GameScreen extends ScreenAdapter {
    public enum MatchState {
        PLAYING,
        VICTORY,
        DEFEAT
    }

    private final Main game;
    private RoomWorld roomWorld;
    private PhysicsWorld physics;
    private CollapseSystem collapse;
    private EntityManager entities;
    private final Array<BotAI> botBrains = new Array<>();
    private GameCamera gameCamera;
    private GameRenderer renderer;
    private final Vector2 crosshair = new Vector2();
    private final Vector2 aimDir = new Vector2();
    private MatchState matchState = MatchState.PLAYING;
    private String statusMessage = "Survive inward. Clear the center.";
    private float animTime;

    public GameScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        startMatch();
        Gdx.input.setCursorCatched(true);
    }

    @Override
    public void hide() {
        Gdx.input.setCursorCatched(false);
    }

    private void startMatch() {
        disposeMatch();
        long seed = System.currentTimeMillis();
        roomWorld = new RoomWorld(seed);
        physics = new PhysicsWorld();
        physics.buildFromRoomWorld(roomWorld);
        collapse = new CollapseSystem();
        gameCamera = new GameCamera();
        renderer = new GameRenderer();
        botBrains.clear();
        spawnEntities(seed);
        matchState = MatchState.PLAYING;
        statusMessage = "Survive inward. Clear the center.";
        animTime = 0f;
    }

    private void spawnEntities(long seed) {
        Room spawn = roomWorld.randomSpawnRoom();
        float px = spawn.getCenterX() - GameConfig.PLAYER_WIDTH * 0.5f;
        float py = spawn.getCenterY() - 2f;
        Player player = new Player(px, py);
        entities = new EntityManager(player);

        java.util.Random random = new java.util.Random(seed + 99);
        for (int i = 0; i < GameConfig.BOT_COUNT; i++) {
            Room botSpawn = roomWorld.getSpawnRooms().get(random.nextInt(roomWorld.getSpawnRooms().size));
            float bx = botSpawn.getCenterX() + random.nextFloat() * 4f - 2f;
            float by = botSpawn.getCenterY() - 2f;
            Bot bot = new Bot(i, bx, by);
            entities.addBot(bot);
            botBrains.add(new BotAI());
        }
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.05f);
        animTime += delta;

        if (matchState == MatchState.PLAYING) {
            update(delta);
        } else {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                startMatch();
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                game.showMenu();
                return;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && matchState == MatchState.PLAYING) {
            game.showMenu();
            return;
        }

        Gdx.gl.glClearColor(0.08f, 0.09f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        gameCamera.update(entities.getPlayer(), delta);
        renderer.render(gameCamera.getCamera(), roomWorld, collapse, entities, crosshair, animTime);
        drawHud();
    }

    private void update(float delta) {
        collapse.update(delta);
        physics.step(delta);

        Player player = entities.getPlayer();
        handlePlayerInput(player, delta);

        int i = 0;
        for (Bot bot : entities.getBots()) {
            botBrains.get(i++).update(bot, entities, roomWorld, collapse, physics, delta);
        }

        for (Entity entity : entities.getEntities()) {
            entity.updateWeapon(delta);
            Room room = entity.currentRoom(roomWorld);
            entity.applyCollapseDamage(delta, room, collapse.isDeadly(room));
        }

        evaluateMatchEnd();
    }

    private void handlePlayerInput(Player player, float delta) {
        if (!player.isAlive()) return;

        float moveX = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) moveX -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) moveX += 1f;

        float ladder = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) ladder += 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) ladder -= 1f;

        boolean jump = Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        player.updateMovement(physics, delta, moveX, jump, ladder);

        float mx = gameCamera.screenToWorldX(Gdx.input.getX());
        float my = gameCamera.screenToWorldY(Gdx.input.getY());
        crosshair.set(mx, my);
        aimDir.set(mx - player.getCenterX(), my - (player.getCenterY() + player.getHeight() * 0.15f));
        if (aimDir.len2() > 0.01f) {
            player.setAim(aimDir);
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            player.tryShoot(entities, physics);
        }
    }

    private void evaluateMatchEnd() {
        Player player = entities.getPlayer();
        if (!player.isAlive()) {
            matchState = MatchState.DEFEAT;
            statusMessage = "Eliminated — R retry | Esc menu";
            return;
        }

        int alive = entities.countAlive();
        if (alive <= 1) {
            if (player.isAlive()) {
                matchState = MatchState.VICTORY;
                statusMessage = "Victory! — R retry | Esc menu";
            }
            return;
        }
        if (collapse.matchShouldEnd(roomWorld, alive) && player.isAlive()) {
            matchState = MatchState.VICTORY;
            statusMessage = "Center claimed! — R retry | Esc menu";
        }
    }

    private void drawHud() {
        game.getUiBatch().setProjectionMatrix(gameCamera.getCamera().combined);
        game.getUiBatch().begin();
        Player player = entities.getPlayer();
        float hx = gameCamera.getCamera().position.x - GameConfig.VIEW_WIDTH * 0.5f + 0.6f;
        float hy = gameCamera.getCamera().position.y + GameConfig.VIEW_HEIGHT * 0.5f - 1.2f;

        game.getUiFont().getData().setScale(1.1f);
        game.getUiFont().setColor(1f, 1f, 1f, 0.95f);
        game.getUiFont().draw(game.getUiBatch(), "HP: " + (int) player.getHealth().getCurrent(), hx, hy);
        game.getUiFont().draw(game.getUiBatch(), "Alive: " + entities.countAlive(), hx, hy - 0.9f);
        game.getUiFont().draw(game.getUiBatch(), "Collapse in: " + (int) Math.ceil(collapse.secondsUntilNextEvent(roomWorld)) + "s", hx, hy - 1.8f);
        game.getUiFont().draw(game.getUiBatch(), "Ring lost: " + Math.max(0, collapse.getCollapsedRing() + 1), hx, hy - 2.7f);

        if (collapse.getPhase() == CollapseSystem.Phase.WARNING) {
            game.getUiFont().setColor(1f, 0.35f, 0.35f, 1f);
            game.getUiFont().draw(game.getUiBatch(), "OUTER RING COLLAPSING!", hx, hy - 3.8f);
        }

        if (matchState != MatchState.PLAYING) {
            game.getUiFont().setColor(matchState == MatchState.VICTORY ? 0.4f : 1f, matchState == MatchState.VICTORY ? 1f : 0.4f, 0.4f, 1f);
            game.getUiFont().draw(game.getUiBatch(), statusMessage, hx, hy - 5.2f);
        } else {
            game.getUiFont().setColor(0.75f, 0.8f, 0.88f, 0.75f);
            game.getUiFont().draw(game.getUiBatch(), "Esc — menu", hx, hy - 4.2f);
        }
        game.getUiBatch().end();
    }

    @Override
    public void resize(int width, int height) {
        if (gameCamera != null) {
            gameCamera.getCamera().viewportWidth = GameConfig.VIEW_WIDTH;
            gameCamera.getCamera().viewportHeight = GameConfig.VIEW_HEIGHT;
            gameCamera.getCamera().update();
        }
    }

    private void disposeMatch() {
        if (renderer != null) {
            renderer.dispose();
            renderer = null;
        }
        if (physics != null) {
            physics.dispose();
            physics = null;
        }
        botBrains.clear();
    }

    @Override
    public void dispose() {
        disposeMatch();
    }
}
