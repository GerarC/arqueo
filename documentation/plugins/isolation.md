# Isolation: running a plugin in its own process

By default a plugin runs **inside Arqueo's process** (tier 1): fast and able to draw JavaFX, but Java 25 has no sandbox, so an
approved plugin could in principle read any file the user can. If the plugin only needs to show widgets from queries (see
[Widgets](widgets.md)), ask for a process of its own instead:

```json
{ "id": "my-plugin", "api": "3", "class": "...", "scopes": ["data:movement:read"], "isolation": "process" }
```

## What changes

| | In-process (default) | `"isolation": "process"` |
|---|---|---|
| Where the code runs | Arqueo's JVM, own class loader | A child JVM per plugin |
| What it can add | Everything | **Widgets only** (they are data, not callbacks) |
| Data API | Direct port | The same ports, over JSON messages; scopes are checked in Arqueo on every call |
| Memory | Shared | `-Xmx256m`, the child exits on out-of-memory |
| Environment | Arqueo's | **Empty**; private temporary folder as its home and working folder |
| Database, domain, adapters | Hidden by the class loader | Not in the process at all |
| Settings, events, actions, views, exporters, importers | Yes | Not yet (they need callbacks) |

## How it works

Arqueo starts `java` with the plugin JAR, the contract and a small runner on the class path. They talk with one JSON
message per line over standard input and output (what the plugin prints goes to the error stream, which is discarded).
Everything that crosses is a plain record of the contract: Arqueo only builds the records and enums the contract declares,
resolving a sealed type among its permitted subclasses, so a plugin cannot make Arqueo create any other class.

The child ends when the plugin is revoked, when Arqueo closes the pipe or stops, and when it runs out of memory; a plugin
that does not answer `register` in 20 seconds fails to load.

## What it is not

The child still runs with the permissions of the user's account, so it could open files or the network by itself. The
process boundary keeps it away from Arqueo's memory, database handle and code, and makes scopes a real check for the data
API; an operating-system sandbox of the child process is a later step and is not built.
