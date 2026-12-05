package edu.cs5800.library.domain.report;

import java.util.List;

/**
 * Template Method: {@link #render()} fixes the report algorithm. Subclasses fill in the header and rows.
 */
public abstract class TextReport {

    public final String render() {
        StringBuilder out = new StringBuilder();
        out.append(header()).append('\n');
        List<String> lines = rows();
        for (String line : lines) {
            out.append(line).append('\n');
        }
        out.append(footer(lines.size()));
        return out.toString();
    }

    protected abstract String header();

    protected abstract List<String> rows();

    protected String footer(int count) {
        return "Total: " + count;
    }
}
