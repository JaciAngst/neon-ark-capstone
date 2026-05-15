/* ConsoleInput.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Small wrapper around Scanner. Menu calls these helpers instead of reading System.in directly so the menu code stays
focused on the "what to ask" part instead of the "did the user type garbage" part. */

package com.neonark.cli.utility;

import java.util.Scanner;

public class ConsoleInput {

    // One Scanner for the whole program. Closing it would also close System.in which causes weird issues, so we just
    // hold onto it and let the JVM clean up at shutdown.
    private final Scanner scanner; // wraps System.in for the life of the program

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /* Prints a prompt and returns the trimmed line. Returns empty string (not null) if the user just hits enter, makes
    downstream null checks unecessary. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return ""; // end-of-stream, treat like empty input rather than crash
        }
        return scanner.nextLine().trim();
    }

    /* Reads a line and parses it as an int. Returns -1 if its not a number, caller decides what to do with that. Picked
    -1 over throwing because the menu uses this for menu choices and "out of range" is the natural reaction anyway. */
    public int readInt(String prompt) {
        String raw = readLine(prompt);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return -1; // sentinel for "not a valid number", menu treats it as an invalid choice
        }
    }

    /* Yes/no prompt. Accepts y, yes, n, no in any case. Re-prompts forever until it gets one of those, no silent
    defaults so the user always knows their input was understood. */
    public boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("  Please enter y or n.");
        }
    }
}