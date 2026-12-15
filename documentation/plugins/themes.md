# Colour themes

A theme has two layers, and you choose how far to go:

1. **A palette**: 13 named colours (plus up to 6 for charts). Arqueo generates every colour of the application from
   it. This is enough for most themes and it works on every frontend.
2. **Optional CSS** (`desktopCss`): a JavaFX stylesheet applied *after* everything else. It can restyle any
   component: radii, borders, spacing, fonts of controls, anything the stylesheet language can reach. Think of the
   snippets and themes of Obsidian: you start from a palette and then change whatever you like.

```java
context.contribute(new ThemeContribution(
                           "example.night",            // id: unique, yours
        "Night (example)",          // label shown in the theme list
                           true,                       // dark: light text on a dark background
                   colours,                    // the palette
                   Optional.of(css)));         // optional desktop CSS; the 4-argument constructor leaves it out
```

The theme appears in *Settings → General → Colour theme* and in the command palette, next to the built-in
Rosé Pine themes, and the choice is remembered.

## The palette

Every colour is `#rrggbb`. All 13 required names must be present; unknown names are rejected.

| Name                | Used for                                                                                                                   |
|---------------------|----------------------------------------------------------------------------------------------------------------------------|
| `background`        | The window background.                                                                                                     |
| `surface`           | Panels and cards.                                                                                                          |
| `overlay`           | Menus and dialogs.                                                                                                         |
| `highlightLow`      | Hover and inset areas.                                                                                                     |
| `highlightMed`      | Borders and selection.                                                                                                     |
| `highlightHigh`     | Strong borders.                                                                                                            |
| `muted`             | The weakest text.                                                                                                          |
| `subtle`            | Secondary text.                                                                                                            |
| `text`              | The main text.                                                                                                             |
| `accent`            | The accent colour (selection, primary actions).                                                                            |
| `success`           | Positive values.                                                                                                           |
| `warning`           | Caution.                                                                                                                   |
| `danger`            | Negative values and errors.                                                                                                |
| `chart1` … `chart6` | Optional. Series colours of the charts, in order. Without them the chart uses `accent`, `success`, `warning` and `danger`. |

From these Arqueo derives the scales (`-color-accent-0` … `-color-accent-9`), the semantic colours, the translucent
variants and the chart alphas, exactly as it does for its own themes. A test guarantees the generator reproduces
the built-in themes, so a plugin theme is consistent with them.

`dark` chooses the base the whole look is built over (dark or light controls), so set it to match your
background.

## Extra CSS (desktop)

`desktopCss` is JavaFX CSS text. It is appended to the generated palette in the same stylesheet, so at equal
specificity **your rules win**, and you can override any variable:

```css
/* Override a colour variable of the look */
.root {
    -color-accent-fg: #ff8a65;
}

/* Restyle controls */
.button {
    -fx-background-radius: 16;
    -fx-border-radius: 16;
    -fx-padding: 6 16 6 16;
}

/* An underline on the selected tab */
.tab-pane > .tab-header-area > .headers-region > .tab:selected {
    -fx-border-color: transparent transparent #ff8a65 transparent;
    -fx-border-width: 0 0 3 0;
}
```

### What you can target

- **Standard controls**: `.button`, `.menu-button`, `.text-field`, `.table-view`, `.table-row-cell`, `.tab-pane`,
  `.context-menu`, `.titled-pane`, `.chart-bar`, `.chart-series-line`, and the rest of JavaFX.
- **Arqueo's own components** use the `uk-` prefix: `.uk-card`, `.uk-badge`, `.uk-banner`, `.uk-chip`,
  `.uk-dialog`, `.uk-nav-item`, `.uk-amount`, `.uk-figure`, `.uk-empty-state`, `.uk-heat-0` … `.uk-heat-4` (heat
  map), `.uk-sankey-node-1` … `.uk-sankey-node-8`, and many more.
- **Window structure**: `.arqueo-window-root`, `.arqueo-top-bar`, `.arqueo-center`, `.arqueo-filter-panel`,
  `.arqueo-inspector`, `.arqueo-summary`.
- **Colour variables**: `-color-*` (the base look) and `-uk-color-*` (Arqueo's tokens, for example
  `-uk-color-surface`, `-uk-color-border`, `-uk-color-hover`, `-uk-shadow`).

The best way to learn the names is to read the stylesheets the application ships (`tokens.css` and the built-in
themes in the `ui-kit` module) and to start from a small change. A rule JavaFX does not understand is ignored and
logged; it never stops the application. Remember that style classes are an *interface you choose to rely on*: they
can change between versions of Arqueo, so keep your CSS small and focused.

### Limits

- The CSS is ignored by frontends other than the desktop one; a web frontend uses the palette.
- A theme cannot bundle fonts or images inside its JAR for use by the CSS.
- It is limited to 512 KB of text.
- CSS is code you run. The same trust as any approved plugin applies ([Security](security.md)).

## Platforms

The theme contribution lists both platforms: the palette is plain data every frontend can turn into its own look.
`desktopCss` only affects the desktop.

## Next

[Cookbook](cookbook.md#1-a-palette-only-theme) · [Examples](examples.md) · [Publishing](publishing.md)
