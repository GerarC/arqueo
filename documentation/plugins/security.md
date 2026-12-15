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

The approvals are in `approved-plugins.txt` in the plugins folder (a hash and a file name per line). The file is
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
