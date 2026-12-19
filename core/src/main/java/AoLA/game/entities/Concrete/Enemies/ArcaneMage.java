package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/** An arcane mage enemy.
 */
public class ArcaneMage extends Enemy {
    private static final float VISUAL_WIDTH = 72f;
    private static final float VISUAL_HEIGHT = 72f;
    private static final float VISUAL_Y_OFFSET = -1f;

    public ArcaneMage(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 55f, 100, 20, target, 32f, 64f, collisionManager);
        setVisualBounds(VISUAL_WIDTH, VISUAL_HEIGHT, VISUAL_Y_OFFSET);
        initSheetCombat("arcane_mage", "mage");
        initCombatSpecs(320f, 420f, 70f, 2.0f);
        setRequiresLineOfSight(true);
    }
}
