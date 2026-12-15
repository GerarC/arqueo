# Philosophy

Arqueo (Spanish for the audit of a cash drawer: counting what is really there) exists to give one person a
trustworthy picture of their own money, from the documents their financial institutions already send them.

## What it is for

1. **A validated history.** Every figure traces back to the file, page and line it came from, and every
   statement is reconciled: it adds up, it does not, or it cannot be verified. A statement that does not
   reconcile is marked failed and is never imported silently.
2. **A working income-tax report** for a natural person in Colombia. It is a working paper for you or your
   accountant, not tax advice and not an official form.
3. **A deterministic financial profile.** Income, spending by category, savings, net worth, liquidity, debt.
   The same input always gives the same output and every number is explained. No AI is involved.

## Principles

### Your data stays yours

- It runs on your machine and works fully offline. No telemetry, no analytics, no accounts.
- Your PDFs are read, never copied, moved, renamed or deleted.
- Passwords are never written anywhere; they come from the environment or from you, once.
- Personal identifiers found in documents are not persisted.
- The repository contains no real data, ever: tests use invented figures and anonymised fixtures.

### Correctness before convenience

- Money is a `BigDecimal` with a currency. Never a floating-point number.
- Reconciliation is mandatory, not a warning. If the numbers do not add up, the import says so.
- Tax rules (UVT, thresholds, rates) are per-year configuration with a status per value (confirmed,
  unconfirmed, empty). They are never hard-coded and never taken from memory.
- The year of a figure comes from the content of the document, never from a file or folder name.

### Free software, honest business model

Arqueo is under the [AGPL-3.0](../LICENSE). The desktop application is complete and free: nothing is removed
from the local app to push a paid plan. A future optional hosted service (encrypted backup and sync) would charge
for storage and convenience, never for analysis. The server will live in this same repository and can be
self-hosted.

### Small, explicit and swappable

- Strict hexagonal architecture, enforced by tests that fail the build ([Architecture](architecture.md)).
- Everything the application depends on is behind a port, so a storage engine, a parser or a frontend can be
  replaced without touching the rules.
- Prefer records, sealed types and immutability. No dependency-injection framework: constructors and a single
  composition root.
- Every user-visible text is translatable. The UI ships in English and Spanish and a test keeps both complete.

### Built to be extended, safely

Arqueo cannot know every bank, every taste or every workflow, so it has a [plugin system](plugins/README.md).
It is designed around three rules:

1. **Plugins talk to an API, never to storage.** A plugin receives read-only ports of the application; it
   never sees the database. The same ports become the REST API of a future web version.
2. **Nothing external runs without your approval**, bound to the exact bytes of the file you approved.
3. **Systems do not interfere.** Parsers, themes, actions and (later) views each register through their own
   handler. A broken plugin is reported and isolated; it never stops the application from starting.

### One core, several frontends

The desktop application is the first frontend, not the only one. The domain and application layers know nothing
about JavaFX, the operating system or the screen, so a web frontend can reuse them. Anything a plugin
contributes states which platforms it runs on.
