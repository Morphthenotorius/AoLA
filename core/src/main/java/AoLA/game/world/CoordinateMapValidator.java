package AoLA.game.world;

import java.util.Map;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Validates entry, exit, and reachability rules for coordinate maps. */
public final class CoordinateMapValidator {
    /** Creates a CoordinateMapValidator instance. */
    public CoordinateMapValidator() { }


    /** Checks border placement, entry count, and a path to an exit.
     * Missing coordinates within the bounds are treated as free cells.
     * @param cells map cell types keyed by x,y coordinates
     * @throws IllegalArgumentException if the map violates a layout rule
     */
    public void validate(Map<String, Integer> cells) {
        int entries = 0;
        int exits = 0;

        int maxX = 0;
        int maxY = 0;

        for (String position : cells.keySet()) {
            String[] coordinates = position.split(",");

            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
        }

        for (Map.Entry<String, Integer> cell : cells.entrySet()) {
            int type = cell.getValue();

            if (type != 2 && type != 3) {
                continue;
            }

            String[] coordinates = cell.getKey().split(",");

            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            boolean onBorder =
                x == 0 || y == 0 || x == maxX || y == maxY;

            if (!onBorder) {
                throw new IllegalArgumentException(
                    "Entry or exit is not on the border: "
                        + cell.getKey()
                );
            }

            if (type == 2) {
                entries++;
            } else {
                exits++;
            }
        }

        if (entries != 1) {
            throw new IllegalArgumentException(
                "Map must contain exactly one entry"
            );
        }

        if (exits == 0) {
            throw new IllegalArgumentException(
                "Map must contain at least one exit"
            );
        }
        checkPath(cells, maxX, maxY);
    }
    private void checkPath(
        Map<String, Integer> cells,
        int maxX,
        int maxY
    ) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        for (Map.Entry<String, Integer> cell : cells.entrySet()) {
            if (cell.getValue() == 2) {
                String[] coordinates = cell.getKey().split(",");

                int x = Integer.parseInt(coordinates[0]);
                int y = Integer.parseInt(coordinates[1]);

                queue.addLast(new int[]{x, y});
                visited.add(cell.getKey());
                break;
            }
        }

        int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
        };

        while (!queue.isEmpty()) {
            int[] current = queue.removeFirst();

            int x = current[0];
            int y = current[1];

            String position = x + "," + y;

            if (cells.getOrDefault(position, 0) == 3) {
                return;
            }

            for (int[] direction : directions) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];

                if (nextX < 0 || nextY < 0
                    || nextX > maxX || nextY > maxY) {
                    continue;
                }

                String nextPosition = nextX + "," + nextY;

                int type = cells.getOrDefault(nextPosition, 0);

                if (type == 1) {
                    continue;
                }

                if (visited.add(nextPosition)) {
                    queue.addLast(new int[]{nextX, nextY});
                }
            }
        }

        throw new IllegalArgumentException(
            "No path from entry to any exit"
        );
    }
}
