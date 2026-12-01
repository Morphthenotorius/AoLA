package AoLA.game.entities.Concrete;

import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class AlienTestPlayer extends Player {
    private final Animation<TextureRegion>[] attacks;

    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, String spritePath) {
        super(x, y, collisionManager, false);
        initPixelWalk(spritePath);
        attacks = loadAlienAttacks(spritePath);
    }

    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        return attacks[direction];
    }
}
