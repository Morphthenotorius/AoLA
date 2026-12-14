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

/** Player character that can transform into a randomly selected form.
 */
public class Akber_V extends Player {
    private final Alien[] aliens = Alien.all();
    private final Map<String, Animation<TextureRegion>[]> animationCache = new HashMap<>();
    private final Map<String, Animation<TextureRegion>[]> attackCache = new HashMap<>();
    private Animation<TextureRegion>[] formAttacks;
    private final Random random = new Random();
    private Animation<TextureRegion>[] activation;
    private Animation<TextureRegion>[] formAnimations;
    private Animation<TextureRegion>[] formIdle;
    private Animation<TextureRegion>[] formHurt;
    private final Map<String, Animation<TextureRegion>[]> idleCache = new HashMap<>();
    private final Map<String, Animation<TextureRegion>[]> hurtCache = new HashMap<>();
    private float activationTime = -1f;
    private float formTime;
    private float cooldown;
    private String formPortraitPath;

    /** Creates a akber_v instance.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     */
    public Akber_V(float x, float y, CollisionManager collisionManager) {
        super(x, y, collisionManager);
        if (Gdx.files.internal("Akber_V/Akber_V.png").exists()) initPixelWalk("Akber_V/Akber_V.png");
        initIdleSheet("Akber_V/Akber_V_idle.png");
        initHurtSheet("Akber_V/Akber_V_hurt.png");
        if (Gdx.files.internal("Akber_V/activation.png").exists()) {
            activation = createSheetAnimations(loadPixelSheet("Akber_V/activation.png"), false);
        }
    }
    @Override
    public boolean canAttack() {
        return activationTime < 0f && super.canAttack();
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
                    formPortraitPath = alien.getSpritePath().replace("Akber_V/", "hud/portraits/");
                    formAnimations = animationCache.get(alien.getSpritePath());
                    if (formAnimations == null) {
                        formAnimations = createSheetAnimations(loadPixelSheet(alien.getSpritePath()), false);
                        animationCache.put(alien.getSpritePath(), formAnimations);
                    }
                    String idlePath = alien.getSpritePath().replace(".png", "_idle.png");
                    formIdle = idleCache.get(idlePath);
                    if (formIdle == null && Gdx.files.internal(idlePath).exists()) {
                        formIdle = createSheetAnimations(loadPixelSheet(idlePath), false);
                        for (Animation<TextureRegion> animation : formIdle) animation.setFrameDuration(0.24f);
                        idleCache.put(idlePath, formIdle);
                    }
                    String hurtPath = alien.getSpritePath().replace(".png", "_hurt.png");
                    formHurt = hurtCache.get(hurtPath);
                    if (formHurt == null) {
                        formHurt = loadHurtSheet(hurtPath);
                        if (formHurt != null) hurtCache.put(hurtPath, formHurt);
                    }
                    formAttacks = attackCache.computeIfAbsent(alien.getSpritePath(), this::loadAlienAttacks);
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
            if (formTime <= 0f) {
                cancelAttack();
                formAnimations = null;
                formIdle = null;
                formHurt = null;
                formPortraitPath = null;
                formAttacks = null;
                cooldown = 8f;
            }
        } else if (cooldown <= 0f && Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            cancelAttack();
            activationTime = 0f;
            isMoving = false;
            return;
        }
        super.update(delta);
    }
    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        return formAttacks == null ? super.selectAttack(direction) : formAttacks[direction];
    }

    @Override
    protected boolean shouldAnimateIdle() {
        return activationTime < 0f && super.shouldAnimateIdle();
    }

    @Override
    public TextureRegion getHudPortrait() {
        return formAnimations == null ? super.getHudPortrait() : formAnimations[2].getKeyFrame(0f, false);
    }

    @Override public String getHudPortraitPath() {
        return formPortraitPath == null ? super.getHudPortraitPath() : formPortraitPath;
    }

    /** Returns the fraction of the current transformation time remaining.
     * @return form progress
     */
    public float getFormProgress() {
        return formAnimations == null ? 0f : formTime / 15f;
    }

    /** Checks the current form.
     * @return whether an alien form is currently active
     */
    public boolean isTransformed() { return formAnimations != null; }

    /** Checks whether the Hypertrix is recharging.
     * @return true during recharge
     */
    public boolean isRecharging() { return cooldown > 0f; }

    /** Gets the recharge progress.
     * @return recharge completion from zero to one
     */
    public float getRechargeProgress() { return Math.max(0f, Math.min(1f, 1f - cooldown / 8f)); }

    @Override protected TextureRegion getCurrentFrame() {
        TextureRegion hurt = getHurtFrame();
        if (hurt != null) return hurt;
        if (isAttacking()) return super.getCurrentFrame();
        int row;
        switch (currentDirection) {
            case LEFT: row = 1; break;
            case RIGHT: row = 2; break;
            case UP: row = 3; break;
            default: row = 0;
        }
        if (activationTime >= 0f && activation != null) return activation[row].getKeyFrame(activationTime, false);
        if (formAnimations != null) {
            if (!isMoving && formIdle != null) return formIdle[row].getKeyFrame(getIdleTime(), true);
            return formAnimations[row].getKeyFrame(isMoving ? stateTime : 0f, isMoving);
        }
        return super.getCurrentFrame();
    }

    @Override protected TextureRegion getHurtFrame() {
        return formAnimations != null ? hurtFrame(formHurt) : super.getHurtFrame();
    }
}
