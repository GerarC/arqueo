# Dependencies, services, texts and development mode

## Depending on another plugin

```json
{ "id": "my-report", "requires": ["arqueo-categories"], "optional": ["arqueo-tags"] }
```

- `requires`: the plugin loads only when those plugins are **running**. If one stops (revoked, removed, changed), the
  plugins that require it stop too. The reason shown is *It needs another plugin that is not running.*
- `optional`: the plugin may call them when they run; it loads without them.
- Plugins load in dependency order. Only the plugins you name can be called: the user sees them in the manifest at
  approval time.

## Services

A plugin offers services as **plain data in, plain data out**: every plugin has its own class loader, so types of one plugin
are invisible to another.

```java
// the provider (it may contribute nothing else)
context.provide("category-of", request -> Map.of("category", lookup((String) request.get("text"))));

// the caller
Map<String, Object> answer = context.call("arqueo-categories", "category-of", Map.of("text", description));
```

The service runs on the provider's own thread with a 5 second limit (three failures in a row cut a plugin off), under the
provider's scopes: it is the provider that decides what it reveals. The caller only gets a failure, never the message of
the provider. Calling a plugin you did not name throws `PluginPermissionException`.

## Texts in the user's language

Put UTF-8 files in the plugin folder: `i18n/messages.properties` (default) and `i18n/messages_es.properties`, ...

```java
String title = context.text("report.title", year);   // "Report {0}" in messages.properties
```

The language of the user is used first, then `messages.properties`; a missing key shows the key, so gaps are visible.

## Notices

```java
context.notify(context.text("import.done", count), NoticeLevel.INFO);
```

Shows the user a short toast that names the plugin. At most 5 a minute and 200 characters; more is dropped silently.
Isolated plugins cannot send notices yet.

## Development mode

```bash
./gradlew :plugins:my-plugin:pluginFolder
./gradlew :infrastructure:entry-points:javafx:run --args="--plugin-dev plugins/my-plugin/build/plugin/my-plugin"
```

`--plugin-dev <folder>` runs Arqueo on **demo data** with that plugin folder loaded and approved for this run only (the
folder is copied to a temporary one; your real plugins, approvals and database are never touched). Rebuild the plugin and
press *Look again* in Settings → Plugins: the folder is copied again and the new build runs.

## Testing without Arqueo

`libs/plugin-testkit` has `FakePluginContext`, a context that records what the plugin contributes and answers the data
port, services and texts from the test:

```java
FakePluginContext context = new FakePluginContext().withScopes("data:movement:read")
        .onQuery(query -> new DataRows(List.of(Map.of("n", 3L)), false));
new MyPlugin().register(context);
assertThat(context.contributions(WidgetContribution.class)).hasSize(1);
```

It does not enforce scopes (Arqueo does); it only checks that some data scope was declared.
