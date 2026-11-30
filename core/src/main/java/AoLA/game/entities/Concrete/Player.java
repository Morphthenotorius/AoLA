package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class Player extends Living {
    private static final float SPRITE_HEIGHT = 76f;
    private final CollisionManager collisionManager;
    public Player(float x, float y, CollisionManager collisionManager) {
        super(new Vector2(x, y), 250f, 100, 65f, 50f);
        this.collisionManager = collisionManager;
        setCollisionSize(50f, 64f);
        initAnimations(
            "akber.asset/akber.down",
            "akber.asset/akber.up",
            "akber.asset/akber.left",
            "akber.asset/akber.right",
            4,
            0.10f
        );
    }
    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteWidth = SPRITE_HEIGHT * frame.getRegionWidth() / frame.getRegionHeight();
        float spriteX = position.x + (width - spriteWidth) / 2f;
        batch.draw(frame, spriteX, position.y, spriteWidth, SPRITE_HEIGHT);
    }
    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        float startX = position.x;
        float startY = position.y;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            collisionManager.move(this, -speed * delta, 0f);
            currentDirection = Direction.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            collisionManager.move(this, speed * delta, 0f);
            currentDirection = Direction.RIGHT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            collisionManager.move(this, 0f, speed * delta);
            currentDirection = Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            collisionManager.move(this, 0f, -speed * delta);
            currentDirection = Direction.DOWN;
        }
        float distance = Vector2.dst(startX, startY, position.x, position.y);
        isMoving = distance > 0.001f;
        if (isMoving) {
            stateTime += distance / speed;
        } else {
            stateTime = 0f;
        }
        updateBounds();
        collisionManager.collectKeys(this);
    }
}
