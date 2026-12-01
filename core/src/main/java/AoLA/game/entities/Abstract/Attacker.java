package AoLA.game.entities.Abstract;

import java.util.List;

public interface Attacker {
    boolean canAttack();
    boolean attack(List<? extends Living> targets);
}
