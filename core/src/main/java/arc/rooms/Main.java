package arc.rooms;

import arc.rooms.screens.GameScreen;
import arc.rooms.screens.MenuScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Rooms MVP — menu + inward survival arena. */
public class Main extends Game {
    private SpriteBatch uiBatch;
    private BitmapFont uiFont;

    @Override
    public void create() {
        Gdx.graphics.setForegroundFPS(60);
        uiBatch = new SpriteBatch();
        uiFont = new BitmapFont();
        showMenu();
    }

    public void showMenu() {
        setScreen(new MenuScreen(this));
    }

    public void startGame() {
        setScreen(new GameScreen(this));
    }

    public SpriteBatch getUiBatch() {
        return uiBatch;
    }

    public BitmapFont getUiFont() {
        return uiFont;
    }

    @Override
    public void dispose() {
        if (uiBatch != null) {
            uiBatch.dispose();
            uiBatch = null;
        }
        if (uiFont != null) {
            uiFont.dispose();
            uiFont = null;
        }
        super.dispose();
    }
}
