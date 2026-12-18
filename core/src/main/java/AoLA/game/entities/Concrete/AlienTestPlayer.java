package AoLA.game.entities.Concrete;

import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Playable direct-selection form used to test an alien.
 */
public class AlienTestPlayer extends Player {
    private final Animation<TextureRegion>[] attacks;
    private final String portraitPath;

    /** Creates a alien test player instance.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     * @param spritePath sprite sheet asset path
     */
    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, String spritePath) {
        super(x, y, collisionManager, false);
        portraitPath = spritePath.replace("Akber_V/", "hud/portraits/");
        initPixelWalk(spritePath);
        initIdleSheet(spritePath.substring(0, spritePath.lastIndexOf('.')) + "_idle.png");
        initHurtSheet(spritePath.substring(0, spritePath.lastIndexOf('.')) + "_hurt.png");
        attacks = loadAlienAttacks(spritePath);
    }

    @Override
    public String getHudPortraitPath() {
        return portraitPath;
    }

    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        return attacks[direction];
    }

}
