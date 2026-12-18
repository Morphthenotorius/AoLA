package AoLA.game.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

/** Creates and renders short-lived particles for melee attacks. */
public class ParticleManager {
    private static class Particle implements Pool.Poolable {
        float x,y;
        float vx,vy;
        float life,maxLife;
        float size;
        float length;
        float rotation;
        boolean dust;
        final Color color = new Color();

        public void init(float x, float y, float vx, float vy, float maxLife, float size, float length, float rotation, boolean dust) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.size = size;
            this.length = length;
            this.rotation = rotation;
            this.dust = dust;
        }

        @Override
        public void reset() {
            x = y = vx = vy = life = maxLife = size = length = rotation = 0f;
            dust = false;
            color.set(Color.WHITE);
        }
    }
    private static final float DUST_SPAWN_INTERVAL = 0.065f;
    private static final float DUST_GRAVITY = 40f;
    private float dustTimer;
    private final Array<Particle> activeParticles = new Array<>();
    private final Pool<Particle> particlePool = new Pool<Particle>(64, 512) {
        @Override
        protected Particle newObject() {
            return new Particle();
        }
    };
    private final Texture pixelTexture;

    /** Creates the reusable one-pixel texture used to render particles. */
    public ParticleManager(){
        Pixmap pixmap = new Pixmap(1,1,Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0,0);
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    /** Creates slash and spark particles at a melee impact.
     * @param x impact x coordinate
     * @param y impact y coordinate
     * @param dirX horizontal direction of the hit
     * @param dirY vertical direction of the hit
     */
    public void spawnMeleeHit(float x, float y, float dirX, float dirY) {
        float baseAngle = MathUtils.atan2(dirY, dirX);

        for (int i = 0; i < 2; i++) {
            float slashAngle;
            if (i == 0) {
                slashAngle = baseAngle * MathUtils.radiansToDegrees + 35f;
            } else {
                slashAngle = baseAngle * MathUtils.radiansToDegrees - 35f;
            }

            Particle slash = obtainParticle(x, y, 0f, 0f, 0.09f, 3f, 26f, slashAngle, false);
            slash.color.set(Color.WHITE);
            activeParticles.add(slash);
        }

        for (int i = 0; i < 8; i++) {
            float angle = baseAngle + MathUtils.random(-0.6f, 0.6f);
            float speed = MathUtils.random(180f, 340f);

            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            float maxLife = MathUtils.random(0.10f, 0.18f);
            float size = MathUtils.random(2.5f, 4f);
            float length = MathUtils.random(10f, 18f);
            float rotation = angle * MathUtils.radiansToDegrees;

            Particle streak = obtainParticle(x, y, vx, vy, maxLife, size, length, rotation, false);
            if (i % 2 == 0) {
                streak.color.set(1f, 0.15f, 0.2f, 1f);
            } else {
                streak.color.set(Color.WHITE);
            }
            activeParticles.add(streak);
        }
    }

    /** Creates the trail visible when a melee attack starts.
     * @param x player x coordinate
     * @param y player y coordinate
     * @param dirX horizontal attack direction
     * @param dirY vertical attack direction
     */
    public void spawnSwingArc(float x, float y, float dirX, float dirY) {
        float baseAngle = MathUtils.atan2(dirY, dirX);

        // The center Y is at foot level; add 24 units to start near the fist.
        float startX = x + dirX * 28f;
        float startY = y + 24f + dirY * 22f;

        float perpX = -dirY;
        float perpY = dirX;

        for (int i = 0; i < 3; i++) {
            float offset;
            float front;
            float speed;
            float lineLength;
            float size;
            float alpha;

            if (i == 0) {
                offset = -7f;
                front = -4f;
                speed = 150f;
                lineLength = 22f;
                size = 2f;
                alpha = 0.55f;
            } else if (i == 1) {
                offset = 0f;
                front = 6f;
                speed = 195f;
                lineLength = 34f;
                size = 2.6f;
                alpha = 0.78f;
            } else {
                offset = 7f;
                front = -4f;
                speed = 150f;
                lineLength = 22f;
                size = 2f;
                alpha = 0.55f;
            }

            float posX = startX + dirX * front + perpX * offset;
            float posY = startY + dirY * front + perpY * offset;
            float vx = dirX * speed;
            float vy = dirY * speed;
            float rotation = baseAngle * MathUtils.radiansToDegrees;

            Particle wind = obtainParticle(posX, posY, vx, vy, 0.13f, size, lineLength, rotation, false);
            wind.color.set(0.85f, 0.94f, 1f, alpha);

            activeParticles.add(wind);
        }
    }

    public void spawnFootstepDust(float x, float y, float dirX, float dirY) {
        if (dustTimer > 0f) {
            return;
        }
        float len = (float) Math.hypot(dirX, dirY);
        if (len <= 0.001f) {
            return;
        }
        dustTimer = DUST_SPAWN_INTERVAL;

        float nx = dirX / len;
        float ny = dirY / len;
        float perpX = -ny;
        float perpY = nx;

        // Yumşaq, havaya qalxıb dağılan əsas toz buludcuqları
        int puffCount = MathUtils.random(4, 6);
        for (int i = 0; i < puffCount; i++) {
            float side = MathUtils.random(-7f, 7f);
            float posX = x - nx * MathUtils.random(5f, 11f) + perpX * side;
            float posY = y + MathUtils.random(-2f, 2f) + perpY * side * 0.35f;

            float vx = -nx * MathUtils.random(18f, 48f) + perpX * MathUtils.random(-22f, 22f);
            float vy = MathUtils.random(14f, 34f) - ny * MathUtils.random(4f, 14f);

            float maxLife = MathUtils.random(0.28f, 0.44f);
            float puffSize = MathUtils.random(4.5f, 8.5f);
            float rotation = MathUtils.random(0f, 360f);

            Particle puff = obtainParticle(posX, posY, vx, vy, maxLife, puffSize, puffSize, rotation, true);

            int tone = MathUtils.random(2);
            if (tone == 0) {
                puff.color.set(0.84f, 0.80f, 0.72f, 0.38f); // açıq toz buludu
            } else if (tone == 1) {
                puff.color.set(0.72f, 0.67f, 0.59f, 0.42f); // orta torpaq tozu
            } else {
                puff.color.set(0.60f, 0.56f, 0.49f, 0.34f); // isti kölgəli toz
            }

            activeParticles.add(puff);
        }

        // Ayaq altından sıçrayan 2-3 xırda torpaq zərrəciyi
        int speckCount = MathUtils.random(2, 3);
        for (int i = 0; i < speckCount; i++) {
            float side = MathUtils.random(-5f, 5f);
            float posX = x - nx * 7f + perpX * side;
            float posY = y + MathUtils.random(-1f, 2f) + perpY * side * 0.3f;

            float vx = -nx * MathUtils.random(30f, 65f) + perpX * MathUtils.random(-26f, 26f);
            float vy = MathUtils.random(22f, 44f) - ny * MathUtils.random(0f, 10f);

            float maxLife = MathUtils.random(0.18f, 0.28f);
            float speckSize = MathUtils.random(1.8f, 2.8f);
            float rotation = MathUtils.random(0f, 360f);

            Particle speck = obtainParticle(posX, posY, vx, vy, maxLife, speckSize, speckSize, rotation, true);
            speck.color.set(0.50f, 0.46f, 0.40f, 0.65f);

            activeParticles.add(speck);
        }
    }

    /** Spawns an Omnitrix green energy burst around the player. */
    public void spawnOmnitrixBurst(float x, float y) {
        for (int i = 0; i < 16; i++) {
            float angle = (MathUtils.PI2 / 16f) * i + MathUtils.random(-0.15f, 0.15f);
            float speed = MathUtils.random(110f, 220f);
            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            Particle spark = obtainParticle(x, y, vx, vy, MathUtils.random(0.22f, 0.36f), 3.2f, 14f, angle * MathUtils.radiansToDegrees, false);
            spark.color.set(0.25f, 1f, 0.42f, 0.95f);
            activeParticles.add(spark);
        }
    }

    private Particle obtainParticle(float x, float y, float vx, float vy, float maxLife, float size, float length, float rotation, boolean dust) {
        Particle p = particlePool.obtain();
        p.init(x, y, vx, vy, maxLife, size, length, rotation, dust);
        return p;
    }
    /** Advances particles and removes expired ones.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {
        dustTimer = Math.max(0f, dustTimer - delta);
        for (int i = activeParticles.size - 1; i >= 0; i--) {
            Particle p = activeParticles.get(i);
            p.life -= delta;
            if (p.life <= 0f) {
                activeParticles.removeIndex(i);
                particlePool.free(p);
                continue;
            }

            p.x += p.vx * delta;
            p.y += p.vy * delta;

            if (p.dust) {
                p.vy -= DUST_GRAVITY * delta;
            }

            float dragRate = p.dust ? 4.2f : 8f;
            float drag = (float) Math.exp(-dragRate * delta);
            p.vx *= drag;
            p.vy *= drag;
        }
    }

    /** Draws active particles using the supplied batch.
     * @param batch sprite batch used for drawing
     */
    public void render(SpriteBatch batch) {
        if (activeParticles.isEmpty()) {
            return;
        }

        for (Particle p : activeParticles) {
            float lifeRatio = p.life / p.maxLife;
            float alpha = lifeRatio * p.color.a;
            float currentLength;
            float currentSize;

            if (p.dust) {
                float progress = 1f - lifeRatio;
                float scale = 0.85f + 0.65f * progress;
                alpha = lifeRatio * lifeRatio * p.color.a;
                currentLength = p.length * scale;
                currentSize = p.size * scale;
            } else {
                currentLength = p.length * (0.5f + 0.5f * alpha);
                currentSize = p.size;
            }

            batch.setColor(p.color.r, p.color.g, p.color.b, alpha);
            batch.draw(
                pixelTexture,
                p.x - currentLength / 2f,
                p.y - currentSize / 2f,
                currentLength / 2f,
                currentSize / 2f,
                currentLength,
                currentSize,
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

    /** Releases the particle texture. */
    public void dispose() {
        pixelTexture.dispose();
    }
}
