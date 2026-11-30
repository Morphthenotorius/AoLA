
package AoLA.game.managers;

import AoLA.game.entities.Abstract.Living;
import AoLA.game.rules.GameRules;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class CollisionManager {
    private static final float CORNER_PADDING = 1f;
    private final MazeMap maze;
    private final GameRules gameRules;
    private final Runnable onKeyCollected;
    public CollisionManager(MazeMap maze, GameRules gameRules, Runnable onKeyCollected) {
        this.maze = maze;
        this.gameRules = gameRules;
        this.onKeyCollected = onKeyCollected;
    }
    public boolean move(Living character,float amountX, float amountY){
        Vector2 position = character.getPosition();
        float startX =position.x;
        float startY = position.y;
        if (canStandAt(character, position.x + amountX, position.y)) {
            position.x+= amountX;
        }
        if (canStandAt(character, position.x, position.y + amountY)) {
            position.y += amountY;
        }
        character.setPosition(position);
        return position.x != startX || position.y != startY;
    }
    public boolean hasLineOfSight(Living first, Living second) {
        float startX = first.getPosition().x + first.getWidth() / 2f;
        float startY = first.getPosition().y + first.getHeight() / 2f;

        float endX = second.getPosition().x + second.getWidth() / 2f;
        float endY = second.getPosition().y + second.getHeight() / 2f;

        int startCol = maze.worldToCol(startX);
        int startRow = maze.worldToRow(startY);
        int endCol = maze.worldToCol(endX);
        int endRow = maze.worldToRow(endY);

        int steps = Math.max(Math.abs(endCol - startCol), Math.abs(endRow - startRow)) * 4;

        for (int i = 1; i < steps; i++) {
            float progress = (float) i / steps;
            float checkX = startX + (endX - startX) * progress;
            float checkY = startY + (endY - startY) * progress;
            if (maze.isWall(checkX, checkY)) {
                return false;
            }
        }
        return true;
    }
    public void collectKeys(Living character) {
        MapLayer keysLayer = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        Rectangle characterBounds = new Rectangle(character.getPosition().x, character.getPosition().y, character.getWidth(), character.getHeight());
        for (MapObject key : keysLayer.getObjects()) {
            Integer keyId = key.getProperties().get("keyId", Integer.class);
            if (keyId == null || !key.isVisible() || !(key instanceof TextureMapObject)) {
                continue;
            }
            TextureMapObject tileKey = (TextureMapObject) key;
            float keyWidth = tileKey.getTextureRegion().getRegionWidth() * tileKey.getScaleX();
            float keyHeight = tileKey.getTextureRegion().getRegionHeight() * tileKey.getScaleY();
            Rectangle keyBounds = new Rectangle(tileKey.getX(), tileKey.getY(), keyWidth, keyHeight);
            if (characterBounds.overlaps(keyBounds) && gameRules.collectKey(keyId)) {
                key.setVisible(false);
                openUnlockedDoors();
                onKeyCollected.run();
            }
        }
    }
    public int collectCoins(Living character) {
        MapLayer coinsLayer = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        Rectangle characterBounds = new Rectangle(
            character.getPosition().x,
            character.getPosition().y,
            character.getWidth(),
            character.getHeight()
        );

        int collectedCoins = 0;
        for (MapObject coin : coinsLayer.getObjects()) {
            if (!coin.isVisible() || !(coin instanceof TextureMapObject) || coin.getProperties().containsKey("keyId")) {
                continue;
            }
            TextureMapObject tileCoin = (TextureMapObject) coin;
            float coinWidth = tileCoin.getTextureRegion().getRegionWidth() * tileCoin.getScaleX();
            float coinHeight = tileCoin.getTextureRegion().getRegionHeight() * tileCoin.getScaleY();
            Rectangle coinBounds = new Rectangle(tileCoin.getX(), tileCoin.getY(), coinWidth, coinHeight);
            if (characterBounds.overlaps(coinBounds)) {
                coin.setVisible(false);
                collectedCoins++;
            }
        }
        return collectedCoins;
    }
    private void openUnlockedDoors() {
        MapLayer doorsLayer = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);
        for (MapObject door : doorsLayer.getObjects()) {
            Integer doorKeyId = door.getProperties().get("keyId", Integer.class);
            if (doorKeyId != null && gameRules.isDoorUnlocked(doorKeyId) && door instanceof RectangleMapObject) {
                Rectangle doorBounds = ((RectangleMapObject) door).getRectangle();
                maze.openDoor(doorBounds);
            }
        }
    }
    private boolean canStandAt(Living character, float x, float y) {
        int firstColumn = maze.worldToCol(x + CORNER_PADDING);
        int lastColumn = maze.worldToCol(x + character.getCollisionWidth() - CORNER_PADDING);
        int firstRow = maze.worldToRow(y + CORNER_PADDING);
        int lastRow = maze.worldToRow(y + character.getCollisionHeight() - CORNER_PADDING);
        for (int column = firstColumn; column <= lastColumn; column++) {
            for (int row = firstRow; row <= lastRow; row++) {
                if (maze.isWallTile(column, row)) {
                    return false;
                }
            }
        }
        return !overlapsLockedDoor(character, x, y);
    }
    private boolean overlapsLockedDoor(Living character, float x, float y) {
        MapLayer doorsLayer = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);
        Rectangle characterBounds = new Rectangle(x, y, character.getCollisionWidth(), character.getCollisionHeight()
        );
        for (MapObject door : doorsLayer.getObjects()) {
            Integer keyId = door.getProperties().get("keyId", Integer.class);
            if (keyId == null || gameRules.isDoorUnlocked(keyId) || !(door instanceof RectangleMapObject)) {
                continue;
            }
            Rectangle doorBounds = ((RectangleMapObject) door).getRectangle();
            if (characterBounds.overlaps(doorBounds)) {
                return true;
            }
        }
        return false;
    }
}
