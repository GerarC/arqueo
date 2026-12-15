# Troubleshooting and FAQ

## My plugin does not show up in Settings → Plugins

| Check                             | Why                                                                                                    |
|-----------------------------------|--------------------------------------------------------------------------------------------------------|
| Is the JAR in the right folder?   | *Settings → Plugins* shows the exact path. Only folders directly in it are read, each with a `plugin.json` and exactly one JAR; loose JARs are ignored. |
| Did you look again after copying? | The folder is read at start and when you press *Look again* in *Settings → Plugins*.                   |
| Are you in demo mode?             | Demo mode never loads external plugins.                                                                |
| Is `plugin.json` in the folder?   | It must have `id` (equal to the folder name), `api` and `class`.                                       |

## It is listed but not working

| Status               | Typical causes and fixes                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
|----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Pending approval** | Normal. Approve it. If it was approved before, you rebuilt it: a new file has a new hash.                                                                                                                                                                                                                                                                                                                                                                                                    |
| **Incompatible**     | `api` in `plugin.json` is not `3`, or `permissions` has a name (or `scopes` a shape) this version does not know (check the spelling, they are upper case with underscores).                                                                                                                                                                                                                                                                                                                             |
| **Conflict**         | One of your ids is taken, by Arqueo or by another plugin. Prefix your ids. A conflict applies **none** of the plugin.                                                                                                                                                                                                                                                                                                                                                                        |
| **Failed**           | The log says why: the class named in the manifest does not exist (a typo, or it is not public with a public no-argument constructor), `register` threw, you called `context.port(...)` without declaring the permission, an argument was invalid (a colour that is not `#rrggbb`, a shortcut such as `K`), you used a class that is not part of the contract (a `NoClassDefFoundError`: only the Java platform, JavaFX and `pluginapi` are visible to a plugin), or you contributed nothing. |

All the details are in the [log](testing-and-debugging.md#read-the-log), lines of `PluginHostAdapter`.

## Questions

**It says *Loaded* but I see nothing.**
Each kind shows up somewhere different: themes in *Settings → General → Colour theme* and in the palette, views in
the views menu (after Arqueo's own), actions in *Settings → Shortcuts*, parsers only when a matching document is
imported. A theme or view contributed in a plugin whose platform list excludes the desktop is skipped.

**My shortcut does nothing.**
Either it was already taken by another action (then yours starts with no shortcut: look in *Settings → Shortcuts*) or
the user changed it. A shortcut also needs `ctrl`, `alt` or `meta` unless it is `F1`–`F12`.

**My view is empty or the window freezes.**
You are probably calling a port on the UI thread. Do it in a background thread and update the nodes with
`Platform.runLater`. If the factory throws, the view shows a notice and the error is in the log.

**`PluginPermissionException`.**
You asked for a port whose permission is not in the manifest, or a port that is not offered. Declare the permission
(see the [ports table](api-reference.md#ports)).

**Can I add a menu entry, a dialog, a chart, a new report?**
Not as separate kinds yet. A [view](views.md) is a free JavaFX screen, so you can draw charts and tables in it. A new
kind of contribution is a change to the application: see below.

**Can I write data? Change a transaction or a category?**
No: the ports a plugin can ask for are read-only. Plugins add; they do not edit the user's history.

**Can a plugin call the network or read files?**
It is Java code in the application's process, so technically yes, and that is exactly why you approve each file. See
[Security](security.md). Do not do it without saying so.

**Do plugins work in the web version?**
Parsers and the palette of a theme are written to be portable. Views, actions and theme CSS are desktop only. A web
server never loads third-party JARs.

**How do I update a plugin?**
Replace the JAR, press *Look again*, approve the new file. Raise `Arqueo-Plugin-Version` so the user can tell them apart.

**Will my plugin break when Arqueo updates?**
Within one contract version the types stay compatible. A change that cannot be raises the version and your plugin is
listed as *Incompatible* instead of failing strangely. See [Compatibility](api-reference.md#compatibility).

**I need something the contract does not offer.**
Open an issue describing the plugin you want to write. New ports and new kinds are added deliberately, always
read-only and behind a permission.

## Next

[Cookbook](cookbook.md) · [API reference](api-reference.md)
