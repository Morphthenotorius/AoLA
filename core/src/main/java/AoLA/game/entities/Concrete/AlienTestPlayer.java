package AoLA.game.entities.Concrete;

import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class AlienTestPlayer extends Player {
    private final Animation<TextureRegion>[] attacks;
    private final String portraitPath;

    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, String spritePath) {
        super(x, y, collisionManager, false);
        portraitPath = spritePath.replace("akber10/", "hud/portraits/");
        initPixelWalk(spritePath);
        initIdleSheet(spritePath.substring(0, spritePath.lastIndexOf('.')) + "_idle.png");
        initHurtSheet(spritePath.substring(0, spritePath.lastIndexOf('.')) + "_hurt.png");
        attacks = loadAlienAttacks(spritePath);
    }

    @Override public String getHudPortraitPath() { return portraitPath; }

    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        return attacks[direction];
    }
}
