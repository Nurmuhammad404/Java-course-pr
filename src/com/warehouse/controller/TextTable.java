package com.warehouse.controller;

import java.util.List;

/**
 * Draws a plain text table with columns as wide as their longest value.
 */
final class TextTable {

    private static final String GAP = "  ";

    private final String[] headers;
    private final boolean[] rightAligned;

    /**
     * @param headers      column titles
     * @param rightAligned for every column: {@code true} to align its values to the right (numbers)
     */
    TextTable(String[] headers, boolean[] rightAligned) {
        if (headers.length != rightAligned.length) {
            throw new IllegalArgumentException("Every column needs an alignment");
        }
        this.headers = headers.clone();
        this.rightAligned = rightAligned.clone();
    }

    /**
     * @param rows the table rows; every row has one value per column
     * @return the table as text with a title line and a separator line
     */
    String render(List<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int column = 0; column < headers.length; column++) {
            widths[column] = headers[column].length();
            for (String[] row : rows) {
                widths[column] = Math.max(widths[column], row[column].length());
            }
        }

        StringBuilder text = new StringBuilder();
        appendRow(text, headers, widths);
        int lineLength = (headers.length - 1) * GAP.length();
        for (int width : widths) {
            lineLength += width;
        }
        text.append("-".repeat(lineLength)).append(System.lineSeparator());
        for (String[] row : rows) {
            appendRow(text, row, widths);
        }
        return text.toString();
    }

    private void appendRow(StringBuilder text, String[] values, int[] widths) {
        StringBuilder line = new StringBuilder();
        for (int column = 0; column < values.length; column++) {
            if (column > 0) {
                line.append(GAP);
            }
            String format = "%" + (rightAligned[column] ? "" : "-") + widths[column] + "s";
            line.append(String.format(format, values[column]));
        }
        text.append(line.toString().stripTrailing()).append(System.lineSeparator());
    }
}
