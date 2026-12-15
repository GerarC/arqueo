# Publishing your plugin

A plugin is a file people will run with their financial data in the same process. How you share it matters as much as
what it does.

## Before you release

- Walk through the [checklist](testing-and-debugging.md#a-checklist-before-you-share-it).
- **Version it.** Put a real `Arqueo-Plugin-Version` in the manifest and bump it on every release: Settings shows it,
  and users can tell builds apart.
- **Declare only the permissions you use.** The user reads the list before approving.
- **Name your ids with a prefix you own** (`yourname.`) so they never clash.

## What to publish

| Item                                                     | Why                                                                                                                           |
|----------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------|
| The JAR                                                  | The thing users install.                                                                                                      |
| The **SHA-256** of the JAR                               | Users compare it with the short hash Settings shows before approving.                                                         |
| The source                                               | So anyone can read what they are approving.                                                                                   |
| A short description                                      | What it adds, which permissions it asks for and why, and whether it uses the network.                                         |
| The Arqueo version and contract version it was built for | `Arqueo-Plugin-Api` and the application release.                                                                              |
| A licence                                                | Plugins are your work, so choose one. Arqueo itself is AGPL-3.0: check what that means for code that links against its types. |

Compute the checksum:

```bash
sha256sum my-plugin.jar          # Linux, macOS, Git Bash
certutil -hashfile my-plugin.jar SHA256   # Windows
```

## What users should do

Read [Security](security.md) first, then: download from a source you trust, compare the checksum, install into the
[plugins folder](README.md#where-plugins-live), approve in Settings (no restart needed). Replace the file to update, press *Look again* and
approve the new one.

## Contributing it to the repository

A plugin that is useful for everyone can live in [`plugins/`](../../plugins/README.md) next to the examples, built by
the same Gradle setup and tested. Open an issue or a pull request first; the same rules as the rest of the project
apply (no real data, English everywhere, small focused tests).

## Next

[Security](security.md) · [API reference](api-reference.md)
