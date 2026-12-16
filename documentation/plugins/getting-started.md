# Getting started

Build a plugin, install it, approve it. About ten minutes the first time.

> [!TIP]
> The fastest way to start is to **copy a plugin of the repository** (see [Examples](examples.md)) and change it.
> They are real, tested and built with the same Gradle setup you will use. The rest of this page explains each piece.

```mermaid
flowchart LR
    A["1. Set up<br/>the project"] --> B["2. Write the<br/>entry class"]
    B --> C["3. Build the JAR"]
    C --> D["4. Drop it in<br/>the plugins folder"]
    D --> E["5. Approve it<br/>in Settings"]
    E --> F["6. Use it"]
```

## 1. Set up the project

You need **JDK 25**: plugins are compiled for the Java version Arqueo runs on. Then pick a route.

### Route A: inside the Arqueo repository (recommended)

Best if you will contribute the plugin, or just want the least friction. Copy a folder of `plugins/`, rename it, and
register it in `settings.gradle.kts`:

```kotlin
include("plugins:my-plugin")
```

Its `build.gradle.kts` is a few lines (the manifest is the important part):

```kotlin
plugins {
    id("arqueo.javafx-conventions")        // use "arqueo.java-conventions" when you need no JavaFX
}

dependencies {
    compileOnly(project(":libs:plugin-api-ui"))   // brings plugin-api; it is all a plugin needs to compile
}

tasks.jar {
    archiveFileName = "arqueo-my-plugin.jar"
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "io.github.you.myplugin.MyPlugin",
        )
    }
}
```

The JAR alone is no longer the plugin: a plugin is a **folder** with a `plugin.json` next to the JAR (see
[The manifest](#the-manifest)). The example plugins of the repository have a `pluginFolder` task that builds it;
copy it. Build it with `./gradlew :plugins:my-plugin:pluginFolder`. Nothing in the application depends on `plugins/`: your plugin never
ends up in the installer, it is a separate JAR the user installs.

### Route B: a project of your own

Build the two contract JARs once from a checkout of the repository (they depend on nothing, not even on each other's
internals):

```bash
./gradlew :libs:plugin-api:jar :libs:plugin-api-ui:jar
# libs/plugin-api/build/libs/   libs/plugin-api-ui/build/libs/
```

Copy them into a `lib/` folder of your project and compile **against** them, never bundling them: Arqueo provides
these classes at run time.

```kotlin
plugins { java }

java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }

repositories { mavenCentral() }

dependencies {
    compileOnly(files("lib/arqueo-plugin-api.jar", "lib/arqueo-plugin-api-ui.jar"))
    // Only for views and actions that touch JavaFX types; the application provides JavaFX at run time.
    compileOnly("org.openjfx:javafx-controls:<version>")
}

tasks.jar {
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "example.NightPlugin",
        )
    }
}
```

> [!NOTE]
> Use the JavaFX version of the repository (`javafx` in `gradle/libs.versions.toml`). Any build tool works:
> all Arqueo needs is a JAR with the manifest below.

### The manifest

A plugin is a folder named after its id, inside the plugins folder:

```
plugins/
  my-plugin/
    plugin.json
    my-plugin.jar          <- exactly one JAR (shade third-party libraries into it)
    i18n/ ...              <- anything else the plugin ships
```

`plugin.json`:

```json
{
  "id": "my-plugin",
  "name": "My plugin",
  "version": "0.1",
  "api": "3",
  "class": "io.github.you.myplugin.MyPlugin",
  "permissions": ["READ_ACCOUNTS"],
  "scopes": ["data:movement:read"]
}
```

| Field         | Required | Meaning                                                                                                                                                  |
|---------------|----------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| `id`          | yes      | Short name: lowercase letters, digits and hyphens, 3 to 50 characters. **Must equal the folder name**, otherwise the plugin *Failed*. Settings, the change log and the plugin's data are keyed by it. |
| `api`         | yes      | Version of the plugin contract you built against. Today `3` (in development). A different value makes the plugin *Incompatible*.                       |
| `class`       | yes      | Fully qualified name of your entry class.                                                                                                                |
| `name`        | no       | Display name (the id is used when missing).                                                                                                              |
| `version`     | no       | Your version, shown in Settings.                                                                                                                         |
| `permissions` | no       | Coarse permissions of the old ports: `READ_MOVEMENTS`, `READ_ACCOUNTS`, `READ_REPORTS`, `READ_IMPORTS`, `READ_CHANGES`. An unknown name makes it *Incompatible*. |
| `isolation`   | no       | `process` runs the plugin in a child JVM, see [Isolation](isolation.md). |
| `requires`, `optional` | no | Plugin ids this one needs (it does not start without them) or uses when present. |
| `scopes`      | no       | Data scopes, see the [Data API](data-api.md): `data:<entity>:read`, `data:<entity>.<field>:read`, `data:<entity>:write`. A scope of another shape makes it *Incompatible*. |

**Unknown fields.** A field `plugin.json` does not list above makes the plugin *Failed* (so a misspelled `scoppes` is never
silently ignored). The file is described by [`plugin.schema.json`](plugin.schema.json); point your editor at it for
completion and checking.

**The approval hashes the whole folder** (every file): changing `plugin.json` or anything else makes the plugin
pending again. Arqueo runs a verified private copy of the folder, so a file swapped after the approval never runs.
Approvals are kept **next to** the plugins folder (`approved-plugins.txt`), never inside it, and a plugin's own data
lives in `plugin-data/<id>/` next to it, so copying or syncing the plugins folder never brings approvals or data.

## 2. Write the entry class

One public class with a public no-argument constructor, implementing `ArqueoPlugin`. This one adds a colour theme
(it needs no data, so no permissions):

```java
package example;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;

import java.util.Map;

public class NightPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new ThemeContribution("example.night", "Night (example)", true, Map.ofEntries(
                Map.entry("background", "#0f1419"), Map.entry("surface", "#151c24"),
                Map.entry("overlay", "#1c2630"), Map.entry("highlightLow", "#18212b"),
                Map.entry("highlightMed", "#2a3744"), Map.entry("highlightHigh", "#3b4a5a"),
                Map.entry("muted", "#5c6f80"), Map.entry("subtle", "#8fa3b5"),
                Map.entry("text", "#dbe6f0"), Map.entry("accent", "#59c2ff"),
                Map.entry("success", "#7fd9a6"), Map.entry("warning", "#ffb454"),
                Map.entry("danger", "#f07178"))));
    }
}
```

`register` runs once, while Arqueo starts. Keep it quick, and do not keep the `PluginContext` after it returns:
contributing is only valid while `register` runs. Ports you ask for during `register` can be kept and used later.

## 3. Build

```bash
./gradlew jar          # or :plugins:my-plugin:jar on route A
```

## 4. Install

Copy the JAR into the [plugins folder](README.md#where-plugins-live) (*Settings → Plugins* shows the exact path).

## 5. Approve

1. Open Arqueo, then **Tools → Settings → Plugins** (or press `Ctrl+,`).
2. Your plugin is listed as *Pending approval* with its file name, a short hash and the permissions it declares.
3. Press **Approve**, read the confirmation, confirm.

## 6. Use it

The plugin starts as soon as you approve it: it is *Loaded*, no restart needed. (A JAR copied while Arqueo
runs shows up after *Look again* in *Settings → Plugins*.) A theme appears in *Settings → General → Colour theme* and in the command
palette (`Ctrl+K`); a view in the views menu; an action in *Settings → Shortcuts*; a parser starts recognising
documents on the next import.

> [!IMPORTANT]
> **Rebuilding means re-approving.** A new build has a new hash, and the approval is bound to the hash. That is the
> point of the approval, and it is also why a development loop needs a [test database](testing-and-debugging.md).

## Tips

- **Pick unique ids.** Prefix every id with something that is yours (`example.night`). An id that Arqueo or another
  plugin already uses makes the whole plugin a *Conflict*.
- **Be defensive in `register`.** If it throws, the plugin is *Failed* and nothing it contributed is applied.
- **Never test with real data.** Use invented figures and synthetic documents, always.
- **One plugin can contribute many things**, of any kind. Keep them together only if they belong together.

## Next

- Not sure what to build? See the [Cookbook](cookbook.md) for copy-paste recipes.
- Test it properly: [Testing and debugging](testing-and-debugging.md).
- Something does not work: [Troubleshooting](troubleshooting.md).
