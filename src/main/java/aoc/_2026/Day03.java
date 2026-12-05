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
        resultMessage = "{}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = 1_234_567_890;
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
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        return -1;
    }

}