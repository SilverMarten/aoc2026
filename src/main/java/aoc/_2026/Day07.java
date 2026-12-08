package aoc._2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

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

    private static final String SHOVEL = "SHOVEL";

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

        log.setLevel(Level.DEBUG);
        log.info(resultMessage, part2(lines));
    }



    /**
     * What are the coordinates of the SHOVEL?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static Coordinate part1(final List<String> lines) {

        Map<String, Coordinate> locations = computeCoordinates(lines);

        log.debug("{}", locations);

        return locations.get(SHOVEL);
    }



    /**
     * Given a list of relative locations, compute all locations needed to find
     * "SHOVEL."
     * 
     * @param lines The lines to parse for location information
     * @return A map of found locations.
     */
    private static Map<String, Coordinate> computeCoordinates(final List<String> lines) {
        // Names of coordinates to be computed
        Set<String> names = lines.stream()
                                 .map(line -> line.substring(0, line.indexOf(' ')))
                                 .collect(Collectors.toSet());

        log.debug("There are {} names initially.", names.size());

        // Map of named points
        Map<String, Coordinate> locations = new HashMap<>();

        // Queue of lines to be processed
        Queue<String> linesToBeProcessed = new ArrayDeque<>();

        Queue<String> nextLinesToBeProcessed = new ArrayDeque<>(lines);
        int lastTime = 0;
        while (!nextLinesToBeProcessed.isEmpty()) {
            // Watch for no progress since the last pass
            if (lastTime == nextLinesToBeProcessed.size())
                break;

            lastTime = nextLinesToBeProcessed.size();
            linesToBeProcessed.addAll(nextLinesToBeProcessed);
            nextLinesToBeProcessed.clear();

            // For each line
            while (!linesToBeProcessed.isEmpty()) {

                // Determine the type (how many named points are there?)
                switch (linesToBeProcessed.poll()) {

                    // Named location
                    case String line when line.matches("[A-Z]+ is at [0-9,]+") -> {
                        log.trace("Named location: {}", line);
                        String locationName = line.substring(0, line.indexOf(' '));
                        String[] coordinates = line.substring(line.indexOf("at ") + 3).split(",");
                        var location = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                        locations.put(locationName, location);
                    }

                    // Relative position
                    case String line when line.matches("[A-Z]+ is [0-9,+-]+ from [A-Z]+") -> {
                        log.trace("Relative position: {}", line);

                        String locationName = line.substring(0, line.indexOf(' '));
                        // Is the other point known?
                        String otherLocationName = line.substring(line.indexOf("from ") + 5);
                        names.add(otherLocationName);
                        if (locations.containsKey(otherLocationName)) {
                            String[] coordinates = line.substring(line.indexOf("is ") + 3, line.indexOf(" from")).split(",");
                            var offset = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));

                            var location = locations.get(otherLocationName).translate(offset);
                            locations.put(locationName, location);

                        }
                        // But the reverse is also true
                        else if (locations.containsKey(locationName)) {
                            String[] coordinates = line.substring(line.indexOf("is ") + 3, line.indexOf(" from")).split(",");
                            var offset = Coordinate.of(-Integer.parseInt(coordinates[0]), -Integer.parseInt(coordinates[1]));

                            var location = locations.get(locationName).translate(offset);
                            locations.put(otherLocationName, location);
                        } else {
                            log.trace("Could not find {}", otherLocationName);
                            // Re-queue the line to be processed later
                            nextLinesToBeProcessed.offer(line);
                        }
                    }

                    // Midpoint
                    case String line when line.matches("[A-Z]+ is between [A-Z]+ and [A-Z]+") -> {
                        log.trace("Midpoint: {}", line);

                        String locationName = line.substring(0, line.indexOf(' '));
                        // Are the other two points known?
                        String otherLocationName1 = line.substring(line.indexOf("between ") + 8, line.indexOf(" and "));
                        String otherLocationName2 = line.substring(line.indexOf("and ") + 4);
                        names.add(otherLocationName1);
                        names.add(otherLocationName2);
                        if (locations.containsKey(otherLocationName1) && locations.containsKey(otherLocationName2)) {
                            var location1 = locations.get(otherLocationName1);
                            var location2 = locations.get(otherLocationName2);

                            var r1 = location1.getRow();
                            var r2 = location2.getRow();
                            var c1 = location1.getColumn();
                            var c2 = location2.getColumn();
                            var location = Coordinate.of(Math.min(r1, r2) + Math.abs(r1 - r2) / 2,
                                                         Math.min(c1, c2) + Math.abs(c1 - c2) / 2);

                            locations.put(locationName, location);
                        }
                        // Only two of the locations need to be known to calculate the other
                        else if (locations.containsKey(locationName) &&
                                 (locations.containsKey(otherLocationName1) || locations.containsKey(otherLocationName2))) {
                            var location1 = locations.get(locationName);
                            var location2 = locations.getOrDefault(otherLocationName1, locations.get(otherLocationName2));

                            var r1 = location1.getRow();
                            var r2 = location2.getRow();
                            var c1 = location1.getColumn();
                            var c2 = location2.getColumn();
                            var location = Coordinate.of(Math.min(r1, r2) + Math.abs(r1 - r2) * 2,
                                                         Math.min(c1, c2) + Math.abs(c1 - c2) * 2);

                            locations.put(locationName, location);
                        } else {
                            log.trace("Could not find {} and {}", otherLocationName1, otherLocationName2);
                            // Re-queue the line to be processed later
                            nextLinesToBeProcessed.offer(line);
                        }
                    }

                    default -> log.warn("Line is not correctly formatted.");
                }
            }
        }

        log.debug("There are {} names at the end.", names.size());

        log.debug("There are {} unresolved lines:\n{}", nextLinesToBeProcessed.size(), nextLinesToBeProcessed);
        return locations;

    }



    /**
     * What are the coordinates of the X?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static Coordinate part2(final List<String> lines) {

        // Replace the synonyms...
        List<String> synonyms = new ArrayList<>();
        String synonymPattern = "%s is +0,-0 from %s";

        int lastLines = 0;

        List<String> previousSynonyms = new ArrayList<>();

        while (lastLines != lines.size()) {
            lastLines = lines.size();

            var translations = lines.stream()
                                    .filter(l -> l.indexOf(" from ") > 0)
                                    .map(line -> {
                                        String[] coordinates = line.substring(line.indexOf("is ") + 3, line.indexOf(" from")).split(",");
                                        var offset = Coordinate.of(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));
                                        return new Translation(line.substring(0, line.indexOf(' ')),
                                                               line.substring(line.indexOf("from ") + 5),
                                                               offset);
                                    })
                                    .toList();

            for (var t1 : translations) {
                var synonym = translations.stream()
                                          .filter(t2 -> !t1.equals(t2) &&
                                                        t1.distance.equals(t2.distance) &&
                                                        (t1.name.equals(t2.name) || t1.otherName.equals(t2.otherName)))
                                          .findAny();
                synonym.ifPresent(s -> {
                    if (t1.name.equals(s.name))
                        synonyms.add(synonymPattern.formatted(t1.otherName, s.otherName));
                    else
                        synonyms.add(synonymPattern.formatted(t1.name, s.name));
                });

            }

            var bisections = lines.stream()
                                  .filter(l -> l.indexOf(" between ") > 0)
                                  .map(line -> new Bisection(line.substring(0, line.indexOf(' ')),
                                                             line.substring(line.indexOf("between ") + 8, line.indexOf(" and ")),
                                                             line.substring(line.indexOf("and ") + 4)))
                                  .toList();
            for (var b1 : bisections) {
                var synonym = bisections.stream()
                                        .filter(b2 -> !b1.equals(b2) &&
                                                      (b1.name.equals(b2.name) ||
                                                       b1.otherName1.equals(b2.otherName1) ||
                                                       b1.otherName2.equals(b2.otherName2)))
                                        .findAny();
                synonym.ifPresent(s -> {
                    if (b1.name.equals(s.name) && b1.otherName1.equals(s.otherName1))
                        synonyms.add(synonymPattern.formatted(b1.otherName2, s.otherName2));
                    else if (b1.name.equals(s.name) && b1.otherName2.equals(s.otherName2))
                        synonyms.add(synonymPattern.formatted(b1.otherName1, s.otherName1));
                    else if (b1.otherName1.equals(s.otherName1) && b1.otherName2.equals(s.otherName2))
                        synonyms.add(synonymPattern.formatted(b1.name, s.name));
                });

            }

            synonyms.removeAll(previousSynonyms);
            previousSynonyms.addAll(synonyms);

            log.debug("Found {} new synonymns.", synonyms.size());

            lines.addAll(synonyms);
        }

        // Map of named points
        Map<String, Coordinate> locations = computeCoordinates(lines);

        log.info("There are {} known locations.", locations.size());
        log.debug("These are the found locations:\n{}", locations);

        if (locations.containsKey("X")) {
            log.info("Found it!");
            return locations.get("X");
        }

        //        int minRow = Integer.MAX_VALUE;
        //        int minColumn = Integer.MAX_VALUE;
        //        int maxRow = 0;
        //        int maxColumn = 0;
        //
        //        for (Coordinate location : locations.values()) {
        //            minRow = Math.min(minRow, location.getRow());
        //            minColumn = Math.min(minColumn, location.getColumn());
        //            maxRow = Math.max(maxRow, location.getRow());
        //            maxColumn = Math.max(maxColumn, location.getColumn());
        //        }
        //
        //        log.atInfo().setMessage("The map would be contain {} locations and be from ({},{}) to ({},{}).")
        //           //        .setMessage("Here is the map from ({},{}) to ({},{}):\n{}")
        //           .addArgument(locations.size())
        //           .addArgument(minRow)
        //           .addArgument(minColumn)
        //           .addArgument(maxRow)
        //           .addArgument(maxColumn)
        //           //           .addArgument(Coordinate.printMap(minRow, minColumn, maxRow, maxColumn, new HashSet<>(locations.values())))
        //           .log();

        return null;
    }



    record Translation(String name, String otherName, Coordinate distance) {
    };

    record Bisection(String name, String otherName1, String otherName2) {
    };

}