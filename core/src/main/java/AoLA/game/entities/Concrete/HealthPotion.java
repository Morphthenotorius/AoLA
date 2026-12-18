package AoLA.game.entities.Concrete;

import AoLA.game.entities.Abstract.Living;
import com.badlogic.gdx.maps.objects.TextureMapObject;

import com.badlogic.gdx.math.Rectangle;
public class HealthPotion {
    public static final int DEFAULT_HEALTH_AMOUNT = 20;
    private final TextureMapObject mapObject;
    private final Rectangle bounds;
    private final int healAmount;
    private boolean collected;

    public HealthPotion(TextureMapObject mapObject, int healAmount){
        this.mapObject = mapObject;
        this.healAmount = healAmount;
        float width = mapObject.getTextureRegion().getRegionWidth() * mapObject.getScaleX();
        float height = mapObject.getTextureRegion().getRegionHeight() * mapObject.getScaleY();
        this.bounds = new Rectangle(mapObject.getX(), mapObject.getY(), width, height);
        this.collected = !mapObject.isVisible();
    }

    public boolean applyTo(Living target){
        if(collected || target == null || target.getHealth() >= target.getMaxHealth()){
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

    public boolean isCollected(){
        return collected;
    }

    public int getHealAmount(){
        return healAmount;
    }

    public Rectangle getBounds(){
        return bounds;
    }
}
