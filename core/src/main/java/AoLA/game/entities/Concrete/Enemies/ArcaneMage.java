package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** An arcane mage enemy.
 */
public class ArcaneMage extends Enemy {

    /** Creates a arcane mage instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param target player targeted by the enemy
     * @param collisionManager collision and movement manager
     */
    public ArcaneMage(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 55f, 100, 20, "arcane_mage", target, 32f, 64f, collisionManager, true);
        initCombatSpecs(320f, 420f, 70f, 2.0f);
        setRequiresLineOfSight(true);
    }
    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteSize = 70f;
        batch.draw(frame, position.x + (width - spriteSize) / 2f,
            position.y, spriteSize, spriteSize);
    }

}
