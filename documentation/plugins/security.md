# Security and approval

A plugin is code, and code you run can do anything you can do. This page says plainly what Arqueo protects and what
it cannot.

## What the approval protects

- **Nothing runs until you approve.** When it looks at the folder Arqueo only reads the manifest of each JAR. No class of the plugin is
  loaded until you approved that file.
- **The approval is bound to the exact file.** It stores the SHA-256 of the JAR. Replace the file, rebuild it or
  change a byte and the plugin is *Pending approval* again.
- **You see what you approve**: name, version, short hash and the permissions it declares.
- **A plugin only sees the contract.** Its class loader hides the domain, the application and the adapters, so it
  cannot call internals by accident. This is about stability and a narrow API, not a sandbox (see below).
- **Isolation of failures.** One broken plugin never stops Arqueo from starting and never affects the others; its
  contributions are applied all or none.
- **No silent network or storage access through the API.** The ports a plugin can ask for are read-only ports of the
  application. The application never hands a plugin its database connection.
- **Demo mode loads no external plugin.**

## What it does not protect

Java has no usable sandbox. An approved plugin runs in the same process as Arqueo, with the same operating-system
permissions as your user. A malicious plugin could read your files, open network connections or read the memory of
the application.

- The **permissions** a plugin lists (`READ_MOVEMENTS`...) are a **declaration**, not a barrier. They tell you what
  the author says it needs and they decide which ports it receives from the API, but they cannot stop code that
  ignores the API.
- Theme CSS can reference URLs. That is part of the same trust.

So: **approve only plugins from authors you trust, and read the source when you can.** Treat a plugin as you would
an executable.

## Good practice for authors

- Ask only for the permissions you use.
- Do not log, store or send personal or financial data.
- Publish the source and a checksum of each release, so users can verify the file they approve.
- Do not require network access unless that is the point of the plugin, and say so in the description.

## Where the data lives

The approvals are in `approved-plugins.txt` next to the plugins folder (a hash and a file name per line). The file is
local, never part of the database, and never shared. Deleting a line revokes the plugin; so does the **Revoke**
button in Settings.

The settings a plugin keeps are in `plugins/settings`, one properties file per plugin, also local and outside the
database. The contract gives each plugin only its own file. A plugin's code runs with the permissions of Arqueo,
though, so this keeps honest plugins apart; it is not a barrier against a malicious one.

## The future web version

A hosted or self-hosted web server will **never** load third-party JARs. Plugins as code are a desktop feature; on
the web the same ports become a REST API that clients, not server-side code, use.

## Next

[Publishing](publishing.md) · [Troubleshooting](troubleshooting.md)

## What v3 adds (and what it does not)

- **Scopes, checked on every call.** Data is reached through a catalog of entities (see the [Data API](data-api.md)).
  A plugin gets its own port built from the scopes it declared; a sensitive field (a movement's description, the
  pattern of a rule) needs its own scope and is never returned, nor usable in a filter, grouping or sort, without it.
- **Writes are narrow, logged and undoable.** A write goes through the same use case the screens use, only editable
  fields can be written, never the facts read from documents. Every change is logged with the plugin as the actor, and
  *Settings → Plugins → Undo changes* reverts all of them, leaving what you changed yourself afterwards.
- **Contained failures.** A plugin's callbacks (events) run on a thread Arqueo owns, with a 5 second limit; three
  failures in a row cut the plugin off. An `Error` in a listener never aborts an import.
- **What it is still not.** Arqueo has no sandbox on Java 25 and plugins run in the same process: a plugin that is
  approved can still read the database file or the network directly. Scopes are an honest API discipline and a safety
  net for writes, not a barrier against a malicious plugin; approve only what you trust. Plugins that only add widgets can
  run [in a process of their own](isolation.md); a bytecode lint at approval is planned and not built.
