# Testing and debugging

## Test the logic without the application

Most of a plugin is plain Java: test it as such. In a repository project the test dependency is one line:

```kotlin
dependencies {
    compileOnly(project(":libs:plugin-api-ui"))
    testImplementation(project(":libs:plugin-api-ui"))
}
```

(on route B, add the same JARs with `testImplementation(files(...))` plus JUnit and AssertJ).

### A parser

Build a **small synthetic `DocumentText`** by hand: a few lines with invented amounts. The
[example's test](../../plugins/example/src/test/java/io/github/gerarc/arqueo/example/ExampleStatementParserTest.java)
does it in a dozen lines:

```java
private static DocumentText document(String... texts) {
    List<LineText> lines = new ArrayList<>();
    for (int i = 0; i < texts.length; i++) {
        List<WordText> words = new ArrayList<>();
        double x = 20;
        for (String token : texts[i].split(" ")) {
            words.add(new WordText(token, x, 50 + 20 * i, token.length() * 6, 10));
            x += token.length() * 6 + 4;
        }
        lines.add(new LineText(i + 1, words));
    }
    return new DocumentText("a".repeat(64), List.of(new PageText(1, lines)));
}
```

Cover at least: the happy path, one or two layout failures and `supports` (including a document of another bank,
which must return `false`). Reconciliation is checked by Arqueo, not by you. More
in [Parsers](parsers.md#testing-without-real-data).

> [!CAUTION]
> Never put a real statement, a real amount or a real description in a test, a comment or a fixture. Real figures are
> personal data.

### A theme

Two cheap checks: build the `ThemeContribution` (its constructor validates the colours, so a typo fails the test) and,
if you ship CSS, load the resource and assert it is not empty.

### An action or a view

Keep the logic in plain classes and test those. The JavaFX part is best checked by eye (next section).

## A safe place to try it

Do not experiment with your real database. Arqueo takes a `--db` option, and looks for the `plugins` folder **next to
that file**:

```bash
mkdir -p /tmp/arqueo-try/plugins
cp build/libs/my-plugin.jar /tmp/arqueo-try/plugins/

./gradlew :infrastructure:entry-points:javafx:run --args="--db /tmp/arqueo-try/arqueo.db"
```

(from a checkout of the repository; use any folder). You get an empty application with only your plugins.

- `--lang es` / `--lang en` starts in that language.
- `--demo` starts with synthetic data, but **loads no external plugins**.

### Skip the approval click while developing

The approval is a line `sha256<TAB>file name` in `approved-plugins.txt` next to the JARs. In a throwaway folder you
can write it yourself after every build:

```bash
cd /tmp/arqueo-try/plugins
printf '%s\t%s\n' "$(sha256sum my-plugin.jar | cut -d' ' -f1)" my-plugin.jar > approved-plugins.txt
```

Only do this in a test folder: in real use the approval is the user's decision.

## Read the log

Anything your code throws, and the reason a plugin is *Failed* or *Conflict*, is in the log:

| System  | File                                                                             |
|---------|----------------------------------------------------------------------------------|
| Windows | `%LOCALAPPDATA%\Arqueo\logs\arqueo.log`                                          |
| macOS   | `~/Library/Logs/Arqueo/arqueo.log`                                               |
| Linux   | `$XDG_STATE_HOME/arqueo/arqueo.log` (usually `~/.local/state/arqueo/arqueo.log`) |

Look for lines from `PluginHostAdapter`: one per JAR, with its final status and the reason. A view that throws while
being built is also logged, with its stack trace.

## A checklist before you share it

- [ ] The ids are prefixed and unique.
- [ ] The manifest names the right class and the permissions you actually use, no more.
- [ ] It loads as *Loaded* in a clean test folder, and revoking it removes everything it added.
- [ ] A view never blocks the UI thread.
- [ ] No real data anywhere, including the tests.
- [ ] You have a checksum to publish with the JAR ([Publishing](publishing.md)).

## Next

[Troubleshooting](troubleshooting.md) · [Publishing](publishing.md)
