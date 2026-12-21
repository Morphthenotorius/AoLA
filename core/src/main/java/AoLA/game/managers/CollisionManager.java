
package AoLA.game.managers;

import AoLA.game.entities.Abstract.Living;
import AoLA.game.entities.Concrete.HealthPotion;
import AoLA.game.rules.GameRules;
import AoLA.game.world.MazeMap;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Handles movement, line of sight and interactions with map objects.
 */
public class CollisionManager {
    private static final float WALL_PADDING_X = 5f;
    private static final float WALL_PADDING_Y = 2f;

    private final MazeMap maze;
    private final GameRules gameRules;
    private final Runnable onKeyCollected;
    /** Creates a collision manager instance.
     * @param maze current maze
     * @param gameRules current game rules
     * @param onKeyCollected callback invoked when a key is collected
     */
    public CollisionManager(MazeMap maze, GameRules gameRules, Runnable onKeyCollected) {
        this.maze = maze;
        this.gameRules = gameRules;
        this.onKeyCollected = onKeyCollected;
    }
    /** Attempts to move an entity while respecting wall and door collisions.
     * @param character entity affected by this operation
     * @param amountX requested horizontal movement
     * @param amountY requested vertical movement
     * @return true if the entity changed position
     */
    public boolean move(Living character,float amountX, float amountY){
        Vector2 position = character.getPosition();
        float startX = position.x;
        float startY = position.y;

        position.x += findMaxMove(character,position.x,position.y,amountX,true);
        position.y += findMaxMove(character,position.x, position.y, amountY,false);

        character.setPosition(position);
        return position.x != startX || position.y != startY;
    }

    private float findMaxMove(Living character, float x, float y, float amount, boolean horizontal){
        float targetX;
        float targetY;
        if(amount == 0f){
            return 0f;
        }
        if(horizontal){
            targetX = x + amount;
            targetY = y;
        }

        else{
            targetX = x;
            targetY = y + amount;
        }

        if(canStandAt(character,targetX,targetY)){
            return amount;
        }

        if(!canStandAt(character,x,y)){
            return 0f;
        }

        float safe = 0f;
        float blocked = amount;

        for(int i = 0;i < 8; i++){
            float mid = (safe + blocked) * 0.5f;

            float testX;
            float testY;

            if(horizontal){
                testX = x + mid;
                testY = y;
            }
            else{
                testX = x;
                testY = y+ mid;
            }

            if(canStandAt(character,testX,testY)){
                safe = mid;
            }

            else{
                blocked = mid;
            }
        }

        return safe;
    }

    /** Has line of sight.
     * @param first first entity
     * @param second second entity
     * @return true if no wall blocks the segment between the entities
     */
    /** Checks whether walls or closed doors block the view.
     * @param first first entity
     * @param second second entity
     * @return true if the view is clear
     */
    public boolean hasLineOfSight(Living first, Living second) {
        float startX = first.getCenterX();
        float startY = first.getCenterY();

        float endX = second.getCenterX();
        float endY = second.getCenterY();

        int startCol = maze.worldToCol(startX);
        int startRow = maze.worldToRow(startY);
        int endCol = maze.worldToCol(endX);
        int endRow = maze.worldToRow(endY);

        int steps = Math.max(
            1,
            Math.max(Math.abs(endCol - startCol),
                Math.abs(endRow - startRow)) * 4
        );

        for (int i = 1; i < steps; i++) {
            float progress = (float) i / steps;
            float checkX = startX + (endX - startX) * progress;
            float checkY = startY + (endY - startY) * progress;

            if (maze.isWall(checkX, checkY)) {
                return false;
            }
        }

        MapLayer doors = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);

        Vector2 start = new Vector2(startX, startY);
        Vector2 end = new Vector2(endX, endY);
        if (doors != null) {
            for (MapObject door : doors.getObjects()) {Integer keyId = door.getProperties().get("keyId", Integer.class);

                if (keyId == null || !(door instanceof RectangleMapObject)) {
                    continue;
                }
                Rectangle bounds = ((RectangleMapObject) door).getRectangle();

                if (doorBlocks(keyId, bounds) && Intersector.intersectSegmentRectangle(start, end, bounds)) {
                    return false;
                }
            }
        }
        return true;
    }
    /** Checks whether an attack is unobstructed by walls and locked doors.
     * @param attacker attacking entity
     * @param target player targeted by the enemy
     * @return true if no wall or locked door blocks the attack
     */
    public boolean canReachWithAttack(Living attacker, Living target) {
        if (!hasLineOfSight(attacker, target)) {
            return false;
        }
        MapLayer doors = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);
        Vector2 start = attacker.getBounds().getCenter(new Vector2());
        Vector2 end = target.getBounds().getCenter(new Vector2());
        for (MapObject door : doors.getObjects()) {
            Integer keyId = door.getProperties().get("keyId", Integer.class);
            if (keyId != null && door instanceof RectangleMapObject
                && doorBlocks(keyId, ((RectangleMapObject) door).getRectangle())
                && Intersector.intersectSegmentRectangle(start, end, ((RectangleMapObject) door).getRectangle())) {
                return false;
            }
        }
        return true;
    }
    /** Restores collected key visibility and opens unlocked doors.
     */
    public void restoreCollectedKeys() {
        MapLayer layer = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        for (MapObject key : layer.getObjects()) {
            Integer id = key.getProperties().get("keyId", Integer.class);
            if (id != null && key instanceof TextureMapObject && gameRules.isDoorUnlocked(id)) {
                key.setVisible(false);
            }
        }
        openUnlockedDoors(false);
    }

    /** Collects keys touched by the character and unlocks matching doors.
     * @param character entity affected by this operation
     */
    public void collectKeys(Living character) {
        MapLayer keysLayer = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        Rectangle characterBounds = character.getBounds();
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
                openUnlockedDoors(true);
                onKeyCollected.run();
            }
        }
    }

    /** Applies collected health potions to the overlapping entity.
     * @param character entity that may collect potions
     */
    public void collectHealthPotions(Living character) {
        for (HealthPotion potion : maze.getHealthPotions()) {
            potion.applyTo(character);
        }
    }
    /** Collects visible coins touched by the character.
     * @param character entity affected by this operation
     * @return number of coins collected
     */
    public int collectCoins(Living character) {
        MapLayer coinsLayer = maze.getMap().getLayers().get(MazeMap.KEYS_OBJECT_LAYER);
        Rectangle characterBounds = character.getBounds();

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
    private void openUnlockedDoors(boolean animate) {
        MapLayer doorsLayer = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);
        for (MapObject door : doorsLayer.getObjects()) {
            Integer doorKeyId = door.getProperties().get("keyId", Integer.class);
            if (doorKeyId != null && gameRules.isDoorUnlocked(doorKeyId) && door instanceof RectangleMapObject) {
                Rectangle doorBounds = ((RectangleMapObject) door).getRectangle();
                if (animate) {
                    maze.startDoorOpening(doorBounds);
                } else {
                    maze.openDoor(doorBounds);
                }
            }
        }
    }
    private boolean canStandAt(Living character, float x, float y) {
        Rectangle feet = character.getBounds();
        float left = x + (character.getWidth() - feet.width) / 2f;
        float padX = Math.min(WALL_PADDING_X, feet.width * 0.25f);
        float padY = Math.min(WALL_PADDING_Y, feet.height * 0.25f);

        int firstColumn = maze.worldToCol(left + padX);
        int lastColumn = maze.worldToCol(left + feet.width - padX);
        int firstRow = maze.worldToRow(y + padY);
        int lastRow = maze.worldToRow(y + feet.height - padY);

        for (int column = firstColumn; column <= lastColumn; column++) {
            for (int row = firstRow; row <= lastRow; row++) {
                if (maze.isWallTile(column, row)) {
                    return false;
                }
            }
        }
        return !overlapsLockedDoor(left, y, feet.width, feet.height);
    }
    private boolean doorBlocks(int keyId, Rectangle bounds) {
        return !gameRules.isDoorUnlocked(keyId) || maze.isDoorOpening(bounds);
    }

    private boolean overlapsLockedDoor(float x, float y, float width, float height) {
        MapLayer doorsLayer = maze.getMap().getLayers().get(MazeMap.DOORS_OBJECT_LAYER);
        Rectangle characterBounds = new Rectangle(x, y, width, height);
        for (MapObject door : doorsLayer.getObjects()) {
            Integer keyId = door.getProperties().get("keyId", Integer.class);
            if (keyId == null || !(door instanceof RectangleMapObject)) {
                continue;
            }
            Rectangle doorBounds = ((RectangleMapObject) door).getRectangle();
            if (doorBlocks(keyId, doorBounds) && characterBounds.overlaps(doorBounds)) {
                return true;
            }
        }
        return false;
    }
}
