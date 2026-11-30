package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.CsvTableExportAdapter;

import java.util.regex.Pattern;

/** Constants of {@link CsvTableExportAdapter}. */
public final class CsvTableExportAdapterConstants {

    private CsvTableExportAdapterConstants() {
    }

    public static final String BOM = "﻿";

    public static final String LINE_END = "\r\n";

    public static final Pattern PLAIN_NUMBER = Pattern.compile("[-+]?\\d+(\\.\\d+)?");
}
