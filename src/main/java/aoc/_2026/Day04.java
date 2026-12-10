package aoc._2026;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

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
        resultMessage = "The total minimum number of required instructions required is: {}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = 16;
        List<String> testLines2 = Arrays.asList("""
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
            """.split("\n"));
        ;
        testResult = part2(testLines2);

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
     * What is the fewest number of instructions required to reprint the single
     * giant barcode?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        // Join the lines into a single barcode
        var barcode = lines.stream().collect(Collectors.joining());
        var barcodeLength = barcode.length();
        log.debug(barcode);

        BigInteger factorial = LongStream.rangeClosed(1, StringUtils.countMatches(barcode, "?"))
                                         .mapToObj(BigInteger::valueOf)
                                         .reduce(BigInteger.ONE, BigInteger::multiply);
        log.debug("There are colour {} permutations.", factorial);

        // Calling findMinInstructions would take a very long time; 2.5 minutes for the test data...

        // Repeat an increasing number of characters to see if it matches the rest of the line
        /*
        var barcodeLength = barcode.length();
        for (int instructions = 1; instructions < barcodeLength; instructions++) {
            //            String line = barcode.substring(0, instructions);
        
            // Split the string into chunks
            var chunks = slice(barcode, instructions);
            log.debug("{}", chunks);
        
            Queue<String> linesToCheck = new ArrayDeque<>();
        
            linesToCheck.offer(barcode.substring(0, instructions));
        
            while (!linesToCheck.isEmpty()) {
                var line = linesToCheck.poll();
                if (chunks.stream().allMatch(chunk -> barcodesMatch(line, chunk))) {
                    // If there are question marks
                    var questionMark = line.indexOf('?');
                    if (questionMark >= 0) {
                        // Replace the first one with all colours and re-queue the line
                        "roygbv".chars()
                                .mapToObj(c -> Character.valueOf((char) c))
                                .forEach(c -> linesToCheck.offer(Strings.CS.replaceOnce(line, "?", c.toString())));
                    }
                    // Otherwise, it is a match to all chunks
                    else {
                        log.debug("{} is a valid pattern.", line);
                        return instructions;
                    }
                }
            }
        
        }
        */
        // Nope
        /*
        var barcodeLength = barcode.length();
        for (int instructions = 1; instructions < barcodeLength; instructions++) {
            String line = barcode.substring(0, instructions);
        
            // Compare the characters one at a time
        //            if (barcodesMatch(line, barcode))
        //                return instructions;
        
            // Still have to do something about the question marks...
        
            // Replace the Nth index of a question mark with a character and re-test it
            int questionMarks = StringUtils.countMatches(line, '?');
            int questionMarkIndex = 1;
            String colours = "roygbv";
            Queue<String> linesToTest = new ArrayDeque<>();
            linesToTest.offer(line);
            while (!linesToTest.isEmpty()) {
                var testLine = linesToTest.poll();
        
                // For each colour
                for (int colourIndex = 0; colourIndex < colours.length(); colourIndex++) {
        
                    // Replace the first question mark with the next colour
                    var replacedLine = testLine.replaceFirst("\\?", "" + colours.charAt(colourIndex));
                    if (barcodesMatch(replacedLine, barcode)) {
                        // If there are no more question marks, it's a match
                        if (replacedLine.indexOf('?') < 0) {
                            log.debug("{} works", replacedLine);
                            return instructions;
                        } else {
                            // If not, re-queue it
                            linesToTest.offer(replacedLine);
                        }
                    }
        
                }
        
            }
        }*/

        // Really no

        // How about checking every nth character to see if it's a single colour or a question mark?

        for (int instructions = 1; instructions < barcodeLength; instructions++) {
            int validInstructions = 0;
            next_instruction:
            // Check the offsets too
            for (int offset = 0; offset < instructions; offset++) {
                char foundColour = '?';
                for (int i = 0; i + offset < barcodeLength; i += instructions) {
                    char foundChar = barcode.charAt(i + offset);
                    if (foundChar != '?') {
                        // If this is the first colour we encounter, store it
                        if (foundColour == '?')
                            foundColour = foundChar;

                        // If the found character doesn't match the colour, stop checking
                        if (foundChar != foundColour)
                            break next_instruction;
                    }
                }
                validInstructions++;
            }
            // If they were all valid...
            if (validInstructions == instructions)
                return instructions;
        }

        return barcodeLength;

    }



    /**
     * Slice a string into pieces of a certain size.
     * 
     * @param input The string to be sliced into substrings.
     * @param size The size of each substring.
     * @return A list of the resulting string, each of the given size; except
     *         the last, which may be shorter.
     */
    private static List<String> slice(String input, int size) {
        var strings = new ArrayList<String>();
        int index = 0;
        while (index < input.length() - size) {
            strings.add(input.substring(index, index + size));

            index += size;
        }
        // Catch the last one
        strings.add(input.substring(index));

        return strings;
    }



    /**
     * Compare a line of instructions to a barcode to see if they match. A
     * question mark matches any character in the other string in the same
     * position.
     * 
     * @param line The line of instructions to compare to <code>barcode</code>.
     * @param barcode The barcode to compare to <code>line</code>.
     * @return <code>true</code> if the instructions are a match for the
     *         barcode; <code>false</code> otherwise.
     */
    private static boolean barcodesMatch(String line, String barcode) {
        int barcodeLength = barcode.length();
        int instructions = line.length();

        for (int index = 0; index < barcodeLength; index++) {
            var lineChar = line.charAt(index % instructions);
            var barcodeChar = barcode.charAt(index);
            // If the characters don't match, and neither are question marks, return false
            if (!(lineChar == barcodeChar || lineChar == '?' || barcodeChar == '?')) {
                return false;
            }
        }

        return true;

    }

}