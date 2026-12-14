package AoLA.game.entities.Abstract;

import java.util.List;

/** Describes an entity that can attack targets.
 */
public interface Attacker {
    /** Checks whether the attacker can attack.
     * @return true if the attacker can currently attack
     */
    boolean canAttack();
    /** Attempts to attack the supplied targets.
     * @param targets potential attack targets
     * @return true if at least one target is hit
     */
    boolean attack(List<? extends Living> targets);
}
