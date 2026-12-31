# Statement parsers

A parser teaches Arqueo to read one document format: a savings account, a credit card or an investment fund. Plugin parsers join the built-in
ones in the same registry and are tried in the same way, so an imported document is routed to whichever parser
recognises its **content**.

```java
context.contribute(new ParserContribution(new MyBankSavingsParser()));
```

The contribution id is the parser id. Ids of the built-in parsers are reserved.

## The contract

```java
public interface StatementParser {
    String id();                                          // stable, e.g. "mybank-savings"

    default Optional<ParserFormat> format();              // institution and product (contract 4)

    boolean supports(DocumentText document);              // cheap, no side effects

    List<ParsedStatement> parse(DocumentText document);   // what you read, or a StatementFormatException
}
```

- **`supports` looks at the content, never at the file name.** Look for the text that identifies the format
  (a title, a product name) in the first page. It runs for every parser on every document, so keep it cheap. If it
  throws, Arqueo treats it as "not mine".
- **`parse` returns one statement per currency section** (most formats have exactly one), never an empty list.
- **`format` says what you read**: `new ParserFormat("mybank", "My Bank", "MyBank", ProductKind.CREDIT_CARD)`. The
  names on screen are built from it; without it the documents list shows the parser id and the account the institution
  code. Use the same institution code as in `ParsedStatement`.
- **You report, Arqueo verifies.** A `ParsedStatement` carries the opening and closing balances and the movements.
  Arqueo checks that *opening balance + movements = closing balance* (on a fund, plus its investment return) and refuses to import anything that does not
  add up. You cannot mark a statement as reconciled: the decision is not yours, which is what makes imported data
  trustworthy.
- **Unexpected layout** is a `StatementFormatException(reason, page, line)`: the user is told which page and line.
- **Every figure carries a `Position`** (page and line), so it can be traced back to the document.

## What you receive: `DocumentText`

Arqueo extracts the text of the PDF **with coordinates** and groups it for you: a document has pages, a page has
lines, a line has words, and each word knows its position (`x`, `y`, `width`, `height`, in PDF points from the
top-left corner).

```java
for (PageText page : document.pages()) {
    for (LineText line : page.lines()) {
        String text = line.text();                       // the words joined with spaces
        Position at = new Position(page.number(), line.number());
    }
}
```

Do not rely on a flat text dump for tables: assign columns by the horizontal position (`WordText.x()`) relative to the
header of the table. That is how every built-in parser works and it is far more robust to layout changes.

## What you return: `ParsedStatement`

| Field | Meaning |
|---|---|
| `institution`, `accountNumber` | Together they identify the account. Only the last digits are kept in the clear. |
| `from`, `to` | The period the statement covers. |
| `currency` | ISO 4217 code, for example `USD`. |
| `openingBalance`, `openingAt`, `closingBalance`, `closingAt` | The balances and where you read them. |
| `transactions` | `ParsedTransaction(date, amount, description, kind, at)`; the amount is signed (negative leaves the account). |
| `kind` | `SAVINGS`, `CREDIT_CARD` or `INVESTMENT_FUND`. The shorter constructor means savings with nothing below. |
| `figures`, `terms` | What the statement prints besides movements (below). |
| `units` | `ParsedUnits`: opening units, closing units and unit value. Required on a fund, empty otherwise. |

`MovementKind` says what a movement is so Arqueo counts it right: `INCOME`, `EXPENSE`, `INTERNAL_TRANSFER` (between
the user's own accounts: neither income nor expense), `FEE` and `INTEREST`. A transaction built without a kind is
income when positive and expense otherwise. On a card, a positive
`INTERNAL_TRANSFER` is its payment and `INCOME` a refund; on a fund the sign tells deposits from withdrawals.

## Cards, funds and the common model

Every institution fills the same model, so your card appears in the same views as a built-in one. Balances are seen
from the user's side: **a card debt is a negative balance**, a purchase is negative and a payment positive. Give the
opening balance the statement prints; never work it out from the movements, or the check proves nothing.

Everything here is optional (except a fund's units): send what the statement prints and leave the rest out. Absent is
not zero.

| Product | `figures` (`FigureKind`) | `terms` (`TermType`) | Per line |
|---|---|---|---|
| Savings | `INTEREST_EARNED`, `AVERAGE_BALANCE`, `FEE_CHARGED`, `TAX` | `ACCOUNT_RATE` | |
| Credit card | `CREDIT_LIMIT`, `CREDIT_AVAILABLE`, `MINIMUM_PAYMENT`, `TOTAL_PAYMENT`, `INTEREST_CHARGED`, `FEE_CHARGED` | `DUE_DATE` | `ParsedLineDetail`: instalment, pending balance, rates |
| Investment fund | `INVESTMENT_RETURN`, `TAX` | `FUND_RETURN` | |

- **Signs:** `INTEREST_CHARGED`, `FEE_CHARGED` and `TAX` are zero or negative; `INTEREST_EARNED`, `CREDIT_LIMIT`,
  `MINIMUM_PAYMENT` and `TOTAL_PAYMENT` are zero or positive.
- **Two of the same kind** need different `detail` texts (for example two fees).
- **Terms:** `DUE_DATE` is an ISO date; rates are plain decimals, percent effective annual.
- A figure, date, line detail or unit the product does not have, a wrong sign or a repeated figure rejects the file.
- A card is identified by the last four digits of the number you give.

Brokerage portfolios are not part of the contract.

## Rules your parser must follow

These are the same rules the built-in parsers follow; a plugin parser that breaks them produces wrong data.

- **Money is `BigDecimal`**, never a floating-point number.
- **No global locale.** Define the numeric and date `Locale` your format uses and parse with it explicitly
  (a bank may write `1.234,56` and another `1,234.56`).
- **The date comes from the document.** Resolve years from the statement period, not from the file name.
- **Classify internal transfers** (between your own accounts, card payments, transfers to funds) with
  `INTERNAL_TRANSFER`, so they count neither as income nor as expense.
- **No user-visible text.** Reasons are short camelCase codes; Arqueo reports them to the user.
- **Literals that must match the source document** (such as a bank's "previous balance" label) belong in named
  constants with a comment saying which document they come from.

## Where to look

[`plugins/example`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/parser/ExampleStatementParser.java)
is a complete, tested parser for an invented format, written against this contract and nothing else.
[`ExampleCardParser`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/parser/ExampleCardParser.java)
does the same for a card, with its due date and minimum payment.

## Testing without real data

Never use a real statement, not even as an example in a test or in a comment. Real figures are personal data.
Build a **small synthetic `DocumentText`** with invented amounts (one section, a few rows) and cover at least: the
happy path, one or two layout failures and `supports` (including a document of another bank, which must be refused).
The reconciliation itself is Arqueo's job, so you do not need a test for it. See
[Testing and debugging](testing-and-debugging.md#a-parser).

## Platforms

A parser contribution runs on every platform: it is pure logic over an extracted document.

## Next

[Cookbook](cookbook.md#8-a-statement-parser) · [Testing and debugging](testing-and-debugging.md) · [Examples](examples.md)
