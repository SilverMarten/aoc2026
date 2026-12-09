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

        if (!expectedTestResult.equals(testResult))
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        // Read the real file
        List<String> lines = FileUtils.readFile(INPUT_TXT);
        log.info(resultMessage, part1(lines));

        // PART 2
        //        resultMessage = "{}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = "edebcaac";
        log.info("Should be {}", expectedTestResult);
        testResult = part2(testLines);

        log.info(resultMessage, testResult);

        if (!expectedTestResult.equals(testResult))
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

        var n = (-1 + Math.sqrt(1. - 4 * (2 * seedLength - 2 * passwordStart - 2 * passwordLength))) / 2.;
        int steps = (int) (Math.floor(n) + 1);

        log.info("{} steps are needed to make the password buffer long enough.", steps);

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
     * Add 100000000000000 to your password start. What is the new password?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static String part2(final List<String> lines) {

        var seed = lines.get(0).substring(6);
        var seedLength = seed.length();
        var passwordStart = Long.parseLong(lines.get(1).substring(16)) + 100_000_000_000_000L;
        var passwordLength = Integer.parseInt(lines.get(2).substring(17));

        // Obviously can't make an array that long...

        // The starting n elements of the array is irrelevant after they are copied to the end

        // How many steps are needed?

        // Triangular number for n + seedLength > passwordStart + passwordLength
        // (n^2 + n)/2 + seedLength = passwordStart + passwordLength
        // n^2 + n + 2seedLength - 2passwordStart - 2passwordLength = 0
        // n = (-1 + sqrt(1-4(2seedLength - 2passwordStart - 2passwordLength)))/2
        var n = (int) (Math.floor((-1 + Math.sqrt(1. - 4 * (2 * seedLength - 2 * passwordStart - 2 * passwordLength))) / 2.));
        int steps = n + 1;

        log.info("{} steps are needed to make the password buffer long enough.", steps);

        // Or are there?

        // After n steps the line would be x long
        // x = (n^2 + n)/2 + seedLength

        // The next step would be to copy the nth to 2nth characters to the end
        // That would start at x and we'd only need the characters from passwordStart - x to passwordStart - x + passwordLength

        // For n of 14,142,135, x would be 99,999,998,250,180
        // For steps of 14,142,136, x would be 100,000,012,392,316

        // Fill only the start of the password buffer
        char[] passwordBuffer = new char[seedLength + 2 * steps];

        // Start with the seed
        System.arraycopy(seed.toCharArray(), 0, passwordBuffer, 0, seedLength);

        for (int i = 0, d = seedLength; d + i + 1 < passwordBuffer.length; i++, d += i) {
            if (d + i + 1 > passwordBuffer.length) {
                log.error("Failed at step {}, trying to insert into position {} of array length {}", i, d, passwordBuffer.length);
                return "";
            }

            var valueToAdd = StringUtils.reverse(String.copyValueOf(passwordBuffer, i, i + 1));
            System.arraycopy(valueToAdd.toCharArray(), 0, passwordBuffer, d, i + 1);
        }

        // Find the password in the last value to be copied.
        var valueToAdd = StringUtils.reverse(String.copyValueOf(passwordBuffer, steps, steps + 1));

        long x = (n * n + n) / 2L + seedLength;
        var password = valueToAdd.substring((int) (passwordStart - x) + 1, (int) (passwordStart - x + passwordLength) + 1);

        return password;
    }

}