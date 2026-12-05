package aoc._2026;

import java.util.List;
import org.slf4j.LoggerFactory;

import aoc.Coordinate;
import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/03
 * 
 * @author Paul Cormier
 *
 */
public class Day03 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day03.class);

    private static final String INPUT_TXT = "input/Day03.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day03.txt";



    public static void main(String[] args) {

        var resultMessage = "The map contains {} squares.";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 5;
        var testResult = part1(testLines);

        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);

        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        // Read the real file
        List<String> lines = FileUtils.readFile(INPUT_TXT);
        log.info(resultMessage, part1(lines));

        // PART 2

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = 6;
        testResult = part2(testLines);

        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);

        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines));
    }



    /**
     * Analyze your map of all the trees in the area. How many squares does the
     * map contain?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        var map = Coordinate.mapCoordinates(lines);
        var columns = lines.getFirst().length();

        int squares = 0;

        // For every coordinate
        for (var coordinate : map.keySet()) {
            log.debug("Checking: {}", coordinate);
            int column = coordinate.getColumn();
            int row = coordinate.getRow();

            // Check all coordinates to the right
            int size = 1;
            while (column + size <= columns) {
                // Look for coordinates in a square
                log.debug("Looking at ({},{}), ({},{}), ({},{})",
                          row, column + size, row + size, column, row + size, column + size);
                if (map.containsKey(Coordinate.of(row, column + size)) &&
                    map.containsKey(Coordinate.of(row + size, column)) &&
                    map.containsKey(Coordinate.of(row + size, column + size))) {
                    squares++;
                    log.debug("Found a square of size {}.", size + 1);
                }
                size++;
            }

        }
        return squares;
    }



    /**
     * Analyze your map again. Allowing for rotated squares, how many squares
     * does the map contain?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        var map = Coordinate.mapCoordinates(lines);

        int squares = 0;

        // For every coordinate pair
        for (var coordinatePair : Coordinate.combinations(map.keySet())) {
            log.debug("Checking: {}", coordinatePair);

            // Check only coordinates to the right and below
            var c1 = coordinatePair.c1();
            var c2 = coordinatePair.c2();
            var c1Row = c1.getRow();
            var c1Column = c1.getColumn();
            var c2Row = c2.getRow();
            var c2Column = c2.getColumn();
            if (c2Column - c1Column > 0 && c2Row - c1Row >= 0) {
                // Look for two more coordinates with the same translation (rotated 90 and 180 degrees)
                var c3 = c2.translate(Coordinate.of(c2Column - c1Column, -(c2Row - c1Row)));
                var c4 = c1.translate(Coordinate.of(c2Column - c1Column, -(c2Row - c1Row)));
                if (map.containsKey(c3) && map.containsKey(c4)) {
                    log.debug("Found a square at {}, {}, {}, {}", c1, c2, c3, c4);
                    squares++;
                }
            }

        }
        return squares;
    }

}