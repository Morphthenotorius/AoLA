package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class Bat extends Enemy {

    public Bat(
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
            90f,
            75,
            12,
            "bat",
            target,
            32f,
            32f,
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
