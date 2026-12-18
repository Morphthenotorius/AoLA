package AoLA.game.entities.Concrete;

import AoLA.game.entities.components.CharacterVisualConfig;
import AoLA.game.input.LibGdxPlayerInput;
import AoLA.game.input.PlayerInput;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Playable direct-selection form used to test an alien. */
public class AlienTestPlayer extends Player {
    private final Animation<TextureRegion>[] attacks;

    /** Creates an alien test player instance.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     * @param spritePath sprite sheet asset path
     */
    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, String spritePath) {
        this(x, y, collisionManager, new LibGdxPlayerInput(), spritePath);
    }

    /** Creates an alien test player instance with custom input.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     * @param input player input source
     * @param spritePath sprite sheet asset path
     */
    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, PlayerInput input, String spritePath) {
        super(x, y, collisionManager, input, CharacterVisualConfig.alien(spritePath), false);
        attacks = loadAlienAttacks(spritePath);
    }

    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        return attacks[direction];
    }
}
