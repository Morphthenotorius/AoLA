package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class Skeleton extends Enemy {
    public Skeleton(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 90f, 70, 10, "skeleton", target, 40f, 80f, collisionManager, true);
        setCollisionSize(24f, 28f);
        initCombatSpecs(250f,350f, 65f, 1.2f);
        setRequiresLineOfSight(true);
    }
}
