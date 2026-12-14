package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
/** A ghost enemy.
 */
public class Ghost extends Enemy {
    /** Creates a ghost instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param target player targeted by the enemy
     * @param collisionManager collision and movement manager
     */
    public Ghost(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 75f, 80, 12, "ghost", target, 40f, 40f, collisionManager, true);
        initCombatSpecs(280f, 360f, 48f, 1.5f);
        setRequiresLineOfSight(true);
    }
}
