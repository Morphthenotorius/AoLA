package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
public class Ghost extends Enemy {
    public Ghost(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 75f, 80, 12, "ghost", target, 40f, 40f, collisionManager, true);
        setCollisionSize(24f, 24f);
        initCombatSpecs(280f, 360f, 48f, 1.5f);
        setRequiresLineOfSight(true);
    }
}
