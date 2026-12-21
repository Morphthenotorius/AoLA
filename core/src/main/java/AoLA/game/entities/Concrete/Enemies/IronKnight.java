package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/**
 * An armored melee enemy using 4x4 sprite sheets.
 *
 */
public class IronKnight extends Enemy {
    private static final float VISUAL_WIDTH = 74f;
    private static final float VISUAL_HEIGHT = 86f;
    private static final float VISUAL_Y_OFFSET = -2f;

    /** Creates a IronKnight enemy with a patrol route.
     * @param startX patrol start x
     * @param startY patrol start y
     * @param endX patrol end x
     * @param endY patrol end y
     * @param target player to pursue
     * @param collisionManager collision manager
     */
    public IronKnight(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(startX, startY, endX, endY, 65f, 140, 18, target, 32f, 64f, collisionManager);
        setVisualBounds(VISUAL_WIDTH, VISUAL_HEIGHT, VISUAL_Y_OFFSET);
        initSheetCombat("iron_knight", "knight");
        initCombatSpecs(280f, 380f, 65f, 1.5f);
        setRequiresLineOfSight(true);
    }
}
