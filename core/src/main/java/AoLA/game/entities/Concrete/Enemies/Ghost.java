package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/**
 * A ghost enemy using frame-by-frame directional animations.
 *
 */
public class Ghost extends Enemy {
    private static final float VISUAL_WIDTH = 47f;
    private static final float VISUAL_HEIGHT = 47f;
    private static final float VISUAL_Y_OFFSET = 2f;

    /** Creates a Ghost enemy with a patrol route.
     * @param startX patrol start x
     * @param startY patrol start y
     * @param endX patrol end x
     * @param endY patrol end y
     * @param target player to pursue
     * @param collisionManager collision manager
     */
    public Ghost(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(startX, startY, endX, endY, 75f, 80, 12, target, 40f, 40f, collisionManager);
        setVisualBounds(VISUAL_WIDTH, VISUAL_HEIGHT, VISUAL_Y_OFFSET);
        initFolderCombat("ghost");
        initCombatSpecs(280f, 360f, 48f, 1.5f);
        setRequiresLineOfSight(true);
    }
}
