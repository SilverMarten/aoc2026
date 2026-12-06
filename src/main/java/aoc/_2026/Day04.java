package aoc._2026;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/04
 * 
 * @author Paul Cormier
 *
 */
public class Day04 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day04.class);

    private static final String INPUT_TXT = "input/Day04.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day04.txt";



    public static void main(String[] args) {

        var resultMessage = "The total minimum number of required instructions required is: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 16;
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
     * Figure out the fewest number of instructions required to reprint each
     * barcode in the list. What is the total number of required instructions?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        return lines.stream()
                    .mapToInt(Day04::findMinInstructions)
                    .asLongStream()
                    .sum();
    }



    /**
     * Given a line representing a barcode, find the minimum instructions that
     * when repeated reproduce the barcode.
     * 
     * @param pattern The barcode pattern to reproduce
     * @return The minimum number of instructions to reproduce the barcode.
     */
    private static int findMinInstructions(String pattern) {

        log.debug(pattern);
        // Replace question marks to make it a regex
        var regex = Pattern.compile(pattern.replace('?', '.'));

        // Repeat an increasing number of characters to see if it matches the rest of the line
        var patternLength = pattern.length();
        for (int instructions = 1; instructions < patternLength; instructions++) {
            String line = pattern.substring(0, instructions);

            // Replace question marks in line with possible colours
            for (String candidate : replaceQuestionMarks(line)) {

                var barcode = StringUtils.repeat(candidate, patternLength / instructions + 1).substring(0, patternLength);
                // Compare with the given pattern
                if (regex.matcher(barcode).matches()) {
                    log.debug(line);
                    return instructions;
                }
            }
        }

        return patternLength;
    }



    /**
     * Replace all questions marks with all permutations of the characters
     * "roygbv".
     * 
     * @param line The line, potentially containing question marks to be
     *            replaced.
     * @return All permutations of the question marks replaced with the
     *         characters "roygbv", or the original line if it contains no
     *         question marks.
     */
    private static List<String> replaceQuestionMarks(String line) {
        if (line.contains("?")) {
            return "roygbv".chars()
                           .mapToObj(c -> Character.valueOf((char) c))
                           .flatMap(c -> replaceQuestionMarks(line.replaceFirst("\\?", c.toString())).stream())
                           .toList();
        } else {
            return Arrays.asList(line);
        }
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