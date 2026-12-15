# Settings sections and status items

Two contributions that need no UI code. Both run in-process and in isolated plugins' hosts the same way (the host binds them).

## Settings section

```java
context.contribute(new SettingsContribution("my.settings", "My plugin", List.of(
        new SettingField("limit", "Monthly limit", SettingType.NUMBER, "500", List.of()),
        new SettingField("mode", "Mode", SettingType.CHOICE, "short", List.of("short", "long")),
        new SettingField("enabled", "Enabled", SettingType.BOOLEAN, "true", List.of()))));
```

Arqueo draws the section in *Settings → Plugins* and stores what the user chooses in the plugin's own
`PluginSettings` under the field `key`; the plugin reads it with `context.settings().get("limit")` and falls back to the
field's default when the key is absent. Booleans are stored as `true`/`false`, numbers as typed (a number field refuses
anything that is not a number). Texts are the plugin's own and are not translated by Arqueo.

## Status item

```java
context.contribute(StatusItemContribution.of("my.status", "Sync ok", StatusTone.GOOD));
// or a value from a query (needs the data scopes of the entities it reads):
new StatusItemContribution("my.pending", "Pending", StatusTone.WARNING, Optional.of(query), "total");
```

Shown as a badge beside the health pill. With a query, the first row's `valueField` follows the label; a failed query
leaves the label alone. Keep labels short.
