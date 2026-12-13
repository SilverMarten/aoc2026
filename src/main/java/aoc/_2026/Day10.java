package aoc._2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.stream.Collectors;

import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.Range;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.LoggerFactory;

import aoc.Coordinate;
import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/10
 * 
 * @author Paul Isnor
 *
 */
public class Day10 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day10.class);

    private static final String INPUT_TXT = "input/Day10.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day10.txt";



    public static void main(String[] args) {

        var resultMessage = "If you multiply together the minimum instructions required for each region you get: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 48_384;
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
     * For each region, determine the minimum number of instructions required to
     * move every robot in that region into its own shelter. What do you get if
     * you multiply these values together?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        // Map the periods and ignore the walls
        var map = Coordinate.mapCoordinates(lines, '#');
        var rows = lines.size();

        // Find the blank lines which divide the sections
        List<Range<Integer>> sections = new ArrayList<>();
        int nextSectionStart = 1;
        int blankLine = 1;
        for (String line : lines) {
            if (StringUtils.isBlank(line)) {
                sections.add(Range.of(nextSectionStart, blankLine - 1));
                nextSectionStart = blankLine + 1;
            }

            blankLine++;
        }
        sections.add(Range.of(nextSectionStart, rows));

        log.debug("Sections:\n{}", sections);

        // Find the starting points
        var startPoints = map.entrySet().stream().filter(e -> e.getValue() == '@').map(Entry::getKey).collect(Collectors.toSet());

        // Keep a map of the distance to each point
        Map<Coordinate, Long> distances = new HashMap<>();
        startPoints.forEach(c -> distances.put(c, 0L));

        // Work through each point, finding orthogonal neighbours, and recording the distance to them
        Queue<Coordinate> locationsToCheck = new ArrayDeque<>();
        locationsToCheck.addAll(startPoints);

        while (!locationsToCheck.isEmpty()) {
            var location = locationsToCheck.poll();
            var distanceToNeighbour = distances.get(location) + 1;

            location.findOrthogonalAdjacent()
                    .stream()
                    .filter(c -> map.containsKey(c) && !distances.containsKey(c))
                    .forEach(c -> {
                        distances.put(c, distanceToNeighbour);
                        locationsToCheck.offer(c);
                    });

        }

        log.debug("Distances:\n{}", distances);

        // Find the end points
        var endPoints = map.entrySet().stream().filter(e -> e.getValue() == 'S').map(Entry::getKey).collect(Collectors.toSet());

        // Add up the section totals and find the product
        Map<Range<Integer>, Long> sectionTotals = new HashMap<>();
        sections.forEach(s -> sectionTotals.put(s, 0L));

        log.debug("End points: {}", endPoints);
        endPoints.forEach(c -> sectionTotals.merge(IterableUtils.find(sections, r -> r.contains(c.getRow())),
                                                   distances.get(c),
                                                   Long::sum));

        return sectionTotals.values().stream().mapToLong(Long::longValue).reduce(Math::multiplyExact).orElse(0);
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