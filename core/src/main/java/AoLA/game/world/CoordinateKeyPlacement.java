package AoLA.game.world;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Chooses a reachable location for the generated key in a coordinate map. */
public final class CoordinateKeyPlacement {
    /** Creates a CoordinateKeyPlacement instance. */
    public CoordinateKeyPlacement() { }


    /** Finds a reachable free cell, falling back to the entry when necessary.
     * @param cells map cell types keyed by x,y coordinates
     * @param width map width in cells
     * @param height map height in cells
     * @return the selected coordinate as x,y
     * @throws IllegalArgumentException if no entry is present
     */
    public String findPosition(
        Map<String, Integer> cells,
        int width,
        int height
    ) {
        String entry = null;

        for (Map.Entry<String, Integer> cell : cells.entrySet()) {
            if (cell.getValue() == 2) {
                entry = cell.getKey();
                break;
            }
        }

        if (entry == null) {
            throw new IllegalArgumentException("Missing entry");
        }

        ArrayDeque<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        queue.addLast(entry);
        visited.add(entry);

        String selected = entry;

        int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
        };

        while (!queue.isEmpty()) {
            String position = queue.removeFirst();

            if (cells.getOrDefault(position, 0) == 0) {
                selected = position;
            }

            String[] coordinates = position.split(",");

            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            for (int[] direction : directions) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];

                if (nextX < 0 || nextY < 0
                    || nextX >= width || nextY >= height) {
                    continue;
                }

                String next = nextX + "," + nextY;
                int type = cells.getOrDefault(next, 0);

                if (type == 1 || type == 3) {
                    continue;
                }

                if (visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        return selected;
    }
}
