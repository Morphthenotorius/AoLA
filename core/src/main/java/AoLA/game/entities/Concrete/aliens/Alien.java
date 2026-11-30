package AoLA.game.entities.Concrete.aliens;

/** Describes one selectable transformation and its sprite sheet. */
public abstract class Alien {
    /** @return all forms supported by the watch */
    public static Alien[] all() {
        return new Alien[] {new AlienX(), new Heatblast(), new WayBig(), new Rath(),
            new Ghostfreak(), new Feedback(), new Diamondhead(), new Xlr8(), new Blitzwolfer(), new BigChill()};
    }

    /** @return display name of this form */
    public abstract String getName();
    /** @return internal asset path for its walking sprites */
    public abstract String getSpritePath();
}
