package AoLA.game.world;

import java.util.LinkedHashMap;
import java.util.Map;

/** Parses and validates coordinate-based map descriptions. */
public final class CoordinateMapParser {
    /** Creates a CoordinateMapParser instance. */
    public CoordinateMapParser() { }


    /** Parses coordinate entries and validates the resulting map.
     * @param text map contents, with one x,y=type entry per line
     * @return cells in their original order, keyed by normalized coordinates
     * @throws IllegalArgumentException if the syntax or map layout is invalid
     */
    public Map<String, Integer> parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Map is empty");
        }

        Map<String, Integer> cells = new LinkedHashMap<>();
        String[] lines = text.split("\\R");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();

            if (line.isEmpty()
                || line.startsWith("#")
                || line.startsWith("!")) {
                continue;
            }

            int comment = line.indexOf('#');

            if (comment >= 0) {
                line = line.substring(0, comment).trim();
            }

            String[] parts = line.split("=", -1);

            if (parts.length != 2) {
                throw error(i, "Expected x,y=type");
            }

            String[] position = parts[0].split(",", -1);

            if (position.length != 2) {
                throw error(i, "Expected two coordinates");
            }

            int x;
            int y;
            int type;

            try {
                x = Integer.parseInt(position[0].trim());
                y = Integer.parseInt(position[1].trim());
                type = Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException exception) {
                throw error(i, "Coordinates and type must be integers");
            }

            if (x < 0 || y < 0) {
                throw error(i, "Negative coordinates are not supported");
            }

            if (type < 0 || type > 5) {
                throw error(i, "Type must be between 0 and 5");
            }

            String key = x + "," + y;

            if (cells.containsKey(key)) {
                throw error(i, "Duplicate coordinate: " + key);
            }

            cells.put(key, type);
        }

        if (cells.isEmpty()) {
            throw new IllegalArgumentException("Map contains no cells");
        }
        new CoordinateMapValidator().validate(cells);

        return cells;
    }

    private IllegalArgumentException error(int index, String message) {
        return new IllegalArgumentException(
            "Line " + (index + 1) + ": " + message
        );
    }
}
