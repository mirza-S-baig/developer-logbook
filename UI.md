# User Interface Guide

The terminal interface is built with Lanterna. Its Java code is now in two
files: `LogbookUI.java` contains the screens, layout managers, and theme, while
`LogTable.java` displays selectable logs.

## `src/com/logbook/LogbookUI.java`

Main controller for the terminal screens. It opens the alternate terminal
screen, handles keys, builds each page inside a full-screen border, and calls
the log operations. The home border has no title; other screens use `LOGBOOK`
as the border title.

### `LogbookUI`

- `View` lists the available screens: home, create, view, delete, and exit.
- `LogbookUI(LogOperations logOps)` stores the database operations used by the
  screens.
- `run()` opens a terminal screen, starts the UI, and restores the terminal
  when the app exits.
- `run(Screen screen)` starts the Lanterna GUI on a supplied screen and keeps
  updating it until the user exits. A supplied screen can also be used in
  automated checks.

### `LogbookGUI`

Private Lanterna GUI class used to handle app-wide keys.

- `LogbookGUI(Screen screen)` connects the GUI to the terminal screen.
- `handleInput(KeyStroke key)` sends Escape back home, handles home-menu number
  shortcuts, and keeps View Logs navigation in the log list.

### Screen methods

- `show(View view)` builds and displays the requested screen, then sets its
  initial keyboard focus.
- `buildHome()` creates the centered `LOGBOOK` banner, tagline, divider, main
  menu, and keyboard hint. The banner is drawn with Lanterna graphics and
  adjusts for smaller terminals.
- `HomeBanner` is the custom Lanterna component for the home wordmark. Its
  renderer measures the banner and draws its logo, tagline, and compact
  fallback with `TextGUIGraphics`.
- `buildCreate()` creates the title and content form and saves a new log.
- `buildView()` creates the log list and read-only details pane. Selecting a
  row updates the details.
- `buildDelete()` creates the log list. Enter deletes the highlighted log.
- `buildExit()` asks whether to close the app.
- `emptyState(String screenTitle, String message, String detail)` displays a
  message when a screen has no logs to show.

### Other `LogbookUI` methods and classes

- `setStatus(String message, boolean highlight)` updates the footer message.
- `loadLogs()` reads logs and reports a load error in the footer.
- `withFrame(String subtitle, Component content, String hint)` adds a header
  and footer around a screen's content.
- `HeaderLayout` places the app name, screen name, and divider in the header.
  Its `getPreferredSize`, `hasChanged`, and `doLayout` methods provide the
  Lanterna layout size and positions.
- `Footer` holds the keyboard hint and status label. Its constructor builds
  them; `setStatus(String message, boolean highlight)` changes the message and
  its color.
- `label(String text, TextColor color, SGR... styles)` creates a styled label.
- `button(String text, Runnable action)` creates a button with an action.
- `actionsRow(Button... buttons)` places buttons in a horizontal row.
- `box(String title, Component child)` puts a titled border around a component.
- `titleBox()` creates a one-line title input.
- `contentBox()` creates a multi-line text area.
- `centered(String text, int width)` pads text to a chosen width.
- `oneLine(String text)` replaces line breaks with spaces.
- `shortDate(String timestamp)` shortens a timestamp for display.
- `DeleteConfirmation` is a helper inside `buildDelete()`. Its constructor
  creates the prompt area. `showPrompt` shows
  the selected log and delete button. `showConfirm` asks for final confirmation
  and performs the deletion.

## `src/com/logbook/LogTable.java`

Lanterna table that displays log IDs, titles, and creation dates. It keeps the
matching log records so the UI can read the selected log.

- `LogTable(Runnable onSelectionChange)` creates the table and stores what to
  do when the selected row changes.
- `handleKeyStroke(KeyStroke keyStroke)` lets Lanterna process a key, then
  checks whether the selected row changed.
- `setLogs(List<LogEntry> entries, int preferredRow)` fills the table and
  selects a row.
- `setEnterAction(Runnable action)` sets what happens when Enter is pressed on
  the selected row.
- `selectedLog()` returns the selected log, or `null` if there is no selection.
- `notifyIfChanged()` runs the callback only when the selected row changes.
- `oneLine(String text)` makes a title fit on one table row.
- `formatDate(String timestamp)` shortens the date shown in the table.

## Nested `LogbookTheme` in `src/com/logbook/LogbookUI.java`

Defines the Lanterna theme: black background, white text, and bright blue
selection text on a navy background.

- `LogbookTheme()` is private because this class only provides shared theme
  values and methods.
- `create()` loads the default Lanterna theme if available, applies the app's
  colors and component styles, and returns the finished theme.
- `set(Properties props, String key, String value)` stores one theme setting.
- `setStyle(Properties props, String definition, String style, String fg,
  String bg, String sgr)` stores a component's foreground, background, and
  text style.

## Nested `Layouts` in `src/com/logbook/LogbookUI.java`

Contains small Lanterna layout managers that position UI components.

- `Layouts()` is private because the class only groups layout helpers.
- `Row` describes the height and width behavior of an item in a column.
  `Row(int height, boolean fillWidth)` stores those settings.
  `fixed(int height)` gives it a fixed height; `fill()` uses leftover space;
  `compact(int height)` uses a fixed height and the component's preferred
  width.
- `ColumnLayout(int sideMargin, int topMargin, int bottomMargin, int gap,
  int maxWidth)` creates a centered vertical layout. `getPreferredSize` finds
  its requested size, `hasChanged` reports that its rules are fixed, and
  `doLayout` positions its components.
- `CenteredLayout(int gap, int verticalBias)` creates a centered group.
  `getPreferredSize` measures the group, `hasChanged` reports fixed rules, and
  `doLayout` positions the group.
- `HomeLayout()` arranges the home title, divider, menu, and hint.
  `getPreferredSize` gives its requested size, `hasChanged` reports fixed
  rules, and `doLayout` positions those four items.
- `SplitLayout(double leftRatio, int minWideColumns, int gap)` arranges two
  panes side by side on wide terminals and one above the other on narrow
  terminals. `getPreferredSize` sets its requested size, `hasChanged` reports
  fixed rules, and `doLayout` positions both panes.

The three layout methods come from Lanterna's `LayoutManager` interface:
`getPreferredSize` measures, `hasChanged` says whether the layout rules
changed, and `doLayout` assigns component sizes and positions.
