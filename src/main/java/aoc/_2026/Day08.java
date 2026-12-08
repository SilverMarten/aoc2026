package aoc._2026;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/08
 * 
 * @author Paul Isnor
 *
 */
public class Day08 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day08.class);

    private static final String INPUT_TXT = "input/Day08.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day08.txt";



    public static void main(String[] args) {

        var resultMessage = "The password is {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = "dceacbed";
        var testResult = part1(testLines);

        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);

        if (expectedTestResult.equals(testResult))
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        // Read the real file
        List<String> lines = FileUtils.readFile(INPUT_TXT);
        log.info(resultMessage, part1(lines));

        // PART 2
        resultMessage = "{}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        //        expectedTestResult = 1_234_567_890;
        testResult = part2(testLines);

        if (expectedTestResult.equals(testResult))
            log.info(resultMessage, testResult);

        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines));
    }



    /**
     * Using the seed, password start, and password length given to you by the
     * Elves, what is the password?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static String part1(final List<String> lines) {

        var seed = lines.get(0).substring(6);
        var passwordStart = Integer.parseInt(lines.get(1).substring(16));
        var passwordLength = Integer.parseInt(lines.get(2).substring(17));

        log.debug("Seed: {}\nPassword start: {}\nPassword length: {}", seed, passwordStart, passwordLength);

        var seedLength = seed.length();
        char[] passwordBuffer = new char[seedLength + passwordStart + passwordLength + 100];

        // Start with the seed
        System.arraycopy(seed.toCharArray(), 0, passwordBuffer, 0, seedLength);
        log.debug("{}", passwordBuffer);

        for (int i = 0, d = seedLength; d < (passwordStart + passwordLength); i++, d += i) {
            var valueToAdd = StringUtils.reverse(String.copyValueOf(passwordBuffer, i, i + 1));

            System.arraycopy(valueToAdd.toCharArray(), 0, passwordBuffer, d, i + 1);

            log.debug("Step {}: {}", i + 1, String.copyValueOf(passwordBuffer, 0, d + i + 1));
        }

        return String.copyValueOf(passwordBuffer, passwordStart - 1, passwordLength);
    }



    /**
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static String part2(final List<String> lines) {

        return "";
    }

}