package io.github.gerarc.arqueo.pluginapi.domain.export.spi;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/** Writes a table in one file format. Arqueo opens the stream: the plugin never learns the path or touches files. */
public interface TableWriter {

    /**
     * @param headers the column names, already in the language of the user
     * @param rows    the rows; every cell is text, as the file should hold it
     * @param out     where to write; Arqueo closes it
     */
    void write(List<String> headers, List<List<String>> rows, OutputStream out) throws IOException;
}
