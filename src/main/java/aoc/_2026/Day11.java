package aoc._2026;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Predicate;

import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/11
 * 
 * @author Paul Isnor
 *
 */
public class Day11 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day11.class);

    private static final String INPUT_TXT = "input/Day11.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day11.txt";



    public static void main(String[] args) {

        var resultMessage = "The location ID for 2026 is: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 3545;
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
     * What location ID does the logistics software report for item number 2026?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {
        AtomicLong acc = new AtomicLong(2026L);

        lines.stream()
             .map(Instruction::new)
             .forEach(i -> acc.getAndUpdate(i::execute));

        return acc.get();
    }



    /**
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        return -1;
    }



    static class Instruction {

        long value;

        Function<Long, Long> operation;

        long conditionValue;

        Predicate<Long> condition;

        static final Predicate<Long> TRUE = acc -> true;



        Instruction(String line) {
            String valueString;
            if (line.indexOf('+') >= 0) {
                this.operation = this::sum;
                valueString = line.indexOf('i') >= 0 ? line.substring(line.indexOf('+') + 1, line.indexOf('i') - 1)
                                                     : line.substring(line.indexOf('+') + 1);
            } else {
                this.operation = this::subtract;
                valueString = line.substring(line.indexOf('=') + 1, line.indexOf("- acc") - 1);
            }
            this.value = Long.parseLong(valueString.trim());

            if (line.indexOf('i') >= 0) {
                this.condition = line.indexOf('>') >= 0 ? this::greaterThan : this::lessThan;
                this.conditionValue = Long.parseLong(line.substring(Math.max(line.indexOf('>'), line.indexOf('<')) + 1).trim());
            } else {
                this.condition = TRUE;
            }

        }



        private long sum(long acc) {
            return acc + value;
        }



        private long subtract(long acc) {
            return value - acc;
        }



        private boolean greaterThan(long acc) {
            return acc > this.conditionValue;
        }



        private boolean lessThan(long acc) {
            return acc < this.conditionValue;
        }



        public long execute(long acc) {
            return (this.condition.test(acc)) ? this.operation.apply(acc) : acc;
        }

    }

}