package AoLA.game.entities.Abstract;

import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

/** Creates enemy instances for map spawn points.
 * @param <T> enemy type created by this factory
 */
public interface EnemyFactory<T extends Enemy> {

    /** Creates an enemy at the supplied patrol positions.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param target player targeted by the enemy
     * @param collisionManager collision and movement manager
     * @return the newly created enemy
     */
    T create(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    );
}
