# Architecture

Paperlite follows a **local-first Clean Architecture** built with Kotlin, Jetpack Compose (Material 3), Room, Hilt, and Coroutines/Flow.

## Layer Overview

```text
io.github.prateekthakur272.paperlite/
├── data/
│   ├── network/        # OpenGraph URL preview fetcher + in-memory cache
│   ├── preferences/    # SharedPreferences-backed AppPreferences
│   ├── reminder/       # AlarmManager scheduler, ReminderReceiver, BootReceiver
│   ├── repository/     # Room & file repository implementations
│   └── room/           # Entities, DAOs, database (v6), migrations, converters
├── di/                 # Hilt modules (AppModule, RoomModule)
├── domain/
│   ├── markdown/       # NoteMarkdownCodec (parse/serialize/tags/URLs/checklists)
│   ├── model/          # Document, ContentBlock, Reminder, NoteColorThemes, UrlPreview
│   ├── reminder/       # ReminderScheduler interface
│   └── repository/     # DocumentRepository, ReminderRepository, FileRepository
└── presentation/
    ├── composables/    # Shared UI components (ConfirmationDialog, AnimationView)
    ├── navigation/     # Type-safe AppRoute + docked MainBottomNavBar
    ├── screen/
    │   ├── documents/  # Notes home screen (grid/list, search, filters, cards)
    │   ├── editor/     # WYSIWYG block editor, AttrTextOps, floating toolbar, URL previews
    │   ├── reminders/  # Standalone & note-linked reminders screen
    │   └── settings/   # Persisted settings + Open Source Licenses screen
    └── theme/          # Centralized AppTheme, Color, Type, LocalIsDarkTheme
```

## Rich Text & Storage Model

Paperlite uses a **Hybrid Block + Markdown** model:

- **`NoteMarkdownCodec`** converts between Markdown strings stored in Room and structured `ParsedBlock`s (`PARAGRAPH`, `H1`, `H2`, `BULLET`, `NUMBER`, `TODO`, `QUOTE`, `CODE`) with indentation (`0..3`) and per-UTF-16-code-unit inline formatting bitmasks (`BOLD`, `ITALIC`, `STRIKE`, `CODE`, `MARK`).
- **No raw Markdown syntax is ever shown while editing.** `AttrTextOps` maintains plain text and `IntArray` format marks in sync using prefix/suffix diffing, and renders styles, URLs, `#tags`, and find highlights via Compose `AnnotatedString` / `VisualTransformation`.
- **Binary media** (images) are stored as separate `IMAGE` blocks referencing app-private files copied into `context.filesDir` with MIME-resolved extensions. Deleting a note or image block cleans up the file on disk.

## Database Schema (Room v6)

- **`documents`**: Notes metadata (`id`, `title`, `isPinned`, `colorKey`, `reminderAt`, `reminderTitle`, `reminderDescription`, `createdAt`, `updatedAt`).
- **`content_blocks`**: Ordered note blocks (`id`, indexed `document_id`, `type`, `data`, `orderIndex`, `createdAt`, `updatedAt`) with `ON DELETE CASCADE`.
- **`reminders`**: Standalone reminders (`id`, `title`, `description`, `triggerAt`, `isCompleted`, indexed nullable `document_id` with `ON DELETE SET NULL`, `createdAt`, `updatedAt`).

Migrations are defined in `DocumentDatabase` (`MIGRATION_2_3`, `MIGRATION_3_4`, `MIGRATION_4_5`, `MIGRATION_5_6`).

## Reminders & Scheduling

- `AlarmManagerReminderScheduler` uses `setExactAndAllowWhileIdle` when permitted on Android 12+ and gracefully falls back to `setAndAllowWhileIdle`.
- Each alarm uses a prefixed unique request code (`note_<id>` or `rem_<id>`) so multiple reminders on the same note never collide.
- `ReminderReceiver` posts high-priority notifications on the `note_reminders` channel and deep-links either to `AppRoute.Document(id)` (note-linked) or `AppRoute.Reminders` (standalone).
- `BootReceiver` reschedules all upcoming note and standalone reminders after `BOOT_COMPLETED`.

## Centralized Theming

`AppTheme` exposes `LocalIsDarkTheme` and wraps content in a full-screen Material 3 `Surface`, ensuring consistent light/dark colors across every screen, tinted note card, and editor canvas. `MainActivity` syncs system bar icon contrast via `enableEdgeToEdge` in a `SideEffect`.
