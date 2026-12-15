# Getting started

This page builds a plugin from nothing, installs it and approves it. The example adds one colour theme because it
needs no data, but the steps are the same for every kind.

## 1. What you need

- **JDK 25.** Plugins are compiled for the Java version Arqueo runs on.
- Arqueo's two contract JARs: `arqueo-plugin-api` and `arqueo-domain`. Build them from a checkout of the repository:

  ```bash
  ./gradlew :libs:plugin-api:jar :domain:jar
  # libs/plugin-api/build/libs/*.jar  and  domain/build/libs/*.jar
  ```

  Copy both into a `lib/` folder of your plugin project. You compile **against** them and do **not** bundle
  them: Arqueo provides these classes at run time.

A plugin can also use any class of the Java platform that the packaged application includes. If you bundle
third-party libraries, put them inside your JAR (a "fat" JAR) and keep them private to the plugin.

## 2. The project

A plain Gradle project (any build tool works, it only has to produce a JAR with a manifest):

```kotlin
// build.gradle.kts
plugins { java }

java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }

dependencies {
    compileOnly(files("lib/arqueo-plugin-api.jar", "lib/arqueo-domain.jar"))
}

tasks.jar {
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "1",
            "Arqueo-Plugin-Class" to "example.NightPlugin",
            "Arqueo-Plugin-Name" to "Night",
            "Arqueo-Plugin-Version" to "1.0",
            "Arqueo-Plugin-Permissions" to ""   // none needed for a theme
        )
    }
}
```

The manifest attributes:

| Attribute                   | Required | Meaning                                                                                                                          |
|-----------------------------|----------|----------------------------------------------------------------------------------------------------------------------------------|
| `Arqueo-Plugin-Api`         | yes      | Version of the plugin contract you built against. Today `1`. A different value makes the plugin *Incompatible*.                  |
| `Arqueo-Plugin-Class`       | yes      | Fully qualified name of your entry class.                                                                                        |
| `Arqueo-Plugin-Name`        | no       | Display name (the file name is used when missing).                                                                               |
| `Arqueo-Plugin-Version`     | no       | Your version, shown in Settings.                                                                                                 |
| `Arqueo-Plugin-Permissions` | no       | Comma-separated permissions: `READ_MOVEMENTS`, `READ_ACCOUNTS`, `READ_REPORTS`. An unknown name makes the plugin *Incompatible*. |

## 3. The entry class

One public class with a public no-argument constructor, implementing `ArqueoPlugin`:

```java
package example;

import io.github.gerarc.arqueo.pluginapi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.PluginContext;
import io.github.gerarc.arqueo.pluginapi.contribution.ThemeContribution;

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

`register` runs once, while Arqueo starts. Keep it quick, and do not keep the
`PluginContext` after it returns: contributing is only valid while `register` runs.

## 4. Build and install

```bash
./gradlew jar
```

Copy `build/libs/<your>.jar` into the [plugins folder](README.md#where-plugins-live).

## 5. Approve and restart

1. Open Arqueo, then **Tools → Settings → Plugins** (or press `Ctrl+,`).
2. Your plugin is listed as *Pending approval* with its file name, a short hash and the permissions it declares.
3. Press **Approve**, read the confirmation, confirm.
4. Restart Arqueo. The plugin is *Loaded* and its theme appears in *Settings → General → Colour theme* and in the
   command palette (`Ctrl+K`).

If something is wrong the card shows the status and the reason (see [statuses](README.md#statuses)). The
application log has the details of an exception thrown by your code.

## Tips

- **Pick unique ids.** Prefix every id with something that is yours (`example.night`). An id that Arqueo or another
  plugin already uses makes the whole plugin a *Conflict*.
- **Be defensive in `register`.** If it throws, the plugin is *Failed* and nothing it contributed is applied.
- **Never test with real data.** Use invented figures and synthetic documents, always.
- **Rebuild means re-approve.** A new build has a new hash. That is the point of the approval.

## A complete example

The repository contains a working plugin with one of every kind of contribution, built with Gradle and with all of
its data invented: [`plugins/example`](../../plugins/README.md). Build it with `./gradlew :plugins:example:jar` and
use its `build.gradle.kts` (the manifest) as a template.
