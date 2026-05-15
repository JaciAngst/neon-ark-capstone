/* TableFormatter.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Console table printer for the CLI. Each menu option that returns a list of rows uses this to render a neatly
aligned table with headers, dashed separator, and consistent column widths. Calculates max width per column across all
data rows including the header, so column widths flex to the data instead of hardcoded sizes that get truncated. */

package com.neonark.cli.utility;

import java.util.List;

public class TableFormatter {

    /* Prints a table with the given headers and rows. Headers and each row must have the same number of columns.
    Column widths auto-calculated from the longest value in each column. Two spaces between columns for readability. */
    public static void print(List<String> headers, List<List<String>> rows) {
        if (headers == null || headers.isEmpty()) {
            System.out.println("(no columns to display)"); // defensive, shouldnt normally happen
            return;
        }

        int columnCount = headers.size(); // every row must match this count
        int[] widths = new int[columnCount]; // max width per column, indexed left to right

        // start with header widths, since headers are always shown even if no data rows
        for (int i = 0; i < columnCount; i++) {
            widths[i] = headers.get(i).length();
        }

        // walk through every row and expand widths if any cell is longer than the current max
        for (List<String> row : rows) {
            for (int i = 0; i < columnCount && i < row.size(); i++) {
                String cell = row.get(i) == null ? "" : row.get(i); // null cells render as empty
                if (cell.length() > widths[i]) {
                    widths[i] = cell.length(); // bump up the column width
                }
            }
        }

        // print the header row, padded to the calculated widths
        printRow(headers, widths);

        // print the separator, dashes spanning the total width
        printSeparator(widths);

        // print each data row, with empty rows possible if the data source returned an empty list
        if (rows.isEmpty()) {
            System.out.println("(no rows)"); // print a placeholder so the user knows the query succeeded with no results
        } else {
            for (List<String> row : rows) {
                printRow(row, widths); // each data row formatted the same way as the header
            }
        }
    }

    /* Prints a single row, padding each cell to its column width with two trailing spaces between columns. */
    private static void printRow(List<String> cells, int[] widths) {
        StringBuilder line = new StringBuilder(); // build the line in memory, print once at the end
        for (int i = 0; i < widths.length; i++) {
            String cell = i < cells.size() && cells.get(i) != null ? cells.get(i) : ""; // safe null/short row access
            line.append(padRight(cell, widths[i])); // pad to column width
            if (i < widths.length - 1) {
                line.append("  "); // two spaces between columns, no trailing space on the last column
            }
        }
        System.out.println(line); // emit the finished row
    }

    /* Prints the dashed separator under the header. Total dash count matches the header line width including the
    two-space separators, so the underline aligns visually. */
    private static void printSeparator(int[] widths) {
        int totalWidth = 0; // running total for all column widths plus inter-column spaces
        for (int i = 0; i < widths.length; i++) {
            totalWidth += widths[i]; // each column contributes its width
            if (i < widths.length - 1) {
                totalWidth += 2; // plus the two-space gap between columns
            }
        }
        StringBuilder dashes = new StringBuilder(); // build the line of dashes
        for (int i = 0; i < totalWidth; i++) {
            dashes.append('-'); // single dash per character of width
        }
        System.out.println(dashes); // print the separator
    }

    /* Right-pads a string with spaces to the given width. Cells longer than the target width are returned as-is,
    which can break alignment slightly but is better than truncating data. */
    private static String padRight(String value, int width) {
        if (value.length() >= width) {
            return value; // already at or over the target, no padding needed
        }
        StringBuilder padded = new StringBuilder(value); // start from the value
        while (padded.length() < width) {
            padded.append(' '); // append spaces until we reach the target width
        }
        return padded.toString(); // return the padded result
    }
}