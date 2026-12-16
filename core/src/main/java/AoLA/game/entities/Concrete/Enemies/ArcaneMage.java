package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** An arcane mage enemy.
 */
public class ArcaneMage extends Enemy {

    public ArcaneMage(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 55f, 100, 20, target, 32f, 64f, collisionManager);
        initSheetCombat("arcane_mage", "mage");
        initCombatSpecs(320f, 420f, 70f, 2.0f);
        setRequiresLineOfSight(true);
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteSize = 70f;
        batch.draw(frame, position.x + (width - spriteSize) / 2f, position.y, spriteSize, spriteSize);
    }
}
