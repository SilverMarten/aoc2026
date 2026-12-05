package aoc._2026;

import java.util.List;
import java.util.Map;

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

        var resultMessage1 = "Starting at a red waypoint, the robot would travel: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        var expectedTestResults = Map.of("obbvb", 16L,
                                         "roygbv", 11L,
                                         "vbgyor", 30L,
                                         "vvvvvv", 35L);
        expectedTestResults.forEach((testLine, expectedTestResult) -> {
            var testResult = part1(testLine);

            log.info("Should be {}", expectedTestResult);
            log.info(resultMessage1, testResult);

            if (testResult != expectedTestResult)
                log.error("The test result doesn't match the expected value.");
        });
        log.setLevel(Level.INFO);

        // Read the real file
        List<String> lines = FileUtils.readFile(INPUT_TXT);
        log.info(resultMessage1, part1(lines.getFirst()));

        // PART 2
        var resultMessage2 = "{}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);
        /*
        expectedTestResult = 1_234_567_890;
        testResult = part2(testLines);
        
        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);
        
        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");
        */
        log.setLevel(Level.INFO);

        log.info(resultMessage2, part2(lines));
    }



    /**
     * Starting at a red waypoint, what distance would the program cause the
     * robot to travel?
     * 
     * @param line The single line read from the input.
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
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        return -1;
    }

}