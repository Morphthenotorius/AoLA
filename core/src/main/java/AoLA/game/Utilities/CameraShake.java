package AoLA.game.Utilities;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

/** Applies a temporary shake offset to the camera.
 */
public class CameraShake {
    /** Creates a CameraShake instance. */
    public CameraShake() { }

    private float remaining;
    private float intensity;

    /** Shake.
     * @param intensity shake intensity
     * @param duration duration in seconds
     */
    public void shake(float intensity, float duration) {
        this.intensity = intensity;
        remaining = duration;
    }

    /** Apply.
     * @param camera camera used for rendering
     * @param delta elapsed time in seconds
     */
    public void apply(OrthographicCamera camera, float delta) {
        if (remaining > 0f) {
            camera.position.add(MathUtils.random(-intensity, intensity),
                MathUtils.random(-intensity, intensity), 0f);
            remaining -= delta;
        }
    }
}
