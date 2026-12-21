package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/**
 * A fast melee skeleton enemy using frame-by-frame directional animations.
 *
 */
public class Skeleton extends Enemy {
    private static final float VISUAL_WIDTH = 42f;
    private static final float VISUAL_HEIGHT = 84f;
    private static final float VISUAL_Y_OFFSET = -1f;

    /** Creates a Skeleton enemy with a patrol route.
     * @param startX patrol start x
     * @param startY patrol start y
     * @param endX patrol end x
     * @param endY patrol end y
     * @param target player to pursue
     * @param collisionManager collision manager
     */
    public Skeleton(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(startX, startY, endX, endY, 90f, 70, 10, target, 40f, 80f, collisionManager);
        setVisualBounds(VISUAL_WIDTH, VISUAL_HEIGHT, VISUAL_Y_OFFSET);
        initFolderCombat("skeleton");
        initCombatSpecs(250f, 350f, 65f, 1.2f);
        setRequiresLineOfSight(true);
    }
}
