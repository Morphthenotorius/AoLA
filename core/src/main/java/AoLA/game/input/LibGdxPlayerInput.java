package AoLA.game.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/** LibGDX keyboard and mouse implementation of {@link PlayerInput}. */
public class LibGdxPlayerInput implements PlayerInput {
    /** Creates a LibGdxPlayerInput instance. */
    public LibGdxPlayerInput() { }

    @Override
    public float getMoveX() {
        float x = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            x -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            x += 1f;
        }
        return x;
    }

    @Override
    public float getMoveY() {
        float y = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            y -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            y += 1f;
        }
        return y;
    }

    @Override
    public boolean isSprintHeld() {
        return Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
    }

    @Override
    public boolean isAttackJustPressed() {
        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
    }

    @Override
    public boolean isTransformJustPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.B);
    }
}
