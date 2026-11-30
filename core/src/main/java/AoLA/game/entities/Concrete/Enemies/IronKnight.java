package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class IronKnight extends Enemy {

    public IronKnight(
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
            65f,
            140,
            18,
            "iron_knight",
            target,
            32f,
            64f,
            collisionManager,
            true
        );

        initCombatSpecs(
            280f,
            380f,
            65f,
            1.5f
        );
        setRequiresLineOfSight(true);
    }
}
