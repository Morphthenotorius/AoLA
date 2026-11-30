package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class Goblin extends Enemy {

    public Goblin(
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
            85f,
            90,
            15,
            "goblin",
            target,
            32f,
            64f,
            collisionManager,
            true
        );

        initCombatSpecs(
            320f,
            420f,
            45f,
            1.2f
        );
        setRequiresLineOfSight(true);
    }
}
