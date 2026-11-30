package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Mummy extends Enemy {
    public Mummy(float startX, float startY, float endX, float endY, Player target, CollisionManager collisionManager) {
        super(startX, startY, endX, endY, 75f, 95, 12, "mummy", target,65f,75f, collisionManager);
        initPixelWalk("animations/mummy_walk_v2.png");
        initMummyAttacks();
        initHurtSheet("animations/mummy_hurt.png");
        initCombatSpecs(300f, 400f, 60f, 1.7f);
        setRequiresLineOfSight(true);
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteHeight = 76f;
        float spriteWidth = spriteHeight * frame.getRegionWidth() / frame.getRegionHeight();
        batch.draw(frame, position.x + (width - spriteWidth) / 2f, position.y, spriteWidth, spriteHeight);
    }
}
