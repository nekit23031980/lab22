import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList; // Import missing Queue
import java.util.Queue;     // Import missing Queue

/**
 * Main class for Lab Work 2.2.
 * Implements all three levels for Variant 1.
 * ASCII-only version to prevent encoding errors.
 */
public class LabWork8 {

    public static void main(String[] args) {
        System.out.println("Lab Work 2.2 | Variant 1");

        demoLevel1();
        demoLevel2();
        demoLevel3();

        System.out.println("\nLab work complete.");
    }

    // --- LEVEL 1: Regex Search in File ---

    /**
     * Demonstrates Level 1: Find words in a file matching a regex.
     */
    public static void demoLevel1() {
        System.out.println("\n--- LEVEL 1: Regex Search in File ---");
        Path filePath = Paths.get("words_level1.txt"); // File with one word per line

        // Regex Description (Variant 1): Word consists of two parts,
        // each containing digits 0-9, starting with '+' and separated by '$%'.
        // Regex: \+[0-9]+\$%\+[0-9]+
        String regex = "\\+[0-9]+\\$%\\+[0-9]+";
        Pattern pattern = Pattern.compile(regex);

        System.out.println("Task: Find words matching regex: " + regex);
        System.out.println("Reading file: " + filePath.toAbsolutePath());

        List<String> foundWords = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line.trim());
                // We need `matches()` to check the entire line
                if (matcher.matches()) {
                    foundWords.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
            return; // Stop if file cannot be read
        }

        // Print results
        if (foundWords.isEmpty()) {
            System.out.println("No words found matching the regex.");
        } else {
            System.out.println("Found matching words:");
            for (String word : foundWords) {
                System.out.println("  " + word);
            }
        }
    }

    // --- LEVEL 2: Finite Automaton (Switch Implementation) ---

    /**
     * Demonstrates Level 2: Implement FA using switch, validate keyboard input.
     */
    public static void demoLevel2() {
        System.out.println("\n--- LEVEL 2: Finite Automaton (Switch) ---");
        // Regex is the same as Level 1: \+[0-9]+\$%\+[0-9]+
        String regexInfo = "\\+[0-9]+\\$%\\+[0-9]+";
        System.out.println("Task: Validate input string against FA for regex: " + regexInfo);
        System.out.println("FA Graph (States): START -> PLUS1 -> DIGITS1 -> DOLLAR -> PERCENT -> PLUS2 -> DIGITS2 (Accept)");

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a string to validate: ");
        String input = scanner.nextLine();

        boolean isValid = FiniteAutomaton.isValidSwitch(input);

        System.out.println("Validation result: Input string is " + (isValid ? "VALID" : "INVALID"));
        // Scanner is intentionally not closed here yet
    }


    // --- LEVEL 3: Finite Automaton (Table/Loop Implementation) ---

    /**
     * Demonstrates Level 3: Implement FA using table logic and for loop,
     * read file, split words by delimiters, validate words.
     */
    public static void demoLevel3() {
        System.out.println("\n--- LEVEL 3: Finite Automaton (Table Logic + Loop) ---");
        Path filePath = Paths.get("words_level3.txt"); // File with words and delimiters

        // Delimiters for Variant 1: space, $, #
        String delimiterRegex = "[ $#]+"; // Regex to split by one or more delimiters
        Pattern delimiterPattern = Pattern.compile(delimiterRegex);

        // FA Regex is the same: \+[0-9]+\$%\+[0-9]+
        String regexInfo = "\\+[0-9]+\\$%\\+[0-9]+";
        System.out.println("Task: Read file, split words by delimiters [ $#]+, validate words using FA.");
        System.out.println("FA recognizes regex: " + regexInfo);
        System.out.println("Reading file: " + filePath.toAbsolutePath());

        try {
            String content = Files.readString(filePath);
            String[] words = delimiterPattern.split(content.trim());

            System.out.println("\nValidating words found in file:");
            if (words.length == 0 || (words.length == 1 && words[0].isEmpty())) {
                 System.out.println("No words found after splitting.");
            } else {
                for (String word : words) {
                    if (word.isEmpty()) continue; // Skip empty strings from multiple delimiters
                    
                    boolean isValid = FiniteAutomaton.isValidTableLoop(word);
                    System.out.println("  Word: \"" + word + "\" -> " + (isValid ? "VALID" : "INVALID"));
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
        }
    }
}

/**
 * Enum defining the states of the Finite Automaton.
 * Based on the regex \+[0-9]+\$%\+[0-9]+
 */
enum State {
    START,      // Initial state
    PLUS1,      // Read first '+'
    DIGITS1,    // Reading digits after first '+'
    DOLLAR,     // Read '$'
    PERCENT,    // Read '%'
    PLUS2,      // Read second '+'
    DIGITS2,    // Reading digits after second '+' (ACCEPTING)
    ERROR       // Invalid sequence
}

/**
 * Implements the Finite Automaton logic for validation.
 */
class FiniteAutomaton {

    /**
     * Level 2: Validates input using a switch statement based FA.
     */
    public static boolean isValidSwitch(String input) {
        State currentState = State.START;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            switch (currentState) {
                case START:
                    if (c == '+') {
                        currentState = State.PLUS1;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case PLUS1:
                    if (Character.isDigit(c)) {
                        currentState = State.DIGITS1;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case DIGITS1:
                    if (Character.isDigit(c)) {
                        // Stay in DIGITS1
                    } else if (c == '$') {
                        currentState = State.DOLLAR;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case DOLLAR:
                    if (c == '%') {
                        currentState = State.PERCENT;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case PERCENT:
                    if (c == '+') {
                        currentState = State.PLUS2;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case PLUS2:
                    if (Character.isDigit(c)) {
                        currentState = State.DIGITS2;
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case DIGITS2:
                    if (Character.isDigit(c)) {
                        // Stay in DIGITS2
                    } else {
                        currentState = State.ERROR;
                    }
                    break;
                case ERROR:
                    return false; // Once in ERROR state, stop
            } // end switch

            // Early exit if error state reached
            if (currentState == State.ERROR) {
                return false;
            }
        } // end for loop

        // Final state must be the accepting state
        return currentState == State.DIGITS2;
    }

    /**
     * Level 3: Validates input using table-driven logic within a for loop.
     * This simulates the transition table logic without explicitly creating
     * a complex data structure for it, using conditional checks.
     */
    public static boolean isValidTableLoop(String input) {
        State currentState = State.START;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            State nextState = State.ERROR; // Assume error unless transition is valid

            // Simulate Transition Table Logic
            if (currentState == State.START && c == '+') {
                nextState = State.PLUS1;
            } else if (currentState == State.PLUS1 && Character.isDigit(c)) {
                nextState = State.DIGITS1;
            } else if (currentState == State.DIGITS1) {
                if (Character.isDigit(c)) {
                    nextState = State.DIGITS1; // Loop back
                } else if (c == '$') {
                    nextState = State.DOLLAR;
                }
            } else if (currentState == State.DOLLAR && c == '%') {
                nextState = State.PERCENT;
            } else if (currentState == State.PERCENT && c == '+') {
                nextState = State.PLUS2;
            } else if (currentState == State.PLUS2 && Character.isDigit(c)) {
                nextState = State.DIGITS2;
            } else if (currentState == State.DIGITS2 && Character.isDigit(c)) {
                nextState = State.DIGITS2; // Loop back
            }
            // All other combinations lead to the default nextState = State.ERROR

            currentState = nextState;

            // Early exit if error state reached
            if (currentState == State.ERROR) {
                return false;
            }
        } // end for loop

        // Final state must be the accepting state (DIGITS2)
        return currentState == State.DIGITS2;
    }
}