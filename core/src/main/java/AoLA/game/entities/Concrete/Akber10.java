package AoLA.game.entities.Concrete;

import AoLA.game.entities.Concrete.aliens.*;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Akber10 extends Player {
    private final Alien[] aliens = Alien.all();
    private final Map<String, Animation<TextureRegion>[]> animationCache = new HashMap<>();
    private final Random random = new Random();
    private Animation<TextureRegion>[] activation;
    private Animation<TextureRegion>[] formAnimations;
    private float activationTime = -1f;
    private float formTime;
    private float cooldown;

    public Akber10(float x, float y, CollisionManager collisionManager) {
        super(x, y, collisionManager);
        if (Gdx.files.internal("akber10/akber10.png").exists()) initPixelWalk("akber10/akber10.png");
        if (Gdx.files.internal("akber10/activation.png").exists()) {
            activation = createSheetAnimations(loadPixelSheet("akber10/activation.png"), false);
        }
    }
    @Override public void update(float delta) {
        cooldown = Math.max(0f, cooldown - delta);
        if (activationTime >= 0f) {
            activationTime += delta;
            updateCombatEffects(delta);
            isMoving = false;
            if (activationTime >= 0.56f) {
                activationTime = -1f;
                ArrayList<Alien> available = new ArrayList<>();
                for (Alien alien : aliens) {
                    if (Gdx.files.internal(alien.getSpritePath()).exists()) available.add(alien);
                }
                if (!available.isEmpty()) {
                    Alien alien = available.get(random.nextInt(available.size()));
                    formAnimations = animationCache.get(alien.getSpritePath());
                    if (formAnimations == null) {
                        formAnimations = createSheetAnimations(loadPixelSheet(alien.getSpritePath()), false);
                        animationCache.put(alien.getSpritePath(), formAnimations);
                    }
                    formTime = 15f;
                    stateTime = 0f;
                } else {
                    cooldown = 1f;
                }
            }
            return;
        }
        if (formAnimations != null) {
            formTime -= delta;
            if (formTime <= 0f) { formAnimations = null; cooldown = 8f; }
        } else if (cooldown <= 0f && Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            activationTime = 0f;
            isMoving = false;
            return;
        }
        super.update(delta);
    }
    @Override protected TextureRegion getCurrentFrame() {
        int row;
        switch (currentDirection) {
            case LEFT: row = 1; break;
            case RIGHT: row = 2; break;
            case UP: row = 3; break;
            default: row = 0;
        }
        if (activationTime >= 0f && activation != null) return activation[row].getKeyFrame(activationTime, false);
        if (formAnimations != null) return formAnimations[row].getKeyFrame(isMoving ? stateTime : 0f, isMoving);
        return super.getCurrentFrame();
    }
}
