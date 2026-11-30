package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

public class ArcaneMage extends Enemy {

    public ArcaneMage(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 55f, 100, 20, "arcane_mage", target, 32f, 64f, collisionManager, true);
        initCombatSpecs(320f, 420f, 70f, 2.0f);
        setRequiresLineOfSight(true);
    }
}
