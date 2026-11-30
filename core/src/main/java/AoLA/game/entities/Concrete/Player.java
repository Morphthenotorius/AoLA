package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;

public class Player extends Living {
    private static final float SPRITE_HEIGHT = 78f;
    private final CollisionManager collisionManager;
    private final Animation<TextureRegion>[][] attackAnimations;
    private boolean attacking;
    private float attackTime;
    private int attackIndex;
    private int nextAttackIndex;
    private boolean strikePending;
    private boolean strikeTriggered;
    private Animation<TextureRegion>[] hurtAnimations;
    public Player(float x, float y, CollisionManager collisionManager) {
        super(new Vector2(x, y), 250f, 100, 65f, 50f);
        this.collisionManager = collisionManager;
        setCollisionSize(50f, 64f);
        initPixelWalk("animations/akber_walk_v2.png");
        initDiagonalWalk("animations/akber_diagonal_walk.png", true);
        attackAnimations = loadAttacks();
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
    @SuppressWarnings("unchecked")
    private Animation<TextureRegion>[][] loadAttacks() {
        String[] directions = {"down", "left", "right", "up"};
        Animation<TextureRegion>[][] result = (Animation<TextureRegion>[][]) new Animation<?>[4][];
        for (int i = 0; i < directions.length; i++) {
            Texture sheet = loadPixelSheet("animations/akber_" + directions[i] + "_attacks.png");
            result[i] = createSheetAnimations(sheet, false);
            for (Animation<TextureRegion> animation : result[i]) {
                animation.setPlayMode(Animation.PlayMode.NORMAL);
            }
        }
        return result;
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
        if (attacking) return attackAnimations[direction][attackIndex].getKeyFrame(attackTime, false);
        return super.getCurrentFrame();
    }

    @Override
    public void takeDamage(int damage) {
        int previousHealth = health;
        super.takeDamage(damage);
        if (health < previousHealth) {
            hurtTimer = 0.5f;
            attacking = false;
            strikePending = false;
        }
    }

    /** Returns and clears the pending impact event for the current attack. */
    public boolean consumeStrike() {
        boolean result = strikePending;
        strikePending = false;
        return result;
    }

    /** Returns a strike area directly in front of the player. */
    public Rectangle getStrikeBounds() {
        float x = position.x + collisionWidth / 2f;
        float y = position.y + collisionHeight / 2f;
        switch (currentDirection) {
            case LEFT: return new Rectangle(x - 70f, y - 32f, 70f, 64f);
            case RIGHT: return new Rectangle(x, y - 32f, 70f, 64f);
            case UP: return new Rectangle(x - 32f, y, 64f, 70f);
            default: return new Rectangle(x - 32f, y - 70f, 64f, 70f);
        }
    }

    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        if (!attacking && hurtTimer <= 0f && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            attacking = true;
            attackTime = 0f;
            strikeTriggered = false;
            strikePending = false;
            attackIndex = nextAttackIndex;
            nextAttackIndex = (nextAttackIndex + 1) % 4;
        }
        if (attacking) {
            attackTime += delta;
            if (!strikeTriggered && attackTime >= 0.42f) {
                strikeTriggered = true;
                strikePending = true;
            }
            if (attackTime >= 0.56f) attacking = false;
            isMoving = false;
            collisionManager.collectKeys(this);
            return;
        }
        float startX = position.x;
        float startY = position.y;
        float moveX = 0f;
        float moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveX -= 1f;
            currentDirection = Direction.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveX += 1f;
            currentDirection = Direction.RIGHT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            moveY += 1f;
            currentDirection = Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            moveY -= 1f;
            currentDirection = Direction.DOWN;
        }
        if (moveX != 0f && moveY != 0f) {
            float diagonalScale = (float) (1.0 / Math.sqrt(2.0));
            moveX *= diagonalScale;
            moveY *= diagonalScale;
        }
        collisionManager.move(this, moveX * speed * delta, moveY * speed * delta);
        float actualX = position.x - startX;
        float actualY = position.y - startY;
        updateDiagonalDirection(actualX, actualY);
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
