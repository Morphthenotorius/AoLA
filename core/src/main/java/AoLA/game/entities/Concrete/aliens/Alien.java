package AoLA.game.entities.Concrete.aliens;

/** Describes one selectable transformation and its sprite sheet. */
public abstract class Alien {
    /** Creates a Alien instance. */
    public Alien() { }

    /** Returns all forms supported by the watch.
     * @return available forms
     */
    public static Alien[] all() {
        return new Alien[] {new AlphaAlien(), new Embercore(), new Fangrage(), new Rushclaw(), new Howlstrike()};
    }

    /** Maps saved paths from previous names to the current form assets.
     * @param path previously saved sprite path, or null
     * @return current sprite path, or null if the form is no longer available
     */
    public static String restoreSpritePath(String path) {
        if (path == null) return null;
        String file = path.substring(path.lastIndexOf('/') + 1);
        switch (file) {
            case "alien_x.png": file = "AlphaAlien.png"; break;
            case "heatblast.png": file = "Embercore.png"; break;
            case "rath.png": file = "Fangrage.png"; break;
            case "xlr8.png": file = "Rushclaw.png"; break;
            case "blitzwolfer.png": file = "Howlstrike.png"; break;
            default: break;
        }
        for (Alien alien : all()) {
            String current = alien.getSpritePath();
            if (current.endsWith("/" + file)) return current;
        }
        return null;
    }

    /** Returns the display name of this form.
     * @return display name
     */
    public abstract String getName();
    /** Returns the walking sprite asset path.
     * @return internal asset path
     */
    public abstract String getSpritePath();
}
