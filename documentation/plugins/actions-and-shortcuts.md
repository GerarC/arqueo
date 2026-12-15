# Actions and shortcuts

An **action** is a command with an id and a title. The user can bind it to a keyboard shortcut in *Settings →
Shortcuts*, next to Arqueo's own actions, and the choice is stored in the database.

```java
context.contribute(new ActionContribution(
        "example.export-notes",                         // id: unique, yours
        "Export my notes",                              // title shown in the Shortcuts list
        Optional.of("ctrl+alt+KeyN"),                    // default shortcut as text, or Optional.empty()
        () -> exportNotes()));                          // what it does
```

## The handler

The `Runnable` runs on the **UI thread** when the shortcut is pressed, so it must return quickly: start background
work yourself if it takes time. An exception it throws is reported to the user as a notice and never closes the
window.

An action can only do what your plugin code can do: work without an interface of its own, or use the read ports you
were granted (see [API reference](api-reference.md#plugincontext)). To open a screen of your own, contribute a
[view](views.md): every plugin view automatically gets an action the user can bind to a shortcut.

## Shortcuts

A shortcut is the same text on every frontend: modifiers in the order `ctrl`, `alt`, `shift`, `meta`, then a key
named as the browser's `KeyboardEvent.code` names it:

| Text              | Meaning          |
|-------------------|------------------|
| `ctrl+shift+KeyK` | Ctrl + Shift + K |
| `ctrl+Digit1`     | Ctrl + 1         |
| `ctrl+Comma`      | Ctrl + ,         |
| `alt+ArrowUp`     | Alt + Up arrow   |
| `F5`              | F5               |

Arqueo reads modifiers in any order and case. A malformed text (for example a lone `K`) is a bug in the plugin: the
plugin is *Failed* and nothing it adds is applied. `ctrl` is the primary modifier: a frontend may show it as Cmd.

Rules, so a shortcut never steals the keys people type with:

- A shortcut needs `ctrl`, `alt` or `meta`. Only the function keys `F1`–`F12` can go alone. `shift` alone is not
  enough.
- Two actions cannot share a shortcut.

## Defaults and the user's choice

- **Your default is a suggestion.** If Arqueo or another plugin's action already has that default, yours is
  dropped and the action starts without a shortcut. The user can always bind one.
- **The user's choice wins.** A choice made in Settings overrides your default, and *Restore* brings it back.
- **Ids.** An id of an Arqueo action is reserved; a plugin that uses one is a *Conflict*. Prefix your ids
  (`example.export-notes`).

## Platforms

Actions list only the desktop: a keyboard shortcut has no direct equivalent on every frontend yet.

## Next

[Cookbook](cookbook.md#3-an-action-with-a-default-shortcut) · [Views](views.md) · [Troubleshooting](troubleshooting.md)
