# Developer Logbook

A simple Java 21 terminal diary application for developers to record daily programming activities, save notes, and view previous entries.

The application uses SQLite for persistent local storage and Lanterna for its terminal user interface.

## Technology Stack

- **Java 21** – Main programming language
- **JDK (`javac` and `java`)** – Compile and run the application
- **JAR files** – Manually managed external dependencies
- **Lanterna** – Terminal user interface (TUI)
- **SQLite** – Local database
- **SQLite JDBC** – Java/database connectivity
- **Git and GitHub** – Version control and project hosting
- **Zed** – Code editor

**Note:** This project does not use Maven, Gradle, or any other build management tool. External dependencies are downloaded and managed manually.

## Features (Initial Version)

1. **Add Entry** – Write and save a diary entry.
2. **View Entries** – Display previously saved diary entries.
3. **Exit** – Close the application safely.

## Project Structure

```text
developer-logbook/
│
├── lib/                      # External JAR dependencies
│   ├── lanterna.jar
│   └── sqlite-jdbc.jar
│
├── src/
│   └── com/
│       └── logbook/
│           ├── Main.java
│           ├── Database.java
│           ├── DiaryEntry.java
│           ├── DiaryManager.java
│           └── UI.java
│
├── out/                      # Compiled Java classes
├── data/                     # SQLite database
│   └── developer-logbook.db
│
├── run.sh                    # Linux/macOS run script
├── run.bat                   # Windows run script
├── .gitignore
└── README.md
```

## Dependencies

Download the required JAR files and place them inside the `lib/` directory.

- **Lanterna:** https://github.com/mabe02/lanterna/releases
- **SQLite JDBC:** https://github.com/xerial/sqlite-jdbc/releases

The JAR files are managed manually and are not downloaded automatically.

## Building and Running

The project uses `javac` to compile Java source files and `java` to execute the application.

### Linux/macOS

Run the application using:

```bash
./run.sh
```

If necessary, make the script executable first:

```bash
chmod +x run.sh
```

### Windows

Run the application using:

```cmd
run.bat
```

### Manual Compilation

If you prefer to compile manually:

```bash
javac -cp "lib/*" -d out src/com/logbook/*.java
```

### Manual Execution

Linux/macOS:

```bash
java -cp "out:lib/*" com.logbook.Main
```

Windows:

```cmd
java -cp "out;lib/*" com.logbook.Main
```

The run scripts automatically compile the source files before starting the application. Execution only proceeds if compilation succeeds.

## Database Design

**Database file:** `data/developer-logbook.db`

**Table:** `diary`

| Column | Type | Description |
|---|---|---|
| `log_id` | INTEGER PRIMARY KEY AUTOINCREMENT | Unique entry ID |
| `date` | TIMESTAMP | Entry creation date and time |
| `content` | TEXT NOT NULL | Diary entry content |

The database and table will be initialized automatically when database functionality is implemented.

## Java Class Responsibilities

| Class | Responsibility |
|---|---|
| `Main.java` | Application entry point |
| `Database.java` | SQLite connection and table initialization |
| `DiaryEntry.java` | Represents a diary entry |
| `DiaryManager.java` | Handles adding and retrieving entries |
| `UI.java` | Displays the terminal interface and handles user interaction |

## Development Roadmap

1. Project setup and JAR dependency configuration.
2. Implement SQLite database connection.
3. Create the diary table.
4. Implement adding diary entries.
5. Implement viewing saved entries.
6. Build the Lanterna terminal interface.
7. Integrate all application components.
8. Test, debug, and document the application.

## Learning Objectives

Through this project, the goal is to understand:

- Java fundamentals and object-oriented programming.
- Java compilation and classpath configuration.
- Manual JAR dependency management.
- JDBC and SQLite integration.
- SQL operations (`CREATE`, `INSERT`, `SELECT`).
- Exception handling and resource management.
- Terminal UI development using Lanterna.
- Git and GitHub workflows.

## Project Goal

Build a clean, fully functional Java 21 terminal diary application that allows developers to record and retrieve daily work notes using SQLite.

The application will run locally, use manually managed JAR dependencies, and require no Maven or Gradle.
