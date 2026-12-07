package aoc._2026;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.slf4j.LoggerFactory;

import aoc.Coordinate;
import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/07
 * 
 * @author Paul Isnor
 *
 */
public class Day07 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day07.class);

    private static final String INPUT_TXT = "input/Day07.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day07.txt";



    public static void main(String[] args) {

        var resultMessage = "The SHOVEL is at: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = Coordinate.of(10185, 13797);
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
        resultMessage = "The coordinates of the X are: {}";

        log.info("Part 2:");
        //        log.setLevel(Level.DEBUG);
        //
        //        //        expectedTestResult = 1_234_567_890;
        //        testResult = part2(testLines);
        //
        //        log.info("Should be {}", expectedTestResult);
        //        log.info(resultMessage, testResult);
        //
        //        if (!expectedTestResult.equals(testResult))
        //            log.error("The test result doesn't match the expected value.");
        //
        //        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines));
    }



    /**
     * What are the coordinates of the SHOVEL?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static Coordinate part1(final List<String> lines) {

        // Map of named points
        Map<String, Coordinate> locations = new HashMap<>();

        // Queue of lines to be processed
        Queue<String> linesToBeProcessed = new ArrayDeque<>(lines);

        // For each line
        while (!linesToBeProcessed.isEmpty()) {

            // Determine the type (how many named points are there?)
            switch (linesToBeProcessed.poll()) {

                // Named location
                case String line when line.matches("[A-Z]+ is at [0-9,]+") -> {
                    log.debug("Named location: {}", line);
                    String locationName = line.substring(0, line.indexOf(' '));
                    String[] coordinates = line.substring(line.indexOf("at ") + 3).split(",");
                    var location = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                    // Stop when we know where SHOVEL is
                    if ("SHOVEL".equals(locationName))
                        return location;
                    else
                        locations.put(locationName, location);
                }

                // Relative position
                case String line when line.matches("[A-Z]+ is [0-9,+-]+ from [A-Z]+") -> {
                    log.trace("Relative position: {}", line);

                    // Is the other point known?
                    String otherLocationName = line.substring(line.indexOf("from ") + 5);
                    if (locations.containsKey(otherLocationName)) {
                        String locationName = line.substring(0, line.indexOf(' '));
                        String[] coordinates = line.substring(line.indexOf("is ") + 3, line.indexOf(" from")).split(",");
                        var offset = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                        var location = locations.get(otherLocationName).translate(offset);
                        // Stop when we know where SHOVEL is
                        if ("SHOVEL".equals(locationName))
                            return location;
                        else
                            locations.put(locationName, location);

                    } else {
                        log.debug("Could not find {}", otherLocationName);
                        // Re-queue the line to be processed later
                        linesToBeProcessed.offer(line);
                    }
                }

                // Midpoint
                case String line when line.matches("[A-Z]+ is between [A-Z]+ and [A-Z]+") -> {
                    log.trace("Midpoint: {}", line);

                    // Are the two points known?
                    String otherLocationName1 = line.substring(line.indexOf("between ") + 8, line.indexOf(" and "));
                    String otherLocationName2 = line.substring(line.indexOf("and ") + 4);
                    if (locations.containsKey(otherLocationName1) && locations.containsKey(otherLocationName2)) {
                        String locationName = line.substring(0, line.indexOf(' '));
                        var location1 = locations.get(otherLocationName1);
                        var location2 = locations.get(otherLocationName2);

                        var r1 = location1.getRow();
                        var r2 = location2.getRow();
                        var c1 = location1.getColumn();
                        var c2 = location2.getColumn();
                        var location = Coordinate.of(Math.min(r1, r2) + Math.abs(r1 - r2) / 2, Math.min(c1, c2) + Math.abs(c1 - c2) / 2);

                        // Stop when we know where SHOVEL is
                        if ("SHOVEL".equals(locationName))
                            return location;
                        else

                            locations.put(locationName, location);
                    } else {
                        log.debug("Could not find {} and {}", otherLocationName1, otherLocationName2);
                        // Re-queue the line to be processed later
                        linesToBeProcessed.offer(line);
                    }
                }

                default -> log.warn("Line is not correctly formatted.");
            }
        }

        log.debug("{}", locations);

        log.error("Could not determine the location of SHOVEL.");
        return null;
    }



    /**
     * What are the coordinates of the X?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static Coordinate part2(final List<String> lines) {

        // Map of named points
        Map<String, Coordinate> locations = new HashMap<>();

        // Queue of lines to be processed
        Queue<String> linesToBeProcessed = new ArrayDeque<>(lines);

        // For each line
        search: while (!linesToBeProcessed.isEmpty()) {

            // Determine the type (how many named points are there?)
            switch (linesToBeProcessed.poll()) {

                // Named location
                case String line when line.matches("[A-Z]+ is at [0-9,]+") -> {
                    log.debug("Named location: {}", line);
                    String locationName = line.substring(0, line.indexOf(' '));
                    String[] coordinates = line.substring(line.indexOf("at ") + 3).split(",");
                    var location = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                    locations.put(locationName, location);
                    // Stop when we know where SHOVEL is
                    if ("SHOVEL".equals(locationName))
                        break search;
                }

                // Relative position
                case String line when line.matches("[A-Z]+ is [0-9,+-]+ from [A-Z]+") -> {
                    log.trace("Relative position: {}", line);

                    // Is the other point known?
                    String otherLocationName = line.substring(line.indexOf("from ") + 5);
                    if (locations.containsKey(otherLocationName)) {
                        String locationName = line.substring(0, line.indexOf(' '));
                        String[] coordinates = line.substring(line.indexOf("is ") + 3, line.indexOf(" from")).split(",");
                        var offset = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                        var location = locations.get(otherLocationName).translate(offset);
                        locations.put(locationName, location);
                        // Stop when we know where SHOVEL is
                        if ("SHOVEL".equals(locationName))
                            break search;

                    } else {
                        log.debug("Could not find {}", otherLocationName);
                        // Re-queue the line to be processed later
                        linesToBeProcessed.offer(line);
                    }
                }

                // Midpoint
                case String line when line.matches("[A-Z]+ is between [A-Z]+ and [A-Z]+") -> {
                    log.trace("Midpoint: {}", line);

                    // Are the two points known?
                    String otherLocationName1 = line.substring(line.indexOf("between ") + 8, line.indexOf(" and "));
                    String otherLocationName2 = line.substring(line.indexOf("and ") + 4);
                    if (locations.containsKey(otherLocationName1) && locations.containsKey(otherLocationName2)) {
                        String locationName = line.substring(0, line.indexOf(' '));
                        var location1 = locations.get(otherLocationName1);
                        var location2 = locations.get(otherLocationName2);

                        var r1 = location1.getRow();
                        var r2 = location2.getRow();
                        var c1 = location1.getColumn();
                        var c2 = location2.getColumn();
                        var location = Coordinate.of(Math.min(r1, r2) + Math.abs(r1 - r2) / 2, Math.min(c1, c2) + Math.abs(c1 - c2) / 2);

                        locations.put(locationName, location);
                        // Stop when we know where SHOVEL is
                        if ("SHOVEL".equals(locationName))
                            break search;
                    } else {
                        log.debug("Could not find {} and {}", otherLocationName1, otherLocationName2);
                        // Re-queue the line to be processed later
                        linesToBeProcessed.offer(line);
                    }
                }

                default -> log.warn("Line is not correctly formatted.");
            }
        }

        log.info("These are the found locations:\n{}", locations);

        int minRow = Integer.MAX_VALUE;
        int minColumn = Integer.MAX_VALUE;
        int maxRow = 0;
        int maxColumn = 0;

        for (Coordinate location : locations.values()) {
            minRow = Math.min(minRow, location.getRow());
            minColumn = Math.min(minColumn, location.getColumn());
            maxRow = Math.max(maxRow, location.getRow());
            maxColumn = Math.max(maxColumn, location.getColumn());
        }

        log.atInfo().setMessage("Here is the map from ({},{}) to ({},{}):\n{}")
           .addArgument(minRow)
           .addArgument(minColumn)
           .addArgument(maxRow)
           .addArgument(maxColumn)
           .addArgument(Coordinate.printMap(minRow, minColumn, maxRow, maxColumn, new HashSet<>(locations.values())))
           .log();

        return null;
    }

}