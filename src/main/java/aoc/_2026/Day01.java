package aoc._2026;

import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/01
 * 
 * @author Paul Cormier
 *
 */
public class Day01 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day01.class);

    private static final String INPUT_TXT = "input/Day01.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day01.txt";



    public static void main(String[] args) {

        var resultMessage = "If you multiply the three most common IDs together you get: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 186_276;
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
        resultMessage = "If you multiply the three least common IDs together you get: {}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = 193_050;
        testResult = part2(testLines);

        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);

        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines));
    }



    /**
     * What do you get if you multiply together the three IDs which appear most
     * often?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        var cardinality = CollectionUtils.getCardinalityMap(lines);

        log.debug("{}", cardinality);

        return cardinality.entrySet()
                          .stream()
                          .sorted(Comparator.comparing(Entry<String, Integer>::getValue).reversed())
                          .limit(3)
                          .map(Entry::getKey)
                          .peek(log::debug)
                          .mapToLong(Long::valueOf)
                          .reduce(Math::multiplyExact)
                          .orElse(-1);
    }



    /**
     * 
     * What do you get if you multiply together the three IDs which appear the
     * least often?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        var cardinality = CollectionUtils.getCardinalityMap(lines);

        log.debug("{}", cardinality);

        return cardinality.entrySet()
                          .stream()
                          .sorted(Comparator.comparing(Entry<String, Integer>::getValue))
                          .limit(3)
                          .map(Entry::getKey)
                          .peek(log::debug)
                          .mapToLong(Long::valueOf)
                          .reduce(Math::multiplyExact)
                          .orElse(-1);
    }

}