package io.github.gerarc.arqueo.plugins.fileformats;

import io.github.gerarc.arqueo.pluginapi.domain.export.spi.TableWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/** A table as GitHub-style Markdown. */
final class MarkdownTableWriter implements TableWriter {

    @Override
    public void write(List<String> headers, List<List<String>> rows, OutputStream out) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append(line(headers));
        text.append(line(headers.stream().map(header -> "---").toList()));
        rows.forEach(row -> text.append(line(row)));
        out.write(text.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String line(List<String> cells) {
        return cells.stream().map(cell -> cell.replace("|", "\\|").replace("\n", " "))
                .collect(Collectors.joining(" | ", "| ", " |\n"));
    }
}
