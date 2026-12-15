# Examples

Working plugins live in the [`plugins/`](../../plugins/README.md) folder of the repository. They are built with the
project, tested, and use **invented data only**. They are separate from the application: nothing depends on them and
they never end up in the installer.

| Plugin                                       | Kinds                                  | Permissions     | Read it to learn                                                                                                  |
|----------------------------------------------|----------------------------------------|-----------------|-------------------------------------------------------------------------------------------------------------------|
| [`example`](../../plugins/example)           | parser, theme (with CSS), action, view | `READ_ACCOUNTS` | how every kind fits in one entry class; a parser written against the contract, with tests; a bundled CSS resource |
| [`theme-forest`](../../plugins/theme-forest) | theme                                  | none            | the smallest useful plugin: a palette                                                                             |
| [`year-gaps`](../../plugins/year-gaps)       | view                                   | `READ_ACCOUNTS` | reading two ports and filling a view from a background thread                                                     |
| [`copy-date`](../../plugins/copy-date)       | action                                 | none            | an action with a default shortcut that talks to the system clipboard                                              |

## Build and try one

```bash
./gradlew :plugins:theme-forest:jar
# plugins/theme-forest/build/libs/arqueo-theme-forest.jar
```

Copy the JAR into the [plugins folder](README.md#where-plugins-live), approve it in *Settings → Plugins* (press *Look again* if Arqueo was already running).
To experiment without touching your real data, use a [test database](testing-and-debugging.md#a-safe-place-to-try-it).

## A guided tour of `example`

- [`ExamplePlugin`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/ExamplePlugin.java): the entry
  point. One `register` that contributes one of everything.
- [
  `ExampleStatementParser`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/parser/ExampleStatementParser.java):
  recognises a made-up format by content and reports what it read with the position of every figure. It does not
  decide whether the statement reconciles: Arqueo checks that and rejects the import when it does not. This is the shape
  every parser should have, and it uses nothing but the contract.
- [
  `ExampleStatementParserTest`](../../plugins/example/src/test/java/io/github/gerarc/arqueo/example/ExampleStatementParserTest.java):
  three focused tests on a tiny synthetic `DocumentText`: happy path with positions, a layout failure, `supports`.
- [`ExampleThemes`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/theme/ExampleThemes.java) and
  [`example-dusk.css`](../../plugins/example/src/main/resources/example-dusk.css): a palette plus a stylesheet bundled
  in
  the JAR.
- [`ExampleActions`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/action/ExampleActions.java)
  and [`ExampleViews`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/view/ExampleViews.java).

## Next

[Cookbook](cookbook.md) for snippets, [Getting started](getting-started.md) to make your own.
