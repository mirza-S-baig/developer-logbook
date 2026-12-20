# Developer Logbook

A small Java 21 terminal diary application for recording daily development work,
saving notes, and viewing previous entries.

## Technology

- Java 21
- `javac` and `java` (no Maven or Gradle)
- Lanterna for the terminal user interface
- SQLite for local data storage
- SQLite JDBC for Java/database connectivity
- Git and GitHub for version control

## Features (initial version)

1. Add a diary entry.
2. View previously saved entries.
3. Exit the application.

## Project structure

```text
developer-logbook/
├── lib/                  # External JAR dependencies
├── src/com/logbook/      # Java source code
│   ├── Main.java
│   ├── Database.java
│   ├── DiaryEntry.java
│   ├── DiaryManager.java
│   └── UI.java
├── out/                  # Compiled .class files (generated)
├── data/                 # Local SQLite database
├── .gitignore
└── README.md
```

## Dependencies

Download the Lanterna and SQLite JDBC JAR files and place them in `lib/`.

- Lanterna releases: https://github.com/mabe02/lanterna/releases
- SQLite JDBC releases: https://github.com/xerial/sqlite-jdbc/releases

The JAR files are intentionally not bundled in this starter ZIP. Choose compatible
release versions and keep their filenames in the `lib/` directory.

## Compile

From the project root, on Linux/macOS:

```bash
javac -cp "lib/*" -d out src/com/logbook/*.java
```

On Windows, the same compile command works in Command Prompt or PowerShell:

```powershell
javac -cp "lib/*" -d out src/com/logbook/*.java
```

## Run

Linux/macOS:

```bash
java -cp "out:lib/*" com.logbook.Main
```

Windows:

```powershell
java -cp "out;lib/*" com.logbook.Main
```

## Database

The application will create `data/developer-logbook.db` when database
initialization is implemented. The planned `diary` table contains:

| Column | Type | Purpose |
|---|---|---|
| `log_id` | INTEGER PRIMARY KEY AUTOINCREMENT | Unique entry ID |
| `date` | TIMESTAMP | Creation date and time |
| `content` | TEXT | Diary entry content |

## Development roadmap

1. Set up the project and add JAR dependencies.
2. Implement the SQLite connection.
3. Create the diary table.
4. Implement adding entries.
5. Implement viewing entries.
6. Build the Lanterna interface.
7. Connect the application components.
8. Test and document the application.
