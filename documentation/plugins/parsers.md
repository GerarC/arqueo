# Statement parsers

A parser teaches Arqueo to read one document format: a bank, a card, a fund. Plugin parsers join the built-in
ones in the same registry and are tried in the same way, so an imported document is routed to whichever parser
recognises its **content**.

```java
context.contribute(new ParserContribution(new MyBankSavingsParser()));
```

The contribution id is the parser id. Ids of the built-in parsers are reserved.

## The `StatementParser` contract

```java
public interface StatementParser {
    String id();                                        // stable, e.g. "mybank-savings"

    boolean supports(ExtractedDocument document);       // cheap, no side effects

    List<Statement> parse(ExtractedDocument document);  // reconciled statements, or an exception
}
```

- **`supports` looks at the content, never at the file name.** Look for the text that identifies the format
  (a title, a product name) in the first page. It runs for every parser on every document, so keep it cheap.
- **`parse` returns one statement per currency section** (most formats have exactly one), never an empty list.
  The order of the list is the ordinal of each statement inside the document.
- **Reconciliation is mandatory.** Before returning, the parser verifies that the figures add up (opening balance
  plus movements equals closing balance, card totals, credit lines...). If they do not, throw a
  `StatementReconciliationException`. A statement that does not reconcile is never imported silently.
- **Unexpected layout** is a `StatementParseException`, with a code and the page and line where it was found.
- **Every figure carries a `SourceRef`** (file hash, page, line), so the user can trace it back to the document.

## What you receive: `ExtractedDocument`

Arqueo extracts the text of the PDF **with coordinates**. A document has pages, a page has lines, a line has words,
and each word knows its position. Do not rely on a flat text dump: group by the vertical position and assign
columns by the horizontal position relative to the header of the table. That is how every built-in parser works and
it is far more robust to layout changes.

## Rules your parser must follow

These are the same rules the built-in parsers follow; a plugin parser that breaks them produces wrong data.

- **Money is `BigDecimal` with a currency**, never a floating-point number.
- **No global locale.** Define the numeric and date `Locale` your format uses and parse with it explicitly
  (a bank may write `1.234,56` and another `1,234.56`).
- **The date comes from the document.** Resolve years from the statement period, not from the file name.
- **Internal transfers** (between your own accounts, card payments, transfers to funds) should be classified so
  they count neither as income nor as expense. Use the transaction types of the domain model.
- **No user-visible text.** Errors carry a code and parameters; Arqueo translates them.
- **Literals that must match the source document** (such as a bank's "previous balance" label) belong in named
  constants with a comment saying which document they come from.

## Where to look

The built-in parsers (module `infrastructure/driven-adapters/statement-parsers`, grouped by institution) are the best
reference: each has a `parser` package with the strategies and a `utils` package with the amount, row, section and
month helpers.

## Testing without real data

Never use a real statement, not even as an example in a test or in a comment. Real figures are personal data.
Build a **small synthetic document** with invented amounts (one section, a few rows), as the project's own tests do,
and cover at least: the happy path, a reconciliation failure for each kind of check, one or two layout failures,
and `supports`. The project's fixture tool serialises extraction output to JSON with personal data replaced by
fictitious values; that is the recommended way to keep fixtures.

## Platforms

A parser contribution runs on every platform: it is pure logic over an extracted document.

## Next

[Cookbook](cookbook.md#8-a-statement-parser) · [Testing and debugging](testing-and-debugging.md) · [Examples](examples.md)
