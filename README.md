# Developer Logbook

Developer Logbook is a personal project I am starting to build: a terminal application for keeping a development diary. I want to use it to record what I worked on, what I learned, and any challenges I ran into.

The project is at its starting point. The source layout and dependency JARs are in place, but the application features have not been implemented yet.

## Goals

- Manage projects and keep journal entries under each project.
- Record progress, challenges, and a development stage for each entry.
- Browse and search older entries.
- Save data locally so it is available the next time the app runs.
- Make the interface comfortable to use from the keyboard.

## Planned interface

The app will use a full-screen terminal workspace instead of a numbered menu. The planned interface uses a black background, with a project list on the left, a journal view and editor in the center, optional project details on the right, and a status and command line at the bottom.

Keyboard interaction will take inspiration from Neovim, with normal, insert, and command modes. Planned keys include `j`/`k` for moving through lists, `h`/`l` or `Tab` for switching panels, `i` for editing, `n` for a new entry, `/` for search, and `:` for commands.

## Technology

- Java 17 or newer
- Lanterna for the terminal user interface
- SQLite for local storage
- SQLite JDBC for connecting Java to SQLite

I plan to manage the dependency JAR files manually in `lib/`, without Maven or Gradle.

## Planned features

### Projects

- Create, view, rename, and delete projects.

### Journal entries

- Create, edit, view, and delete entries.
- Store a title, date, progress, challenges, and development stage.
- Browse entries from earlier days.

### Search

- Search entry titles and content.
- Filter by project, date, and development stage.

### Local data

Project and journal data will be stored in a SQLite database under `data/`.

## Development plan

I plan to build the project in small steps:

1. Set up the Java source tree and dependency JARs.
2. Create a basic Lanterna workspace and keyboard navigation.
3. Add normal, insert, and command modes.
4. Add project and journal entry features.
5. Connect the application to SQLite.
6. Add search and filters.
7. Test the application and document how to build and run it.

## Project structure

The current folder layout and the purpose of each source package are described in [STRUCTURE.md](STRUCTURE.md). The build scripts still need to be set up, and the application features can be added gradually.
