package AoLA.game;

import AoLA.game.world.CoordinateMapParser;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

public class CoordinateMapParserTest {

    @Test
    public void parsesValidCells() {
        String text =
            "0,0=2\n"
                + "1,0=0\n"
                + "2,0=3\n";

        Map<String, Integer> cells =
            new CoordinateMapParser().parse(text);

        assertEquals(3, cells.size());
        assertEquals(Integer.valueOf(2), cells.get("0,0"));
        assertEquals(Integer.valueOf(0), cells.get("1,0"));
        assertEquals(Integer.valueOf(3), cells.get("2,0"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyMap() {
        new CoordinateMapParser().parse("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsOutOfRangeType() {
        new CoordinateMapParser().parse("0,0=6");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonNumericType() {
        new CoordinateMapParser().parse("0,0=enemy");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateCoordinates() {
        new CoordinateMapParser().parse(
            "0,0=1\n"
                + "0,0=4"
        );
    }
    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingEntry() {
        new CoordinateMapParser().parse(
            "0,0=0\n"
                + "1,0=3"
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMultipleEntries() {
        new CoordinateMapParser().parse(
            "0,0=2\n"
                + "1,0=2\n"
                + "2,0=3"
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingExit() {
        new CoordinateMapParser().parse(
            "0,0=2\n"
                + "1,0=0"
        );
    }
    @Test(expected = IllegalArgumentException.class)
    public void rejectsEntryInsideMap() {
        new CoordinateMapParser().parse(
            "0,0=1\n"
                + "1,1=2\n"
                + "2,2=3"
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsExitInsideMap() {
        new CoordinateMapParser().parse(
            "0,0=2\n"
                + "1,1=3\n"
                + "2,2=1"
        );
    }
    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnreachableExit() {
        new CoordinateMapParser().parse(
            "0,0=1\n"
                + "1,0=1\n"
                + "2,0=1\n"
                + "0,1=2\n"
                + "1,1=1\n"
                + "2,1=3\n"
                + "0,2=1\n"
                + "1,2=1\n"
                + "2,2=1"
        );
    }

    @Test
    public void treatsMissingCellsAsFree() {
        Map<String, Integer> cells =
            new CoordinateMapParser().parse(
                "0,0=2\n"
                    + "2,0=3"
            );

        assertEquals(2, cells.size());
    }
}
