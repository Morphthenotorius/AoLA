package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class Zombie extends Enemy {

    public Zombie(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(
            startX,
            startY,
            endX,
            endY,
            55f,
            120,
            15,
            "zombie",
            target,
            40f,
            64f,
            collisionManager,
            true
        );

        setCollisionSize(24f, 28f);

        initCombatSpecs(
            250f,
            350f,
            45f,
            2.0f
        );

        setRequiresLineOfSight(true);
    }
}
