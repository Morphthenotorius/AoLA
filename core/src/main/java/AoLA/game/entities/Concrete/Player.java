package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.Utilities.AttackStats;
import AoLA.game.entities.Abstract.Attacker;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.w3c.dom.css.Rect;


import java.util.List;

public class Player extends Living implements Attacker {

    private final Rectangle attackHitbox = new Rectangle();
    private final AttackStats attackStats = new AttackStats(0.35f,8f,200f);
    private final float attackRange = 45f;

    private final CollisionManager collisionManager;

    public Player(float x, float y, CollisionManager collisionManager) {
        super(new Vector2(x, y), 250f, 100,55f,80f);
        this.collisionManager = collisionManager;

        initAnimations(
            "akber.asset/akber.down",
            "akber.asset/akber.up",
            "akber.asset/akber.left",
            "akber.asset/akber.right",
            4,
            0.12f
        );
    }

    @Override
    public void updateKnockback(float delta){
        if(knockbackVelocity.len2() > 1f){
            collisionManager.move(this,knockbackVelocity.x * delta, knockbackVelocity.y * delta);
            updateBounds();
            knockbackVelocity.lerp(Vector2.Zero, 12f * delta);
        }
        else{
            knockbackVelocity.setZero();
        }
    }
    public void updateMovement(float delta){
        isMoving = false;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            isMoving |= collisionManager.move(this, -speed * delta, 0f);
            currentDirection = Direction.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            isMoving |= collisionManager.move(this, speed * delta, 0f);
            currentDirection = Direction.RIGHT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            isMoving |= collisionManager.move(this, 0f, speed * delta);
            currentDirection = Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            isMoving |= collisionManager.move(this, 0f, -speed * delta);
            currentDirection = Direction.DOWN;
        }
    }

    public void updateAttackHitbox(){
        Rectangle bounds = getBounds();
        switch(currentDirection){
            case RIGHT:
                attackHitbox.set(bounds.x + bounds.width, bounds.y, attackRange, bounds.height);
            case LEFT:
                attackHitbox.set(bounds.x - attackRange, bounds.y, attackRange, bounds.height);
                break;
            case UP:
                attackHitbox.set(bounds.x, bounds.y + bounds.height, bounds.width, attackRange);
                break;
            case DOWN:
                attackHitbox.set(bounds.x, bounds.y - attackRange, bounds.width, attackRange);
                break;
        }
    }

    @Override
    public void update(float delta) {
        attackStats.update(delta);
        updateCombatEffects(delta);
        updateMovement(delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
            takeDamage(10);
        }

        if (isMoving) {
            stateTime += delta;
        }
        else {
            stateTime = 0f;
        }

        updateBounds();
        collisionManager.collectKeys(this);
    }

    @Override
    public boolean canAttack() {
        return false;
    }

    @Override
    public boolean attack(List<? extends Living> targets) {
        return false;
    }
}
