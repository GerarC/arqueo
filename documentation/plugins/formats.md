# Exporters and importers

Two contributions add file formats. In both, Arqueo opens the file or stream: **the plugin never gets a path**.

## Exporter

```java
context.contribute(new ExporterContribution("my.md", "Markdown table", "md", (headers, rows, out) -> {
    // write headers and rows (already text, in the language of the user) to out
}));
```

The format shows up in the save dialog of the movements export. `csv` and `xlsx` belong to Arqueo. If the writer throws, the
export fails with an error and the user keeps nothing half-trusted.

## Importer

```java
context.contribute(new ImporterContribution("my.csv", "Bank CSV", "csv", content -> List.of(parsedStatement)));
```

- It returns the same `ParsedStatement` a parser returns, from the **bytes** of a file that is not a PDF (`pdf` belongs
  to Arqueo). Throw `StatementFormatException` when the content is not the expected format.
- **Reconciliation stays mandatory.** The opening balance plus the movements must equal the closing balance, or the file
  is rejected and nothing is stored. A file with no balances cannot be imported with this contribution.
- It is stored exactly like a PDF: idempotent by the SHA-256 of the file, overlap with stored statements checked, then the
  internal transfers and classification rules run. If the plugin throws, the file fails with a code only (the message of
  a plugin could carry text of the file, so it is dropped).
- The user runs it from the command palette: *Import a Bank CSV file...*

`plugins/file-formats` of the repository has both, ready to copy: a Markdown table exporter and a CSV statement importer.

Not built yet: reports as contributions, parse results for card and fund statements, importers without balances
(planned to be marked *unverifiable*).
