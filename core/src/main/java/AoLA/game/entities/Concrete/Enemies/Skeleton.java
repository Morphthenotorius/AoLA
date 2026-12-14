package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/** A skeleton enemy.
 */
public class Skeleton extends Enemy {
    /** Creates a skeleton instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param target player targeted by the enemy
     * @param collisionManager collision and movement manager
     */
    public Skeleton(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 90f, 70, 10, "skeleton", target, 40f, 80f, collisionManager, true);
        initCombatSpecs(250f,350f, 65f, 1.2f);
        setRequiresLineOfSight(true);
    }
}
