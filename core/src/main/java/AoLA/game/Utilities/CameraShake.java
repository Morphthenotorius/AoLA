package AoLA.game.Utilities;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class CameraShake {
    private float remaining;
    private float intensity;

    public void shake(float intensity, float duration) {
        this.intensity = intensity;
        remaining = duration;
    }

    public void apply(OrthographicCamera camera, float delta) {
        if (remaining > 0f) {
            camera.position.add(MathUtils.random(-intensity, intensity),
                MathUtils.random(-intensity, intensity), 0f);
            remaining -= delta;
        }
    }
}
