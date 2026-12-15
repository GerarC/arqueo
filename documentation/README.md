# Arqueo documentation

Everything about how Arqueo works, why it is built the way it is, and how to extend it.

## Start here

- [Philosophy](philosophy.md) — what Arqueo is for, and the principles every decision follows.
- [Architecture](architecture.md) — the hexagonal layout, the modules, how data flows, how the pieces are wired.

## Plugins

Arqueo can be extended without touching its code: a plugin is a JAR you drop in a folder and approve.

- [Plugins overview](plugins/README.md) — what a plugin can add, how it is loaded, the lifecycle.
- [Getting started](plugins/getting-started.md) — build, install and approve your first plugin.
- [Cookbook](plugins/cookbook.md) — copy-paste recipes for the common cases.
- [Examples](plugins/examples.md) — working plugins of the repository, with a guided tour.
- [API reference](plugins/api-reference.md) — every type of the plugin contract.
- [Statement parsers](plugins/parsers.md) — support a bank or format Arqueo does not know yet.
- [Colour themes](plugins/themes.md) — a palette, and CSS to restyle anything (think Obsidian themes).
- [Actions and shortcuts](plugins/actions-and-shortcuts.md) — add commands the user can bind to keys.
- [Views](plugins/views.md) — add screens to the main window and read data through the granted ports.
- [Testing and debugging](plugins/testing-and-debugging.md) — test the logic, try it safely, read the log.
- [Troubleshooting](plugins/troubleshooting.md) — statuses, symptoms and frequent questions.
- [Publishing](plugins/publishing.md) — release a plugin people can trust.
- [Security and approval](plugins/security.md) — what the approval protects, and what it does not.

## Contributing to Arqueo itself

See [CONTRIBUTING.md](../CONTRIBUTING.md) for the ground rules (privacy, language, architecture) and the
[main README](../README.md) for building the project.

## About this documentation

These pages live in the `documentation/` folder of the repository and are the single source: a workflow
publishes them to the repository wiki on every change to `main`, so edit them here, never in the wiki.
Pages are plain Markdown with relative links; diagrams use Mermaid, which GitHub renders.
