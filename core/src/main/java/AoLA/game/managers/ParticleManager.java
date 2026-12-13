package AoLA.game.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

public class ParticleManager {
    private static class Particle{
        float x,y;
        float vx,vy;
        float life,maxLife;
        float size;
        float length;
        float rotation;
        final Color color = new Color();
    }

    private final Array<Particle> activeParticles = new Array<>();
    private final Texture pixelTexture;

    public ParticleManager(){
        Pixmap pixmap = new Pixmap(1,1,Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0,0);
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    public void spawnMeleeHit(float x, float y, float dirX, float dirY) {
        float baseAngle = MathUtils.atan2(dirY, dirX);

        // 1. Zərbə nöqtəsində 0.09 saniyəlik kəskin ağ çarpaz cızıq
        for (int i = 0; i < 2; i++) {
            Particle slash = new Particle();
            slash.x = x;
            slash.y = y;
            slash.maxLife = 0.09f;
            slash.life = slash.maxLife;
            slash.size = 3f;
            slash.length = 26f;
            slash.rotation = baseAngle * MathUtils.radiansToDegrees + (i == 0 ? 35f : -35f);
            slash.color.set(Color.WHITE);
            activeParticles.add(slash);
        }

        // 2. Zərbə istiqamətində sıçrayan ağ və al-qırmızı zolaqlar
        for (int i = 0; i < 8; i++) {
            Particle streak = new Particle();
            streak.x = x;
            streak.y = y;

            float angle = baseAngle + MathUtils.random(-0.6f, 0.6f);
            float speed = MathUtils.random(180f, 340f);

            streak.vx = MathUtils.cos(angle) * speed;
            streak.vy = MathUtils.sin(angle) * speed;
            streak.maxLife = MathUtils.random(0.10f, 0.18f);
            streak.life = streak.maxLife;
            streak.size = MathUtils.random(2.5f, 4f);
            streak.length = MathUtils.random(10f, 18f);
            streak.rotation = angle * MathUtils.radiansToDegrees;

            if (i % 2 == 0) {
                streak.color.set(1f, 0.15f, 0.2f, 1f);
            } else {
                streak.color.set(Color.WHITE);
            }
            activeParticles.add(streak);
        }
    }
    public void update(float delta) {
        for (int i = activeParticles.size - 1; i >= 0; i--) {
            Particle p = activeParticles.get(i);
            p.life -= delta;
            if (p.life <= 0f) {
                activeParticles.removeIndex(i);
                continue;
            }

            p.x += p.vx * delta;
            p.y += p.vy * delta;

            // Hava müqaviməti: qığılcım əvvəl sürətli sıçrayır, sonra yavaşlayır
            float drag = (float) Math.exp(-8f * delta);
            p.vx *= drag;
            p.vy *= drag;
        }
    }

    public void render(SpriteBatch batch) {
        if (activeParticles.isEmpty()) {
            return;
        }

        for (Particle p : activeParticles) {
            float alpha = p.life / p.maxLife;
            float currentLength = p.length * (0.5f + 0.5f * alpha);

            batch.setColor(p.color.r, p.color.g, p.color.b, alpha);
            batch.draw(
                pixelTexture,
                p.x - currentLength / 2f,
                p.y - p.size / 2f,
                currentLength / 2f,
                p.size / 2f,
                currentLength,
                p.size,
                1f,
                1f,
                p.rotation,
                0,
                0,
                1,
                1,
                false,
                false
            );
        }
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        pixelTexture.dispose();
    }
}
