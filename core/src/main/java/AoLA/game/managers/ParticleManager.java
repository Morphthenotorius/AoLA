package AoLA.game.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/** Creates and renders short-lived particles for melee attacks. */
public class ParticleManager {
    private static class Particle{
        float x,y;
        float vx,vy;
        float life,maxLife;
        float size;
        float length;
        float rotation;
        final Color color = new Color();

        public Particle(float x, float y, float vx,float vy, float maxLife, float size, float length, float rotation){
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.size = size;
            this.length = length;
            this.rotation = rotation;
        }
    }

    private final Array<Particle> activeParticles = new Array<>();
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

            Particle slash = new Particle(x, y, 0f, 0f, 0.09f, 3f, 26f, slashAngle);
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

            Particle streak = new Particle(x, y, vx, vy, maxLife, size, length, rotation);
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

            Particle wind = new Particle(posX, posY, vx, vy, 0.13f, size, lineLength, rotation);
            wind.color.set(0.85f, 0.94f, 1f, alpha);

            activeParticles.add(wind);
        }
    }

    /** Advances particles and removes expired ones.
     * @param delta elapsed time in seconds
     */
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

            // Slow each spark over time to simulate air resistance.
            float drag = (float) Math.exp(-8f * delta);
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
            float alpha = (p.life / p.maxLife) * p.color.a;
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

    /** Releases the particle texture. */
    public void dispose() {
        pixelTexture.dispose();
    }
}
