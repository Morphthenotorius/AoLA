package AoLA.game.entities.Concrete;

import AoLA.game.entities.Concrete.aliens.Alien;
import AoLA.game.entities.components.CharacterVisualConfig;
import AoLA.game.input.LibGdxPlayerInput;
import AoLA.game.input.PlayerInput;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Player character with timed alien transformations and Omnitrix recharge. */
public class Akber_V extends Player {
    private static final float ACTIVATION_DURATION = 0.56f;
    private static final float FORM_DURATION = 15f;
    private static final float RECHARGE_DURATION = 8f;

    private final Alien[] aliens = Alien.all();
    private final Random random = new Random();

    private final Map<String, Animation<TextureRegion>[]> walkCache = new HashMap<>();
    private final Map<String, Animation<TextureRegion>[]> idleCache = new HashMap<>();
    private final Map<String, Animation<TextureRegion>[]> hurtCache = new HashMap<>();
    private final Map<String, Animation<TextureRegion>[]> attackCache = new HashMap<>();

    private Animation<TextureRegion>[] activation;
    private Animation<TextureRegion>[] formAnimations;
    private Animation<TextureRegion>[] formIdle;
    private Animation<TextureRegion>[] formHurt;
    private Animation<TextureRegion>[] formAttacks;
    private CharacterVisualConfig formVisualConfig;
    private String formPortraitPath;

    private float activationTime = -1f;
    private float formTime;
    private float cooldown;

    /** Creates Akber at a world position.
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param collisionManager world collision handler
     */
    public Akber_V(float x, float y, CollisionManager collisionManager) {
        this(x, y, collisionManager, new LibGdxPlayerInput());
    }

    /** Creates Akber with a supplied input handler.
     * @param x initial x position
     * @param y initial y position
     * @param collisionManager collision manager
     * @param input player input source
     */
    public Akber_V(float x, float y, CollisionManager collisionManager, PlayerInput input) {
        super(x, y, collisionManager, input, CharacterVisualConfig.akber(), true);

        if (Gdx.files.internal("Akber_V/activation.png").exists()) {
            activation = createSheetAnimations(loadPixelSheet("Akber_V/activation.png"), false);
        }
    }

    @Override
    public boolean canAttack() {
        return activationTime < 0f && super.canAttack();
    }

    @Override
    public void update(float delta) {
        cooldown = Math.max(0f, cooldown - delta);

        if (activationTime >= 0f) {
            activationTime += delta;
            updateCombatEffects(delta);
            isMoving = false;
            if (activationTime >= ACTIVATION_DURATION) {
                activationTime = -1f;
                transformToRandomAlien();
            }
            return;
        }

        if (formAnimations != null) {
            formTime -= delta;
            if (formTime <= 0f) {
                revertToHuman();
            }
        } else if (cooldown <= 0f && getInput().isTransformJustPressed()) {
            cancelAttack();
            activationTime = 0f;
            isMoving = false;
            return;
        }

        super.update(delta);
    }

    private void transformToRandomAlien() {
        List<Alien> available = new ArrayList<>();
        for (Alien alien : aliens) {
            if (Gdx.files.internal(alien.getSpritePath()).exists()) {
                available.add(alien);
            }
        }

        if (available.isEmpty()) {
            cooldown = 1f;
            return;
        }

        Alien chosen = available.get(random.nextInt(available.size()));
        String spritePath = chosen.getSpritePath();
        formPortraitPath = spritePath.replace("Akber_V/", "hud/portraits/");
        formVisualConfig = CharacterVisualConfig.alien(spritePath);

        if (!walkCache.containsKey(spritePath)) {
            walkCache.put(spritePath, createSheetAnimations(loadPixelSheet(spritePath), false));
        }
        formAnimations = walkCache.get(spritePath);

        String idlePath = spritePath.replace(".png", "_idle.png");
        if (!idleCache.containsKey(idlePath) && Gdx.files.internal(idlePath).exists()) {
            Animation<TextureRegion>[] loadedIdle = createSheetAnimations(loadPixelSheet(idlePath), false);
            for (Animation<TextureRegion> anim : loadedIdle) {
                anim.setFrameDuration(0.24f);
            }
            idleCache.put(idlePath, loadedIdle);
        }
        formIdle = idleCache.get(idlePath);

        String hurtPath = spritePath.replace(".png", "_hurt.png");
        if (!hurtCache.containsKey(hurtPath)) {
            Animation<TextureRegion>[] loadedHurt = loadHurtSheet(hurtPath);
            if (loadedHurt != null) {
                hurtCache.put(hurtPath, loadedHurt);
            }
        }
        formHurt = hurtCache.get(hurtPath);

        if (!attackCache.containsKey(spritePath)) {
            attackCache.put(spritePath, loadAlienAttacks(spritePath));
        }
        formAttacks = attackCache.get(spritePath);

        formTime = FORM_DURATION;
        stateTime = 0f;
    }

    private void revertToHuman() {
        cancelAttack();
        formAnimations = null;
        formIdle = null;
        formHurt = null;
        formPortraitPath = null;
        formVisualConfig = null;
        formAttacks = null;
        cooldown = RECHARGE_DURATION;
    }

    @Override
    protected Animation<TextureRegion> selectAttack(int direction) {
        if (formAttacks == null) {
            return super.selectAttack(direction);
        }
        return formAttacks[direction];
    }

    @Override
    protected boolean shouldAnimateIdle() {
        return activationTime < 0f && super.shouldAnimateIdle();
    }

    @Override
    public TextureRegion getHudPortrait() {
        if (formAnimations == null) {
            return super.getHudPortrait();
        }
        return formAnimations[2].getKeyFrame(0f, false);
    }

    @Override
    public String getHudPortraitPath() {
        if (formPortraitPath == null) {
            return super.getHudPortraitPath();
        }
        return formPortraitPath;
    }

    /** Returns the proportion of transformation time remaining.
     * @return remaining form time divided by its duration, or zero in human form
     */
    public float getFormProgress() {
        if (formAnimations == null) {
            return 0f;
        }
        return formTime / FORM_DURATION;
    }

    /** Checks whether an alien form is active.
     * @return true while transformed
     */
    public boolean isTransformed() {
        return formAnimations != null;
    }
    /** Returns the remaining alien transformation time.
     * @return remaining time in seconds
     */
    public float getFormTime() {
        return formTime;
    }
    /** Checks whether the Omnitrix activation animation is playing.
     * @return true while activating
     */
    public boolean isActivatingOmnitrix() {
        return activationTime >= 0f;
    }

    /** Checks whether the Omnitrix is recharging.
     * @return true while the cooldown is positive
     */
    public boolean isRecharging() {
        return cooldown > 0f;
    }

    /** Returns how much of the recharge has completed.
     * @return recharge progress between zero and one
     */
    public float getRechargeProgress() {
        float progress = 1f - (cooldown / RECHARGE_DURATION);
        return Math.max(0f, Math.min(1f, progress));
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        TextureRegion hurt = getHurtFrame();
        if (hurt != null) {
            return hurt;
        }
        if (isAttacking()) {
            return super.getCurrentFrame();
        }

        int row = currentDirection.rowIndex();
        if (activationTime >= 0f && activation != null) {
            return activation[row].getKeyFrame(activationTime, false);
        }
        if (formAnimations != null) {
            if (!isMoving && formIdle != null) {
                return formIdle[row].getKeyFrame(getIdleTime(), true);
            }
            if (isMoving) {
                return formAnimations[row].getKeyFrame(stateTime, true);
            }
            return formAnimations[row].getKeyFrame(0f, false);
        }
        return super.getCurrentFrame();
    }

    @Override
    protected float getIdleScale() {
        return formVisualConfig != null ? formVisualConfig.idleScale : super.getIdleScale();
    }

    @Override
    protected float getIdleYOffset() {
        return formVisualConfig != null ? formVisualConfig.idleYOffset : super.getIdleYOffset();
    }

    @Override
    protected float getAttackScale() {
        return formVisualConfig != null ? formVisualConfig.attackScale : super.getAttackScale();
    }

    @Override
    protected float getAttackYOffset() {
        return formVisualConfig != null ? formVisualConfig.attackYOffset : super.getAttackYOffset();
    }

    @Override
    protected TextureRegion getHurtFrame() {
        if (formAnimations != null) {
            return hurtFrame(formHurt);
        }
        return super.getHurtFrame();
    }
}
