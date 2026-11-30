package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class Player extends Living {
    private static final float SPRITE_HEIGHT = 78f;
    private final CollisionManager collisionManager;
    private Animation<TextureRegion>[] hurtAnimations;
    public Player(float x, float y, CollisionManager collisionManager) {
        super(new Vector2(x, y), 250f, 100, 65f, 50f);
        this.collisionManager = collisionManager;
        setCollisionSize(50f, 64f);
        initPixelWalk("animations/akber_walk_v2.png");
        hurtAnimations = createSheetAnimations(loadPixelSheet("animations/akber_hurt.png"), false);
        for (Animation<TextureRegion> animation : hurtAnimations) {
            animation.setPlayMode(Animation.PlayMode.NORMAL);
        }
    }
    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteWidth = SPRITE_HEIGHT * frame.getRegionWidth() / frame.getRegionHeight();
        float spriteX = position.x + (width - spriteWidth) / 2f;
        batch.draw(frame, spriteX, position.y, spriteWidth, SPRITE_HEIGHT);
    }
    @Override
    protected TextureRegion getCurrentFrame() {
        int direction;
        switch (currentDirection) {
            case LEFT: direction = 1; break;
            case RIGHT: direction = 2; break;
            case UP: direction = 3; break;
            default: direction = 0; break;
        }
        if (hurtTimer > 0f) {
            return hurtAnimations[direction].getKeyFrame(0.5f - hurtTimer, false);
        }
        return super.getCurrentFrame();
    }

    @Override
    public void takeDamage(int damage) {
        int previousHealth = health;
        super.takeDamage(damage);
        if (health < previousHealth) {
            hurtTimer = 0.5f;
        }
    }

    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        float startX = position.x;
        float startY = position.y;
        float moveX = 0f;
        float moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveX -= 1f;
            currentDirection = Direction.LEFT;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveX += 1f;
            currentDirection = Direction.RIGHT;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            moveY += 1f;
            currentDirection = Direction.UP;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            moveY -= 1f;
            currentDirection = Direction.DOWN;
        }
        collisionManager.move(this, moveX * speed * delta, moveY * speed * delta);
        float actualX = position.x - startX;
        float actualY = position.y - startY;
        if (Math.abs(actualX) > 0.001f && Math.abs(actualY) <= 0.001f) {
            currentDirection = actualX < 0f ? Direction.LEFT : Direction.RIGHT;
        } else if (Math.abs(actualY) > 0.001f && Math.abs(actualX) <= 0.001f) {
            currentDirection = actualY < 0f ? Direction.DOWN : Direction.UP;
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
