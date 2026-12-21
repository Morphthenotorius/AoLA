package AoLA.game.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/** Draws darkness outside the player visibility radius. */
public final class FogRenderer {
    private FogRenderer(){

    }

    private static final float RADIUS = 220f;
    private static final int SEGMENTS = 96;
    /** Draws fog around a visible circle and restores the default projection.
     * @param shapeRenderer renderer used to draw the fog
     * @param worldCamera camera for world-space fog
     * @param defaultCamera camera whose projection is restored afterward
     * @param centerX visibility center x coordinate
     * @param centerY visibility center y coordinate
     */
    public static void render(ShapeRenderer shapeRenderer, OrthographicCamera worldCamera, OrthographicCamera defaultCamera, float centerX, float centerY   ) {
        float outerRadius = (worldCamera.viewportWidth + worldCamera.viewportHeight) * worldCamera.zoom * 2f;
        shapeRenderer.setProjectionMatrix(worldCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLACK);
        for (int i = 0; i < SEGMENTS; i++) {
            float angle1 = MathUtils.PI2 * i / SEGMENTS;
            float angle2 = MathUtils.PI2 * (i + 1) / SEGMENTS;
            float innerX1 = centerX + MathUtils.cos(angle1) * RADIUS;
            float innerY1 = centerY + MathUtils.sin(angle1) * RADIUS;
            float innerX2 = centerX + MathUtils.cos(angle2) * RADIUS;
            float innerY2 = centerY + MathUtils.sin(angle2) * RADIUS;
            float outerX1 = centerX + MathUtils.cos(angle1) * outerRadius;
            float outerY1 = centerY + MathUtils.sin(angle1) * outerRadius;
            float outerX2 = centerX + MathUtils.cos(angle2) * outerRadius;
            float outerY2 = centerY + MathUtils.sin(angle2) * outerRadius;
            shapeRenderer.triangle(innerX1, innerY1, outerX1, outerY1, outerX2, outerY2);
            shapeRenderer.triangle(innerX1, innerY1, outerX2, outerY2, innerX2, innerY2);
        }
        shapeRenderer.end();
        shapeRenderer.setProjectionMatrix(defaultCamera.combined);
    }

}
