package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** An armoured knight enemy.
 */
public class IronKnight extends Enemy {

    /** Creates a iron knight instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param target player targeted by the enemy
     * @param collisionManager collision and movement manager
     */
    public IronKnight(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(
            startX,
            startY,
            endX,
            endY,
            65f,
            140,
            18,
            "iron_knight",
            target,
            32f,
            64f,
            collisionManager,
            true
        );

        initCombatSpecs(
            280f,
            380f,
            65f,
            1.5f
        );
        setRequiresLineOfSight(true);
    }
    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteSize = 70f;
        batch.draw(frame, position.x + (width - spriteSize) / 2f,
            position.y, spriteSize, spriteSize);
    }

}
