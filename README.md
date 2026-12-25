# LOGBOOK

A small, keyboard-driven terminal app for capturing development notes.

Create a log, browse it later, or remove it when it is no longer useful. Your
entries stay in a local SQLite database.

## Run

Requires Java 17 or newer. Lanterna and SQLite JDBC are bundled in `lib/`.

```sh
# macOS / Linux
./run.sh
```

```bat
:: Windows
run.bat
```

Each launcher compiles the Java source into `out/` and starts the app. The
first run creates `data/logbook.db` automatically.

## Use

- **Home:** Up/Down or Tab to move, Enter to open. Press `1`–`4` for Create,
  View, Delete, or Exit.
- **Create:** Enter a title and content, then choose Save Log.
- **View:** Up/Down to select a log and read its details. Esc returns home.
- **Delete:** Up/Down to select a log; Enter deletes it.
- **Forms:** Tab moves between fields and buttons. Esc returns home.

## How it works

`Main` starts the database, prepares the logs table, launches the Lanterna UI,
and closes the database on exit. `LogbookUI` builds the screens and handles
navigation. `LogTable` displays selectable entries. `Operations` handles log
creation, listing, and deletion; `DatabaseManager` manages the SQLite
connection and schema.

## Project layout

```text
src/com/logbook/
├── Main.java             # Application entry point
├── DatabaseManager.java  # SQLite connection and schema setup
├── Operations.java       # Create, list, and delete logs
├── LogbookUI.java        # Screens, navigation, theme, and layouts
└── LogTable.java         # Selectable log list
lib/                       # Bundled Java dependencies
data/                      # Local database, created on first run
out/                       # Compiled classes, created by the launcher
```

The local database is ignored by Git. See [UI.md](UI.md) for the UI classes and
[TITLE.md](TITLE.md) for the home title implementation.
