package AoLA.game.entities.Concrete;

import AoLA.game.entities.Abstract.Living;
import com.badlogic.gdx.maps.objects.TextureMapObject;

import com.badlogic.gdx.math.Rectangle;
/** A collectible that restores health when touched. */
public class HealthPotion {
    /** Default health restored by a potion. */
    public static final int DEFAULT_HEALTH_AMOUNT = 20;
    private final TextureMapObject mapObject;
    private final Rectangle bounds;
    private final int healAmount;
    private boolean collected;

    /** Creates a potion from a map object.
     * @param mapObject visual map object
     * @param healAmount health restored on collection
     */
    public HealthPotion(TextureMapObject mapObject, int healAmount){
        this.mapObject = mapObject;
        this.healAmount = healAmount;
        float width = mapObject.getTextureRegion().getRegionWidth() * mapObject.getScaleX();
        float height = mapObject.getTextureRegion().getRegionHeight() * mapObject.getScaleY();
        this.bounds = new Rectangle(mapObject.getX(), mapObject.getY(), width, height);
        this.collected = !mapObject.isVisible();
    }

    /** Applies this potion to an overlapping target once.
     * @param target entity that may collect the potion
     * @return true if the potion was collected
     */
    public boolean applyTo(Living target){
        if(collected || target == null){
            return false;
        }
        if(!bounds.overlaps(target.getBounds())){
            return false;
        }

        target.setHealth(target.getHealth() + healAmount);
        collected = true;
        mapObject.setVisible(false);
        return true;
    }

    /** Checks whether this potion has been collected.
     * @return true after collection
     */
    public boolean isCollected(){
        return collected;
    }

    /** Returns the configured healing amount.
     * @return health restored on collection
     */
    public int getHealAmount(){
        return healAmount;
    }

    /** Returns the potion collision rectangle.
     * @return world-space pickup bounds
     */
    public Rectangle getBounds(){
        return bounds;
    }
}
