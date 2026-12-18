package AoLA.game.Enums;

/** Cardinal directions used by moving entities.
 */
public enum Direction {
    /** Facing down. */ DOWN(0f, -1f, 0),
    /** Facing left. */ LEFT(-1f, 0f, 1),
    /** Facing right. */ RIGHT(1f, 0f, 2),
    /** Facing up. */ UP(0f, 1f, 3);

    private final float dx;
    private final float dy;
    private final int rowIndex;

    Direction(float dx, float dy, int rowIndex) {
        this.dx = dx;
        this.dy = dy;
        this.rowIndex = rowIndex;
    }

    /** Horizontal unit step for this direction. */
    public float dx() {
        return dx;
    }

    /** Vertical unit step for this direction. */
    public float dy() {
        return dy;
    }

    /** Sprite sheet row index corresponding to this direction. */
    public int rowIndex() {
        return rowIndex;
    }
}
