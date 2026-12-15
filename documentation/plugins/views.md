# Views

A view is a screen of your own in the main area of the desktop application. It shows up in the views menu on the
left (after Arqueo's own views), in the command palette, and in the folded rail with an icon. You draw it with
JavaFX and feed it with data from the read ports you were granted.

Views are drawn with JavaFX, so they live in a separate module, `libs/plugin-api-ui`, that adds JavaFX to the
contract. Compile against `arqueo-plugin-api-ui` too (`./gradlew :libs:plugin-api-ui:jar`) and against the JavaFX
modules your code uses, which the application already provides at run time.

```java
public class HelloPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        // Declare READ_ACCOUNTS in the manifest to be allowed to ask for this port.
        ListAccountYearsServicePort years = context.port(ListAccountYearsServicePort.class);

        context.contribute(new ViewContribution("example.hello", "Hello view", () -> {
            Label info = new Label("Loading...");
            Thread.startVirtualThread(() -> {
                int count = years.years().size();                    // off the UI thread
                Platform.runLater(() -> info.setText("Years with data: " + count));
            });
            return new VBox(12, new Label("Hello from a plugin"), info);
        }));
    }
}
```

## How a view behaves

- **The factory runs on the JavaFX thread, the first time the view is opened.** The result is kept: the node you
  return is the view, and it stays alive while the application runs.
- **Never block the JavaFX thread.** Calls to a port can take a moment. Start the work in the background and update
  the nodes with `Platform.runLater`, as the example does.
- **A failing view is isolated.** If the factory throws, the view shows a notice and the error is logged; the
  window keeps working.
- **Filters are yours to read.** The global filter panel (range, currency, search) belongs to Arqueo's own views; a
  plugin view builds whatever controls it needs.
- **Styling follows the theme.** Use the standard controls and Arqueo's style classes (`uk-muted`, `uk-card`...)
  and your view takes on the active theme, including themes from plugins. See [Themes](themes.md#what-you-can-target).

## Shortcuts for views

Every plugin view gets an action, `plugin.view.<id>`, titled with the name of the view. It has no default shortcut;
the user can bind one in *Settings → Shortcuts* and press it to jump to your view.

## Data: the ports

The read ports are listed in the [API reference](api-reference.md#ports). A view that needs several kinds of data
asks for several permissions, and the user sees all of them before approving. Ask only for what you use.

## Ids

A view id is unique among views. The ids of Arqueo's own views are reserved (`accounts`, `summary`, `behaviour`,
`recurring`, `profile`, `planning`, `documents`, `reconciliation`, `audit`). Prefix yours.

## Platforms

Views list only the desktop. A web frontend will get its own way to extend the screens; the ports your view reads
are the same ones a web client uses through the REST API.

## Next

[Cookbook](cookbook.md#5-a-view-that-loads-data-in-the-background) · [API reference](api-reference.md#ports) · [Testing and debugging](testing-and-debugging.md)
