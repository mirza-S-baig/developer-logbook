# LOGBOOK

A keyboard-driven terminal notebook for development notes. Write an entry,
find it later, and keep your notes in a local SQLite database.

Built with Java 17, [Lanterna](https://github.com/mabe02/lanterna), and SQLite.
The interface uses a full-screen terminal view; your notes remain on your
computer in `data/logbook.db`.

## Get started

You need Java 17 or newer. The required Lanterna and SQLite JDBC libraries are
already included in `lib/`, so no build tool or network download is needed.

**macOS or Linux**

```sh
./run.sh
```

**Windows**

```bat
run.bat
```

The launcher moves to the project folder, creates `out/` and `data/` if needed,
compiles the Java files for Java 17, and starts `com.logbook.Main`. The app
creates the database and its table on the first launch. To start fresh, close
the app and remove `data/logbook.db`; this permanently removes your saved
entries.

## Use the app

- On the home screen, move with **↑ / ↓** or **Tab**, then press **Enter**.
  Press **1**, **2**, **3**, or **4** to open Create, View, Delete, or Exit.
- **Create a Log:** enter a title and content, then choose Save Log. A title is
  required.
- **View Logs:** move through the list with **↑ / ↓**. The selected entry's
  title, creation time, and content appear in the details panel.
- **Delete a Log:** select an entry with **↑ / ↓**, then press **Enter** to
  delete it.
- Press **Esc** to return to the home screen. In forms, **Tab** moves between
  fields and buttons.

## How the code fits together

The app is kept small and uses direct calls between the terminal interface,
operations, and database manager:

```text
Main
 ├─ DatabaseManager ── SQLite file: data/logbook.db
 ├─ Operations ─────── table setup and log data operations
 └─ LogbookUI ──────── screens and keyboard input
      └─ LogTable ──── selectable list of log entries
```

When the app starts, `Main` opens the database, asks `Operations` to create or
migrate the `logs` table, and launches `LogbookUI`. The UI calls the log
operations when a person saves, views, or deletes entries. On exit, `Main`
closes the database connection. The launcher compiles source into `out/`; those
files are generated and should not be committed.

## Source guide

All Java source is in `src/com/logbook/` and uses the `com.logbook` package.

### `Main.java` — startup and shutdown

`main` is the Java entry point. It initializes SQLite, prepares the schema,
creates the UI with a `LogOperations` instance, and runs the app. Its `finally`
block closes the database even if startup or the UI fails. A nonzero exit code
is returned when the app cannot start.

### `DatabaseManager.java` — database connection

This class owns the shared JDBC connection and the path to the SQLite file.

- `initialize()` creates the data directory and database file when needed,
  opens SQLite, and enables foreign-key checks. On POSIX systems it restricts
  the directory and database permissions to the current user.
- `getConnection()` returns the open connection and initializes it if needed.
- `close()` closes the connection during shutdown.
- The private file helpers validate that the database path is a regular file,
  reject symbolic links, and apply owner-only permissions where supported.

### `Operations.java` — schema and log data

This file separates database work from terminal drawing.

- `createLogsTable()` creates the `logs` table on a new install. If it finds
  the older `updated_at` column, it copies the existing entries into the
  current schema inside a transaction, preserving IDs and creation times.
- `LogEntry` is the data object returned to the UI: ID, title, content, and
  creation time.
- `LogResult` carries a success flag and a message for create and delete
  actions.
- `LogOperations.createLog(title, content)` trims and checks the title, then
  inserts a row using a prepared statement.
- `LogOperations.viewLogs()` reads entries newest first and returns a list of
  `LogEntry` objects.
- `LogOperations.getLog(id)` reads one entry by ID.
- `LogOperations.deleteLog(id)` deletes the matching row and reports whether
  one was found.

The table stores `id`, `title`, `content`, and `created_at`. SQL values supplied
by the user are passed as prepared-statement parameters.

### `LogbookUI.java` — screens and interaction

`LogbookUI` builds the Lanterna screens and connects user actions to
`LogOperations`. It also contains private helper classes so the UI stays in
the requested two source files.

- `run()` opens a terminal screen and restores it when the app exits.
  `run(Screen)` runs the interface on an existing screen.
- `LogbookGUI.handleInput()` handles Escape, the home number shortcuts, and
  keeps View Logs navigation inside the log list.
- `show()` builds the requested screen, creates the full-screen window, and
  chooses its initial keyboard focus.
- `buildHome()`, `buildCreate()`, `buildView()`, `buildDelete()`, and
  `buildExit()` build the five app screens. `emptyState()` is used when a log
  list has no entries.
- `withFrame()` adds the screen header and footer. `Footer` displays keyboard
  hints and operation messages.
- `HomeBanner` draws the home logo and tagline with Lanterna graphics.
- `Layouts` contains the custom positioning rules: `HomeLayout` arranges the
  home screen; `ColumnLayout` stacks form sections; `CenteredLayout` centers a
  group; `SplitLayout` places log list and details side by side or stacked;
  `Row` describes how a component uses space in a column.
- `LogbookTheme` sets the black background, white text, and blue selection
  styling.
- Small helpers such as `label()`, `button()`, `box()`, and `actionsRow()` keep
  component creation consistent.

For a closer UI class and method reference, see [UI.md](UI.md). The home title
and its drawing code are described in [TITLE.md](TITLE.md).

### `LogTable.java` — selectable log list

`LogTable` extends Lanterna's table component. `setLogs()` fills the visible
rows and keeps the matching `LogEntry` objects. `selectedLog()` returns the
entry at the current row. Its key handling detects selection changes and runs
a callback so the details panel can update. In Delete Log, its Enter action
calls the delete operation.

## Project files

```text
.
├── src/com/logbook/         Java application source
│   ├── Main.java            Startup and shutdown
│   ├── DatabaseManager.java SQLite connection and file setup
│   ├── Operations.java      Schema and log operations
│   ├── LogbookUI.java       Lanterna screens, layouts, and theme
│   └── LogTable.java        Selectable log list
├── lib/                     Bundled Lanterna and SQLite JDBC JARs
├── data/                    Local database, created at runtime
├── out/                     Compiled classes, created at runtime
├── run.sh                   macOS and Linux launcher
├── run.bat                  Windows launcher
├── .gitignore               Excludes local and generated files from Git
├── UI.md                    UI reference
└── TITLE.md                 Home title reference
```

`data/logbook.db` and `out/` are local runtime files and are ignored by Git.
The database is not included when you share or publish the source.

## Contributing

Issues and small, focused pull requests are welcome. Before changing code:

1. Read the relevant source guide above and follow the existing Java style.
2. Keep database access in `DatabaseManager` or `Operations`; keep terminal
   drawing and keyboard behavior in `LogbookUI` and `LogTable`.
3. If the database schema changes, update `createLogsTable()` so existing
   databases are handled safely.
4. Build with the appropriate launcher (`./run.sh` or `run.bat`) and manually
   check the screens affected by your change.
5. Describe what changed and how you checked it in your pull request.

Please do not commit `out/`, `data/logbook.db`, or other generated local files.
