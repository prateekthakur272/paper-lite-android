# Paperlite

Paperlite is a **minimal, local-first rich note-taking & reminders app** for Android, built with Kotlin, Jetpack Compose (Material 3), Room, and Hilt.

## Screenshots

| Notes (Light) | Notes (Dark) | Rich Editor |
| :---: | :---: | :---: |
| ![Notes Light](docs/screenshots/notes-light.png) | ![Notes Dark](docs/screenshots/notes-dark.png) | ![Rich Editor](docs/screenshots/editor.png) |

| Code & URL Previews | Reminders | Settings |
| :---: | :---: | :---: |
| ![Code & URL Previews](docs/screenshots/editor-code-url.png) | ![Reminders](docs/screenshots/reminders.png) | ![Settings](docs/screenshots/settings.png) |

## Highlights
- **Hybrid Block + Markdown WYSIWYG Editor**: Rich headings, lists, checklists, quotes, code blocks, images, and inline formatting (`Bold`, `Italic`, `Strike`, `Highlight`, `Code`) without ever showing raw Markdown syntax.
- **Standalone & Note-Linked Reminders**: Dedicated Reminders tab, custom title/description, quick presets, Material 3 date/time pickers, `AlarmManager` notifications with deep-linking, and reboot rescheduling.
- **Automatic URL Previews**: OpenGraph link preview cards fetched in the background with in-memory caching.
- **Export & Import**: Export single notes as **PDF**, **Markdown (Obsidian)**, **HTML**, or **Plain Text**; export/restore full `.paperlite.zip` backups (including images & reminders) and import `.md`/`.txt` files.
- **Keep-Style Organization**: Grid/list toggle, 9 light/dark note color themes, pinning, live search, filters, sorting, `#tags`, and interactive inline checklists on cards.
- **Centralized Theming & Settings**: Persisted `System`/`Light`/`Dark` theme, default layout, default font size, link preview toggle, and Open Source Licenses screen.

## Documentation
- [Getting Started](docs/getting-started.md) — Prerequisites, setup, and build commands
- [Features](docs/features.md) — Full overview of notes, editor, reminders, and settings
- [Architecture](docs/architecture.md) — Layer structure, Room v6 schema, and editor engine
- [Releasing & Signing](docs/releasing.md) — Local `key.properties` signing and GitHub Actions releases
- [Contributing](docs/contributing.md) — Development workflow and conventions

## Tech Stack
- **Kotlin** · **Jetpack Compose (Material 3)** · **Room** · **Hilt** · **Coroutines & Flow** · **Coil** · **Lottie** · **Timber**
- **Package ID**: `io.github.prateekthakur272.paperlite`

---

Made with ❤️ by Prateek Thakur
