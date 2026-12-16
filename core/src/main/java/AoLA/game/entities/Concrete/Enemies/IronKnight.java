package AoLA.game.entities.Concrete.Enemies;

import AoLA.game.entities.Abstract.Enemy;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * An armored melee enemy using 4x4 sprite sheets.
 *
 */
public class IronKnight extends Enemy {
    private static final float SPRITE_SIZE = 70f;

    public IronKnight(
        float startX,
        float startY,
        float endX,
        float endY,
        Player target,
        CollisionManager collisionManager
    ) {
        super(startX, startY, endX, endY, 65f, 140, 18, target, 32f, 64f, collisionManager);
        initSheetCombat("iron_knight", "knight");
        initCombatSpecs(280f, 380f, 65f, 1.5f);
        setRequiresLineOfSight(true);
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(
            frame,
            position.x + (width - SPRITE_SIZE) / 2f,
            position.y,
            SPRITE_SIZE,
            SPRITE_SIZE
        );
    }
}
