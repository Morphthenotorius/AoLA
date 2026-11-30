package AoLA.game.entities.Concrete;

import AoLA.game.managers.CollisionManager;

public class AlienTestPlayer extends Player {
    public AlienTestPlayer(float x, float y, CollisionManager collisionManager, String spritePath) {
        super(x, y, collisionManager);
        initPixelWalk(spritePath);
    }
}
