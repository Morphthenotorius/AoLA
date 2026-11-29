package AoLA.game.entities.Abstract;

import java.util.ArrayList;
import java.util.List;

public interface Attacker {
    boolean canAttack();
    boolean attack(List<? extends Living> targets);
    default boolean attack(Living target) {
        List<Living> list = new ArrayList<>();
        list.add(target);
        return attack(list);
    }
}
