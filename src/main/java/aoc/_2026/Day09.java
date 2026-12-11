package aoc._2026;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.Range;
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

    private static final String TEST_INPUT_2_TXT = "testInput/Day09-2.txt";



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

        // Read the second test file
        testLines = FileUtils.readFile(TEST_INPUT_2_TXT);

        expectedTestResult = 1_853_455;
        testResult = part1(testLines);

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
        var rowRange = Range.of(1, rows);
        var columnRange = Range.of(1, columns);

        log.atDebug()
           .setMessage("The map:\n{}")
           .addArgument(Coordinate.printMap(rows, columns, map, t -> t.type.character))
           .log();

        Queue<Coordinate> coordinatesToCheck = new ArrayDeque<>();
        coordinatesToCheck.addAll(map.keySet());

        // First check the corners
        for (Coordinate corner : Arrays.asList(Coordinate.of(1, 1),
                                               Coordinate.of(1, columns),
                                               Coordinate.of(rows, 1),
                                               Coordinate.of(rows, columns))) {
            if (map.containsKey(corner))
                continue;

            Trace newTrace = checkForConnection(map, rowRange, columnRange, corner);

            // Add any new traces to the queue to be checked
            if (newTrace != null) {
                log.debug("Adding a {} to {}.", newTrace, corner);
                map.put(corner, newTrace);
                coordinatesToCheck.offer(newTrace.coordinates);
            }
        }

        // Check the orthogonal neighbours of all known traces
        while (!coordinatesToCheck.isEmpty()) {
            Coordinate startingPoint = coordinatesToCheck.poll();

            var coordinates = startingPoint.findOrthogonalAdjacent()
                                           .stream()
                                           .filter(c -> !map.containsKey(c) &&
                                                        rowRange.contains(c.getRow()) &&
                                                        columnRange.contains(c.getColumn()))
                                           .toList();

            for (Coordinate neighbour : coordinates) {
                if (map.containsKey(neighbour))
                    continue;

                Trace newTrace = checkForConnection(map, rowRange, columnRange, neighbour);

                // Add any new traces to the queue to be checked
                if (newTrace != null) {
                    log.debug("Adding a {} to {}.", newTrace, neighbour);
                    map.put(neighbour, newTrace);
                    coordinatesToCheck.offer(newTrace.coordinates);
                }

            }
        }

        log.atDebug()
           .setMessage("Final map:\n{}")
           .addArgument(Coordinate.printMap(rows, columns, map, t -> t.type.character))
           .log();

        return map.values().stream().mapToLong(Trace::getCost).sum();
    }



    private static Trace checkForConnection(Map<Coordinate, Trace> map, Range<Integer> rowRange, Range<Integer> columnRange,
                                            Coordinate neighbour) {
        Trace newTrace = null;
        var emptySpaces = neighbour.findOrthogonalAdjacent().stream()
                                   .filter(c -> !map.containsKey(c) &&
                                                rowRange.contains(c.getRow()) &&
                                                columnRange.contains(c.getColumn()))
                                   .toList();

        var traceSpaces = neighbour.findOrthogonalAdjacent().stream()
                                   .filter(c -> map.containsKey(c) && map.get(c).canConnectTo(neighbour))
                                   .toList();

        // If there are only two open spaces, connect them
        if (emptySpaces.size() == 2 && traceSpaces.isEmpty()) {
            newTrace = Trace.connect(neighbour, emptySpaces.get(0), emptySpaces.get(1));
        }
        // If there are exactly two traces which can be connected to, connect them
        else if (traceSpaces.size() == 2) {
            newTrace = Trace.connect(neighbour, traceSpaces.get(0), traceSpaces.get(1));

        }

        // If there is exactly one open space and one trace which can be connected to, connect them
        else if (emptySpaces.size() == 1 && traceSpaces.size() == 1) {
            newTrace = Trace.connect(neighbour, emptySpaces.get(0), traceSpaces.get(0));
        }
        return newTrace;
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

        /** The location on the circuit board. */
        private final Coordinate coordinates;

        /** The type of trace. */
        private final Type type;



        Trace(Coordinate coordinates, char character) {
            this.coordinates = coordinates;
            this.type = Type.MAP.get(character);
        }



        /**
         * @return The number of milliseconds required to print this trace.
         */
        long getCost() {
            return this.type.printTime * (this.coordinates.getRow() + 1000L * (this.coordinates.getColumn() - 1));
        }



        /**
         * @param neighbour The coordinates of the neighbouring location
         * @return <code>true</code> if this trace can connect to that location,
         *         <code>false</code> otherwise.
         */
        boolean canConnectTo(Coordinate neighbour) {
            // The # doesn't connect to anything.
            if (this.type == Type.HASH)
                return false;

            return switch (this.coordinates.orthogonalDirectionTo(neighbour)) {
                case UP -> Type.UP.contains(this.type);
                case DOWN -> Type.DOWN.contains(this.type);
                case LEFT -> Type.LEFT.contains(this.type);
                case RIGHT -> Type.RIGHT.contains(this.type);
                case null -> false;
                default -> false;
            };

        }



        /**
         * Create a new trace that connects the two locations.
         * 
         * @param coordinates The location for the new trace.
         * @param c1 One location to connect to the other.
         * @param c2 One location to connect to the other.
         * @return A new {@link Trace} connecting the two given traces, if it is
         *         possible to connect them; <code>null</code> otherwise.
         */
        static Trace connect(Coordinate coordinates, Coordinate c1, Coordinate c2) {
            var direction1 = c1.orthogonalDirectionTo(coordinates);
            var direction2 = c2.orthogonalDirectionTo(coordinates);

            Type type = switch (direction1) {
                case UP -> {
                    yield switch (direction2) {
                        case UP -> null;
                        case DOWN -> Type.BAR;
                        case LEFT -> Type.EFF;
                        case RIGHT -> Type.SEVEN;
                        default -> null;
                    };
                }
                case DOWN -> {
                    yield switch (direction2) {
                        case UP -> Type.BAR;
                        case DOWN -> null;
                        case LEFT -> Type.ELL;
                        case RIGHT -> Type.JAY;
                        default -> null;
                    };
                }
                case LEFT -> {
                    yield switch (direction2) {
                        case UP -> Type.EFF;
                        case DOWN -> Type.ELL;
                        case LEFT -> null;
                        case RIGHT -> Type.LINE;
                        default -> null;
                    };
                }
                case RIGHT -> {
                    yield switch (direction2) {
                        case UP -> Type.SEVEN;
                        case DOWN -> Type.JAY;
                        case LEFT -> Type.LINE;
                        case RIGHT -> null;
                        default -> null;
                    };
                }
                default -> null;
            };
            return new Trace(coordinates, type.character);
        }



        @Override
        public String toString() {
            return String.valueOf(type.character);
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



            static final EnumSet<Type> UP = EnumSet.of(BAR, ELL, JAY);

            static final EnumSet<Type> DOWN = EnumSet.of(BAR, SEVEN, EFF);

            static final EnumSet<Type> LEFT = EnumSet.of(LINE, SEVEN, JAY);

            static final EnumSet<Type> RIGHT = EnumSet.of(LINE, EFF, ELL);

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