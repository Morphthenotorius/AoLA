package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/**
 * A fast melee skeleton enemy using frame-by-frame directional animations.
 *
 */
public class Skeleton extends Enemy {

    public Skeleton(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(startX, startY, endX, endY, 90f, 70, 10, target, 40f, 80f, collisionManager);
        initFolderCombat("skeleton");
        initCombatSpecs(250f, 350f, 65f, 1.2f);
        setRequiresLineOfSight(true);
    }
}
