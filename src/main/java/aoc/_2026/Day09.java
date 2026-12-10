package aoc._2026;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.LoggerFactory;

import aoc.Coordinate;
import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/09
 * 
 * @author Paul Isnor
 *
 */
public class Day09 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day09.class);

    private static final String INPUT_TXT = "input/Day09.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day09.txt";



    public static void main(String[] args) {

        var resultMessage = "It would take {} microseconds to print the partial PCB.";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 290_521;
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
     * How many microseconds would it take to print a partially-repaired
     * mainboard with as many traces as you can deduce?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        // Map the known circuit board traces
        var map = Coordinate.mapCoordinates(lines, '.', Trace::new);
        var rows = lines.size();
        var columns = lines.getFirst().length();

        log.atDebug()
           .setMessage("The map:\n{}")
           .addArgument(Coordinate.printMap(rows, columns, map, t -> t.type.character))
           .log();

        return map.values().stream().mapToLong(Trace::getCost).sum();
    }



    /**
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        return -1;
    }



    /**
     * The representation of a trace on the circuit board.
     */
    private static class Trace {

        /** The original character. */
        private final char character;

        /** The location on the circuit board. */
        private final Coordinate coordinates;

        /** The type of trace. */
        private final Type type;



        Trace(Coordinate coordinates, char character) {
            this.coordinates = coordinates;
            this.character = character;
            this.type = Type.MAP.get(character);
        }



        /**
         * @return The number of milliseconds required to print this trace.
         */
        long getCost() {
            return this.type.printTime * (this.coordinates.getRow() - 1 + 1000L * (this.coordinates.getColumn() - 1));
        }



        @Override
        public String toString() {
            return String.valueOf(character);
        }



        /** The types of traces. */
        enum Type {

            BAR('|', 2),
            LINE('-', 3),
            EFF('F', 5),
            SEVEN('7', 7),
            ELL('L', 11),
            JAY('J', 13),
            HASH('#', 0);



            static final Map<Character, Type> MAP = Stream.of(Type.values()).collect(Collectors.toMap(t -> t.character, t -> t));

            char character;

            long printTime;



            /**
             * Construct a new Trace.
             * 
             * @param character The character that represents it in the map.
             * @param printTime The base time to print the trace.
             */
            Type(char character, long printTime) {
                this.character = character;
                this.printTime = printTime;
            }
        }
    }

}