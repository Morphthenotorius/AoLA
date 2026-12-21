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
        boolean ambient;
        final Color color = new Color();

        public void init(float x, float y, float vx, float vy, float maxLife, float size, float length, float rotation, boolean dust, boolean ambient) {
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
            this.ambient = ambient;
        }

        @Override
        public void reset() {
            x = y = vx = vy = life = maxLife = size = length = rotation = 0f;
            dust = false;
            ambient = false;
            color.set(Color.WHITE);
        }
    }
    private static final float DUST_SPAWN_INTERVAL = 0.065f;
    private static final float DUST_GRAVITY = 40f;
    private static final int AMBIENT_PARTICLE_LIMIT = 220;
    private static final float STATION_AMBIENT_INTERVAL = 0.09f;
    private static final float BRITAIN_AMBIENT_INTERVAL = 0.03f;
    private float dustTimer;
    private float ambientTimer;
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
        spawnMeleeImpact(x, y, dirX, dirY, false);
    }

    /** Creates a heavier slash and spark burst for the 3-hit combo finisher.
     * @param x impact x coordinate
     * @param y impact y coordinate
     * @param dirX horizontal hit direction
     * @param dirY vertical hit direction
     */
    public void spawnFinisherHit(float x, float y, float dirX, float dirY) {
        spawnMeleeImpact(x, y, dirX, dirY, true);
    }

    private void spawnMeleeImpact(float x, float y, float dirX, float dirY, boolean finisher) {
        float baseAngle = MathUtils.atan2(dirY, dirX);

        int slashCount = finisher ? 3 : 2;
        for (int i = 0; i < slashCount; i++) {
            float slashAngle = baseAngle * MathUtils.radiansToDegrees + (i == 0 ? 35f : (i == 1 ? -35f : 0f));
            float slashLength = finisher ? 40f : 32f;
            float slashWidth = finisher ? 4.5f : 3.5f;
            Particle slash = obtainParticle(x, y, 0f, 0f, finisher ? 0.13f : 0.11f, slashWidth, slashLength, slashAngle, false);
            if (finisher) {
                slash.color.set(1f, 0.85f, 0.35f, 1f);
            } else {
                slash.color.set(Color.WHITE);
            }
            activeParticles.add(slash);
        }

        int sparkCount = finisher ? 22 : 12;
        for (int i = 0; i < sparkCount; i++) {
            float angle = baseAngle + MathUtils.random(-0.75f, 0.75f);
            float speed = finisher ? MathUtils.random(260f, 480f) : MathUtils.random(210f, 390f);

            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            float maxLife = finisher ? MathUtils.random(0.18f, 0.30f) : MathUtils.random(0.14f, 0.24f);
            float size = finisher ? MathUtils.random(4f, 6.5f) : MathUtils.random(3.2f, 5f);
            float length = finisher ? MathUtils.random(18f, 32f) : MathUtils.random(14f, 24f);
            float rotation = angle * MathUtils.radiansToDegrees;

            Particle streak = obtainParticle(x, y, vx, vy, maxLife, size, length, rotation, false);
            if (finisher) {
                if (i % 2 == 0) {
                    streak.color.set(1f, 0.55f, 0.12f, 1f);
                } else {
                    streak.color.set(1f, 0.90f, 0.35f, 1f);
                }
            } else if (i % 2 == 0) {
                streak.color.set(1f, 0.18f, 0.22f, 1f);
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

    /** Spawns footstep dust while moving.
     * @param x footstep x coordinate
     * @param y footstep y coordinate
     * @param dirX horizontal movement direction
     * @param dirY vertical movement direction
     */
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

    /** Spawns an Omnitrix green energy burst around the player.
     * @param x burst center x coordinate
     * @param y burst center y coordinate
     */
    public void spawnOmnitrixBurst(float x, float y) {
        int count = 26;
        for (int i = 0; i < count; i++) {
            float angle = (MathUtils.PI2 / count) * i + MathUtils.random(-0.15f, 0.15f);
            float speed = MathUtils.random(150f, 290f);
            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            Particle spark = obtainParticle(x, y, vx, vy, MathUtils.random(0.32f, 0.52f), 4.8f, 22f, angle * MathUtils.radiansToDegrees, false);
            spark.color.set(0.25f, 1f, 0.42f, 0.98f);
            activeParticles.add(spark);
        }
    }
    /** Spawns a red energy burst when the alien form expires.
     * @param x burst center x coordinate
     * @param y burst center y coordinate
     */
    public void spawnOmnitrixTimeoutBurst(float x, float y) {
        int count = 26;
        for (int i = 0; i < count; i++) {
            float angle = (MathUtils.PI2 / count) * i + MathUtils.random(-0.15f, 0.15f);
            float speed = MathUtils.random(150f, 290f);
            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            Particle spark = obtainParticle(
                x, y, vx, vy,
                MathUtils.random(0.32f, 0.52f),
                4.8f, 22f,
                angle * MathUtils.radiansToDegrees,
                false
            );
            spark.color.set(1f, 0.15f, 0.1f, 0.98f);
            activeParticles.add(spark);
        }
    }

    /** Spawns a burst of particles when an enemy is defeated.
     * @param x center x coordinate
     * @param y center y coordinate
     * @param color base tint for the burst particles
     */
    public void spawnDeathBurst(float x, float y, Color color) {
        int count = 25;
        for (int i = 0; i < count; i++) {
            float angle = (MathUtils.PI2 / count) * i + MathUtils.random(-0.25f, 0.25f);
            float speed = MathUtils.random(110f, 260f);
            float vx = MathUtils.cos(angle) * speed;
            float vy = MathUtils.sin(angle) * speed;
            float maxLife = MathUtils.random(0.38f, 0.62f);
            float size = MathUtils.random(4.5f, 7.5f);
            float length = MathUtils.random(8f, 15f);
            Particle p = obtainParticle(x, y, vx, vy, maxLife, size, length, angle * MathUtils.radiansToDegrees, false);
            p.color.set(color.r, color.g, color.b, 0.95f);
            activeParticles.add(p);
        }
    }

    /** Spawns subtle ambient particles inside the visible camera area for the current map.
     * @param mapPath current map path
     * @param viewLeft viewport left world coordinate
     * @param viewBottom viewport bottom world coordinate
     * @param viewWidth viewport width in world units
     * @param viewHeight viewport height in world units
     * @param delta elapsed seconds
     */
    public void spawnAmbient(
        String mapPath,
        float viewLeft,
        float viewBottom,
        float viewWidth,
        float viewHeight,
        float delta
    ) {
        if (mapPath == null || activeParticles.size >= AMBIENT_PARTICLE_LIMIT) {
            return;
        }
        ambientTimer -= delta;
        if (ambientTimer > 0f) {
            return;
        }

        boolean isStation = mapPath.contains("STATION") || mapPath.contains("CORRIDORS");
        boolean isBritain = mapPath.contains("BRITAIN");
        if (!isStation && !isBritain) {
            return;
        }

        float spawnX = viewLeft + MathUtils.random(0f, viewWidth);
        float spawnY = isBritain
            ? viewBottom + viewHeight * MathUtils.random(0.55f, 1.05f)
            : viewBottom + MathUtils.random(0f, viewHeight);

        if (isStation) {
            ambientTimer = STATION_AMBIENT_INTERVAL;
            boolean warmSpark = MathUtils.randomBoolean(0.25f);
            float size = warmSpark ? MathUtils.random(2.5f, 3.8f) : MathUtils.random(3.5f, 5.5f);
            float length = warmSpark ? MathUtils.random(6f, 10f) : size;
            Particle mote = obtainParticle(
                spawnX,
                spawnY,
                MathUtils.random(-18f, 18f),
                MathUtils.random(10f, 24f),
                MathUtils.random(1.8f, 2.8f),
                size,
                length,
                MathUtils.random(0f, 360f),
                false,
                true
            );
            if (warmSpark) {
                mote.color.set(1f, 0.72f, 0.28f, 0.65f);
            } else {
                mote.color.set(0.78f, 0.84f, 0.92f, MathUtils.random(0.42f, 0.58f));
            }
            activeParticles.add(mote);
        } else {
            ambientTimer = BRITAIN_AMBIENT_INTERVAL;
            float vx = MathUtils.random(-35f, -18f);
            float vy = MathUtils.random(-170f, -120f);
            float angle = MathUtils.atan2(vy, vx) * MathUtils.radiansToDegrees;
            Particle drop = obtainParticle(
                spawnX,
                spawnY,
                vx,
                vy,
                MathUtils.random(0.75f, 1.15f),
                2.0f,
                MathUtils.random(16f, 24f),
                angle,
                false,
                true
            );
            drop.color.set(0.75f, 0.84f, 0.94f, 0.48f);
            activeParticles.add(drop);
        }
    }

    private Particle obtainParticle(float x, float y, float vx, float vy, float maxLife, float size, float length, float rotation, boolean dust) {
        return obtainParticle(x, y, vx, vy, maxLife, size, length, rotation, dust, false);
    }

    private Particle obtainParticle(float x, float y, float vx, float vy, float maxLife, float size, float length, float rotation, boolean dust, boolean ambient) {
        Particle p = particlePool.obtain();
        p.init(x, y, vx, vy, maxLife, size, length, rotation, dust, ambient);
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

            if (!p.ambient) {
                float dragRate = p.dust ? 4.2f : 8f;
                float drag = (float) Math.exp(-dragRate * delta);
                p.vx *= drag;
                p.vy *= drag;
            }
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
