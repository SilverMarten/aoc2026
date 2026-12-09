package aoc._2026;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.LoggerFactory;

import aoc.FileUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

/**
 * https://adventofcode.com/2026/day/05
 * 
 * @author Paul Isnor
 *
 */
public class Day05 {

    private static final Logger log = ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Day05.class);

    private static final String INPUT_TXT = "input/Day05.txt";

    private static final String TEST_INPUT_TXT = "testInput/Day05.txt";



    public static void main(String[] args) {

        var resultMessage = "The sum of every number reachable in at most three button presses is: {}";

        log.info("Part 1:");
        log.setLevel(Level.DEBUG);

        // Read the test file
        List<String> testLines = FileUtils.readFile(TEST_INPUT_TXT);

        var expectedTestResult = 4268;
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
        resultMessage = "The sum of every number reachable in any number of button presses is: {}";

        log.info("Part 2:");
        log.setLevel(Level.DEBUG);

        expectedTestResult = 35_332_647;
        testResult = part2(testLines);

        log.info("Should be {}", expectedTestResult);
        log.info(resultMessage, testResult);

        if (testResult != expectedTestResult)
            log.error("The test result doesn't match the expected value.");

        log.setLevel(Level.INFO);

        log.info(resultMessage, part2(lines));
    }



    /**
     * Considering just the buttons on the Elves' fancy microwave, what is the
     * sum of every number reachable in at most three button presses?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 1.
     */
    private static long part1(final List<String> lines) {

        // Parse the buttons
        List<Button> buttons = Stream.of(lines.getFirst().split(" "))
                                     .map(Button::new)
                                     .toList();

        // Try all the permutations of the buttons
        // Store the results
        Map<Long, String> results = new HashMap<>();
        // Memoize the state transitions ?

        for (var button1 : buttons) {
            long state1 = button1.pressButton(0);
            results.putIfAbsent(state1, button1.toString());
            for (var button2 : buttons) {
                long state2 = button2.pressButton(state1);
                results.putIfAbsent(state2, "%s%s".formatted(button1, button2));
                for (var button3 : buttons) {
                    long state3 = button3.pressButton(state2);
                    results.putIfAbsent(state3, "%s%s%s".formatted(button1, button2, button3));
                }
            }
        }

        log.atDebug()
           .setMessage("{}")
           .addArgument(results.entrySet()
                               .stream()
                               .sorted(Comparator.comparing(Entry::getKey))
                               .map(e -> "%d: %s".formatted(e.getKey(), e.getValue()))
                               .collect(Collectors.joining("\n")))
           .log();

        // Return the sum of all the numbers
        return results.keySet()
                      .stream()
                      .mapToLong(Long::longValue)
                      .sum();
    }



    /**
     * What is the sum of every number reachable in any number of button
     * presses?
     * 
     * @param lines The lines read from the input.
     * @return The value calculated for part 2.
     */
    private static long part2(final List<String> lines) {

        // Parse the buttons
        List<Button> buttons = Stream.of(lines.getFirst().split(" "))
                                     .map(Button::new)
                                     .toList();

        // Save the known states
        Set<Long> states = new HashSet<>();

        Queue<Transition> transitionsToCheck = new ArrayDeque<>();
        // Start the queue with something that will produce the 0 state.
        transitionsToCheck.add(new Transition(0L, new Button("[0]")));

        while (!transitionsToCheck.isEmpty()) {
            var transition = transitionsToCheck.poll();

            var newState = transition.execute();

            // Only accept new states of 4 digits or fewer which have not already been found.
            if (newState < 10_000 && states.add(newState)) {
                // Add transitions from the new state for all button presses
                buttons.stream()
                       .map(b -> new Transition(newState, b))
                       .forEach(transitionsToCheck::offer);
            }
        }

        log.debug("Found {} states.", states.size());

        return states.stream()
                     .mapToLong(Long::longValue)
                     .sum();
    }



    /**
     * Model a transition from one state based on a button press.
     */
    private record Transition(Long state, Button button) {

        /**
         * @return The new state when the button is pressed.
         */
        long execute() {
            return this.button.pressButton(this.state);
        }
    }

    private static class Button {

        /** The value which may be associated with this button. */
        private long value1;

        /** A second value which may be associated with this button. */
        private long value2;

        /** The function to call when the button is pressed. */
        private final Function<Long, Long> buttonPress;

        /** The original text of the button. */
        private String originalText;



        /**
         * Parse the given text to configure a new button with a value (or two)
         * and an operation.
         * 
         * @param text The text of the button.
         */
        Button(String text) {
            this.originalText = text;
            switch (text.substring(1, text.length() - 1)) {
                case "oct" -> this.buttonPress = this::octal;
                case "bksp" -> this.buttonPress = this::backspace;
                case String b when b.matches("\\d+") -> {
                    this.buttonPress = this::append;
                    this.value1 = Long.parseLong(b);
                }
                case String b when b.matches("\\*\\d+") -> {
                    this.buttonPress = this::multiply;
                    this.value1 = Long.parseLong(b.substring(1));
                }
                case String b when b.matches("/\\d+") -> {
                    this.buttonPress = this::divide;
                    this.value1 = Long.parseLong(b.substring(1));
                }
                case String b when b.matches("\\d+->\\d+") -> {
                    this.buttonPress = this::replace;
                    var values = b.split("->");
                    this.value1 = Long.parseLong(values[0]);
                    this.value2 = Long.parseLong(values[1]);
                }
                default -> throw new IllegalArgumentException("Unexpected value: " + text.substring(1, text.length() - 1));
            }

        }



        /**
         * [A]: When pressed, appends A to the displayed value. (If the
         * displayed value was 0, it is replaced with A instead.) So, if the
         * screen currently shows 0, pushing [3] once would change the value to
         * 3, and pushing it a second time would change the value to 33.
         * 
         * @param state The current state of the screen
         * @return The current state of the screen with <code>value1</code>
         *         appended.
         */
        private long append(long state) {
            return state * 10 + value1;
        }



        /**
         * [*A]: When pressed, multiplies the displayed value by A. If the
         * screen currently shows 0, pushing [*11] once would leave the value as
         * 0; if the screen currently shows 123, pushing [*11] would change the
         * value to 1353.
         */
        private long multiply(long state) {
            return state * value1;
        }



        /**
         * [/A]: When pressed, divides the displayed value by A, rounded down.
         * If the screen currently shows 118, pushing [/7] would change the
         * value to 16; pushing [/7] again would change the value to 2.
         */
        private long divide(long state) {
            return state / value1;
        }



        /**
         * [A->B]: When pressed, replaces all instances of A in the displayed
         * value with B. If the screen currently shows 101, pushing [1->8] would
         * change the value to 808. If the screen currently shows 0, pushing
         * [0->8] would change the value to 8.
         */
        private long replace(long state) {
            String screenText = Long.toString(state);
            var newText = screenText.replace(Long.toString(value1), Long.toString(value2));
            return Long.parseLong(newText);
        }



        /**
         * [oct]: When pressed, replaces the displayed value with the digits of
         * its octal representation. If the screen currently shows 123, pushing
         * [oct] would change the value to 173; pushing [oct] a second time
         * would change the value to 255.
         */
        private long octal(long state) {
            return Long.parseLong(Long.toOctalString(state));
        }



        /**
         * [bksp]: When pressed, removes the rightmost digit of the displayed
         * value. (If the displayed value only had one digit, the value becomes
         * 0 instead.) If the screen currently shows 26, pushing [bksp] would
         * change the value to 2; pushing [bksp] a second time would change the
         * value to 0, and pushing [bksp] again would leave the value as 0.
         */
        private long backspace(long state) {
            return state / 10;
        }



        /**
         * Press this button, given a state, applying whatever function it is
         * configured to have.
         * 
         * @param state The state of the screen.
         * @return The new state of the screen.
         */
        public long pressButton(long state) {
            return buttonPress.apply(state);
        }



        @Override
        public String toString() {
            return this.originalText;
        }
    }

}