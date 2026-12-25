# Project Structure

This document describes the current layout of the Developer Logbook project and what each directory/file is for.

## Directory layout

```text
developer-logbook/
├── .git/                   # Git repository metadata (local version history)
├── .gitignore              # Git ignore rules
├── README.md               # Project overview and roadmap
├── STRUCTURE.md            # This file (project structure reference)
├── run.sh                  # Build-and-run script for macOS/Linux
├── run.bat                 # Build-and-run script for Windows
├── data/
│   └── .gitkeep            # Placeholder to keep data/ tracked by Git
├── lib/
│   ├── lanterna.jar        # Lanterna library JAR (terminal UI)
│   └── sqlite-jdbc.jar     # SQLite JDBC driver JAR (database access)
├── out/                    # Compiled class output directory (generated)
│   └── Main.class          # Compiled Main class (generated; ignored by Git)
└── src/
    └── com/
        └── logbook/
            └── Main.java   # Application entry point (stub)
```

## Directory and file details

### Top level

- **`.git/`**: Git’s internal metadata for this repository (commits, branches, history). Not part of the application code.
- **`.gitignore`**: Tells Git which files/folders to ignore. Currently ignores:
  - `.DS_Store` (macOS metadata)
  - `out/` and `*.class` (compiled output)
  - `data/*.db`, `data/*.db-shm`, `data/*.db-wal` (local SQLite database files)
- **`README.md`**: Project overview and development plan. It explains the goal (a keyboard-driven terminal developer logbook), planned features (projects, journal entries, search/filter, local persistence), planned UI (Lanterna full-screen TUI with Neovim-style modes/keys), tech stack (Java 17+, Lanterna, SQLite, SQLite JDBC), and the planned build steps.
- **`STRUCTURE.md`**: Reference for the project layout and the purpose of each directory/file.
- **`run.sh`**: macOS/Linux shell script to compile and run the app. It:
  - changes to the project root (`cd` to the script’s directory),
  - creates `out/` and `data/` if they don’t exist,
  - compiles all Java source files under `src/` with `lib/*` on the classpath into `out/` (`javac -cp "lib/*" -d out ...`),
  - runs the application with `java -cp "out:lib/*" com.logbook.Main`.
  The script exits on failure.
- **`run.bat`**: Windows batch script to compile and run the app. It:
  - changes to the project root (`cd /d` to the script’s directory),
  - creates `out/` and `data/` if they don’t exist,
  - compiles `src\com\logbook\*.java` with `lib/*` on the classpath into `out/`,
  - runs the application with `java -cp "out;lib/*" com.logbook.Main`,
  - pauses before closing the window (including on compile failure).

### `data/`

- **Purpose (planned):** Stores local application data. The README plans for project and journal data to be saved in a SQLite database under this folder.
- **`.gitkeep`**: Empty placeholder file so the `data/` directory is tracked by Git. Actual database files created here are ignored by Git (see `.gitignore`).

### `lib/`

- **Purpose:** Manually managed dependency JARs (no Maven/Gradle).
- **`lanterna.jar`**: Lanterna library used to build the terminal user interface (screen rendering, panels/windows, keyboard input handling).
- **`sqlite-jdbc.jar`**: SQLite JDBC driver that allows the Java application to connect to and read/write a local SQLite database.

### `out/`

- **Purpose:** Destination for compiled `.class` files produced by `javac`. This directory is generated/build output and is ignored by Git.
- **`Main.class`**: Compiled bytecode for `Main.java` (generated when the project is built). It will be regenerated on compile.

### `src/com/logbook/`

- **Purpose:** Java source root for the application code (package path `com/logbook`).
- **`Main.java`**: The application entry point (`public static void main`). Currently a stub with a placeholder comment; this is where application startup will be wired (e.g., initializing the UI and database, then launching the app).

## Current state / notes

- The project is in an early scaffold stage: the folder structure and dependency JARs are in place, but application features are not implemented yet.
- `Main.java` is located in `src/com/logbook/` but does not currently declare `package com.logbook;` (this will likely be added as development begins).
- `run.sh` compiles all `*.java` files under `src/`, while `run.bat` currently compiles only `src\com\logbook\*.java`; if more packages/classes are added, the Windows script may need to be updated to match.
- The previous version of this file mentioned `lib/slf4j-api.jar`, but that JAR is not currently present in `lib/`. Add it later only if logging support is needed.
