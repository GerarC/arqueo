# Widgets

A widget is a screen element described **as data**: you give a title, a size and a *spec* with a data query, and
Arqueo runs the query with your plugin's scopes and draws it with its own components. No UI code, no JavaFX, no
dependency beyond the contract, so the same plugin can work on the desktop and on the web.

```java
context.contribute(new WidgetContribution("my.count", "Stored movements", WidgetSize.SMALL,
        new KpiSpec(new DataQuery("movement", Optional.empty(), List.of(), List.of(),
                List.of(new AggregateSpec(AggregateKind.COUNT, Optional.empty(), "n")), List.of(), 0, 0),
                "n", "Movements", ValueFormat.NUMBER)));
```

| Spec           | Shows                                                                                                    |
|----------------|----------------------------------------------------------------------------------------------------------|
| `KpiSpec`      | One figure: `valueField` of the first row of the query, with a label.                                     |
| `TableSpec`    | The rows of the query as a table (`columns`, or every field of the first row).                            |
| `ChartSpec`    | `LINE`, `BAR` or `PIE`: one point per row, `xField` for the label and `yField` for the value.             |
| `CalendarSpec` | A heat map, one square per day: `dateField` and `valueField`. Use a query that keeps one currency.        |

A widget needs the `data:` scopes of the entities its query reads; without them the plugin fails to load. On the
desktop each widget is a view of its own in the views menu. The query runs off the UI thread; a failed query shows its
error code instead of breaking the window.

The repository's `plugins/spending-overview` is a complete example: three widgets (a figure, a calendar heat map and a
bar chart per month) in one small class and a `plugin.json` that asks for `data:movement:read`.

Not built yet: widgets on the dashboard, interactive pages with forms and actions, `navigate`, settings and status
specs, `notify`.
