package aoc._2026;

import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/02
 * 
 * @author Paul Cormier
 *
 */
public class Day02 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day02.class);

    private static final String INPUT_TXT = "input/Day02.txt";

    //    private static final String TEST_INPUT_TXT = "testInput/Day02.txt";



    public static void main(String[] args) {

        var resultMessage = "Starting at a red waypoint, the robot would travel: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        var expectedTestResults = Map.of("obbvb", 16L,
                                         "roygbv", 11L,
                                         "vbgyor", 30L,
                                         "vvvvvv", 35L);
        expectedTestResults.forEach((testLine, expectedTestResult) -> {
            var testResult = part1(testLine);

            log.info("Should be {}", expectedTestResult);
            log.info(resultMessage, testResult);

            if (testResult != expectedTestResult)
                log.error("The test result doesn't match the expected value.");
        });
        log.setLevel(Level.INFO);

        // Read the real file
        List<String> lines = FileUtils.readFile(INPUT_TXT);
        log.info(resultMessage, part1(lines.getFirst()));

        // PART 2

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResults = Map.of("rybryb", 32L,
                                     "vrvbvg", 33L,
                                     "groovyyoyo", 55L,
                                     "roygbvroygbvroygbv", 103L);
        expectedTestResults.forEach((testLine, expectedTestResult) -> {
            var testResult = part2(testLine);

            log.info("Should be {}", expectedTestResult);
            log.info(resultMessage, testResult);

            if (testResult != expectedTestResult)
                log.error("The test result doesn't match the expected value.");
        });
        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines.getFirst()));
    }



    /**
     * Starting at a red waypoint, what distance would the program cause the
     * robot to travel?
     * 
     * @param program The single line read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final String program) {
        var pattern = "roygbvroygbv";

        long distance = 0;
        int index = 0;

        for (char nextChar : program.toCharArray()) {
            // Locate the distance to the next char
            int nextCharIndex = pattern.indexOf(nextChar, index + 1);

            log.debug("robot travels distance {} to next {} waypoint", nextCharIndex - index, nextChar);

            // Update total distance
            distance += nextCharIndex - index;

            // Move index
            index = nextCharIndex % 6;

        }

        return distance;
    }



    /**
     * Starting at a red waypoint, what distance would the rearranged program
     * cause the robot to travel?
     * 
     * @param program The single line read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final String program) {
        var pattern = "roygbvroygbv";

        var cardinalityMap = CollectionUtils.getCardinalityMap(program.chars().mapToObj(c -> Character.valueOf((char) c)).toList());

        int index = 0;
        long distance = 0;
        StringBuilder result = new StringBuilder();
        int instructionsRemaining = program.length();
        while (instructionsRemaining-- > 0) {
            int nextDistance = 6;
            do {
                // Find the next furthest available character
                var nextChar = pattern.charAt(index + nextDistance);
                if (cardinalityMap.getOrDefault(nextChar, 0) > 0) {
                    // Decrease the count
                    cardinalityMap.merge(nextChar, -1, Integer::sum);
                    // Increment the distance
                    distance += nextDistance;
                    // Log the character
                    result.append(nextChar);
                    // Reset the index
                    index = (index + nextDistance) % 6;
                    // Stop checking
                    break;
                } else {
                    nextDistance--;
                }
            } while (nextDistance > 0);
        }
        log.debug(result.toString());

        return distance;
    }

}