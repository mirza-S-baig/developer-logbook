package com.logbook.ui;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.Border;
import com.googlecode.lanterna.gui2.BorderLayout;
import com.googlecode.lanterna.gui2.Borders;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.ComponentRenderer;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Interactable;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LayoutManager;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.SameTextGUIThread;
import com.googlecode.lanterna.gui2.Separator;
import com.googlecode.lanterna.gui2.AbstractComponent;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.TextGUIGraphics;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.logbook.Operations.LogEntry;
import com.logbook.Operations.LogOperations;
import com.logbook.Operations.LogResult;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Full-screen Lanterna interface for the Developer Logbook.
 *
 * Each screen is placed inside a full-screen panel titled LOGBOOK and uses a
 * minimal black, white, and blue workspace for its operation.
 */
public class LogbookUI {

    private enum View { HOME, CREATE, VIEW, DELETE, EXIT }

    private final LogOperations logOps;
    private LogbookGUI gui;
    private BasicWindow currentWindow;
    private View currentView;
    private Footer currentFooter;
    private Interactable firstFocus;
    private boolean running = true;

    public LogbookUI(LogOperations logOps) {
        this.logOps = logOps;
    }

    /** Opens a real terminal and runs the UI until the user exits. */
    public void run() throws IOException {
        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        try {
            run(screen);
        } finally {
            screen.stopScreen();
        }
    }

    /** Runs the UI on an existing Lanterna screen (also usable for tests). */
    public void run(Screen screen) throws IOException {
        gui = new LogbookGUI(screen);
        gui.setTheme(LogbookTheme.create());
        gui.setBlockingIO(true);

        show(View.HOME);
        gui.updateScreen();

        while (running) {
            try {
                gui.processInput();
            } catch (EOFException e) {
                break;
            }
            gui.updateScreen();
        }
    }

    private final class LogbookGUI extends MultiWindowTextGUI {
        LogbookGUI(Screen screen) {
            super(new SameTextGUIThread.Factory(), screen);
        }

        @Override
        public boolean handleInput(KeyStroke key) {
            if (key.getKeyType() == KeyType.Escape &&
                currentView != View.HOME) {
                show(View.HOME);
                return true;
            }
            if (currentView == View.VIEW &&
                (key.getKeyType() == KeyType.Tab ||
                 key.getKeyType() == KeyType.ArrowLeft ||
                 key.getKeyType() == KeyType.ArrowRight)) {
                return true;
            }
            if (currentView == View.HOME &&
                key.getKeyType() == KeyType.Character &&
                key.getCharacter() != null) {
                switch (key.getCharacter()) {
                    case '1': show(View.CREATE); return true;
                    case '2': show(View.VIEW);   return true;
                    case '3': show(View.DELETE); return true;
                    case '4': show(View.EXIT);   return true;
                    default: break;
                }
            }
            return super.handleInput(key);
        }
    }

    private void show(View view) {
        currentView = view;
        firstFocus = null;
        currentFooter = null;

        Component content;
        switch (view) {
            case HOME:   content = buildHome();   break;
            case CREATE: content = buildCreate(); break;
            case VIEW:   content = buildView();   break;
            case DELETE: content = buildDelete(); break;
            case EXIT:   content = buildExit();   break;
            default:     content = buildHome();   break;
        }

        BasicWindow window = new BasicWindow();
        window.setHints(Set.of(
            Window.Hint.FULL_SCREEN,
            Window.Hint.NO_DECORATIONS,
            Window.Hint.NO_POST_RENDERING
        ));
        Border frame = view == View.HOME
            ? Borders.singleLine()
            : Borders.singleLine(" LOGBOOK ");
        frame.setComponent(content);
        window.setComponent(frame);

        if (currentWindow != null) {
            gui.removeWindow(currentWindow);
        }
        currentWindow = window;
        gui.addWindow(window);
        gui.setActiveWindow(window);
        gui.getScreen().clear();
        if (firstFocus != null) {
            window.setFocusedInteractable(firstFocus);
        }
        window.invalidate();
    }

    private void setStatus(String message, boolean highlight) {
        if (currentFooter != null) {
            currentFooter.setStatus(message, highlight);
        }
    }

    private List<LogEntry> loadLogs() {
        try {
            return logOps.viewLogs();
        } catch (Exception e) {
            setStatus("Could not load logs: " + e.getMessage(), true);
            return new ArrayList<>();
        }
    }

    // ------------------------------------------------------------------
    // Screens
    // ------------------------------------------------------------------

    private Component buildHome() {
        Panel root = new Panel(new Layouts.HomeLayout());
        root.setFillColorOverride(LogbookTheme.BLACK);
        root.addComponent(homeLogo());
        root.addComponent(new Separator(Direction.HORIZONTAL));

        Panel menu = new Panel(
            new LinearLayout(Direction.VERTICAL).setSpacing(0));
        menu.setFillColorOverride(LogbookTheme.BLACK);

        String[] items = {
            "Create a Log", "View Logs", "Delete a Log", "Exit"
        };
        View[] targets = {
            View.CREATE, View.VIEW, View.DELETE, View.EXIT
        };
        for (int i = 0; i < items.length; i++) {
            View target = targets[i];
            Button choice = button(centered(items[i], 22),
                () -> show(target));
            menu.addComponent(choice);
            if (i == 0) {
                firstFocus = choice;
            }
        }
        root.addComponent(menu);
        root.addComponent(label(
            "1-4 choose   ·   ↑↓ / Tab move   ·   Enter select",
            LogbookTheme.MUTED));
        return root;
    }

    private Component buildCreate() {
        TextBox title = titleBox();
        TextBox content = contentBox();

        Panel actions = actionsRow(
            button("Save Log", () -> {
                LogResult result = logOps.createLog(
                    title.getText(), content.getText());
                if (result.success) {
                    title.setText("");
                    content.setText("");
                    title.setCaretPosition(0);
                }
                setStatus(result.message, true);
                if (currentWindow != null &&
                    (result.success ||
                     "Title cannot be empty.".equals(result.message))) {
                    currentWindow.setFocusedInteractable(title);
                }
            }),
            button("Back", () -> show(View.HOME))
        );

        Panel form = new Panel(new Layouts.ColumnLayout(4, 0, 0, 1, 76));
        form.setFillColorOverride(LogbookTheme.BLACK);
        form.addComponent(box(" TITLE ", title), Layouts.Row.fixed(3));
        form.addComponent(box(" CONTENT ", content), Layouts.Row.fill());
        form.addComponent(actions, Layouts.Row.compact(1));

        firstFocus = title;
        return withFrame("CREATE LOG", form,
            "Tab next field   ·   Enter next / save   ·   Esc home");
    }

    private Component buildView() {
        List<LogEntry> logs = loadLogs();
        if (logs.isEmpty()) {
            return emptyState("VIEW LOGS", "No logs found.",
                "Create your first log from the home menu.");
        }

        Label heading = label("", LogbookTheme.WHITE, SGR.BOLD);
        Label dates = label("", LogbookTheme.MUTED);
        TextBox body = contentBox();
        body.setReadOnly(true);
        body.setEnabled(false);

        LogTable[] holder = new LogTable[1];
        LogTable table = new LogTable(() -> {
            LogEntry selected = holder[0].selectedLog();
            if (selected == null) {
                heading.setText("");
                dates.setText("");
                body.setText("");
                return;
            }
            heading.setText("#" + selected.id + "  " + selected.title);
            dates.setText("Created " + shortDate(selected.createdAt) +
                "   ·   Updated " + shortDate(selected.updatedAt));
            body.setText(selected.content);
            body.setCaretPosition(0);
        });
        holder[0] = table;
        table.setEscapeByArrowKey(false);

        Panel detail = new Panel(new Layouts.ColumnLayout(1, 0, 0, 0, 200));
        detail.setFillColorOverride(LogbookTheme.BLACK);
        detail.addComponent(heading, Layouts.Row.fixed(1));
        detail.addComponent(dates, Layouts.Row.fixed(1));
        detail.addComponent(new Separator(Direction.HORIZONTAL),
            Layouts.Row.fixed(1));
        detail.addComponent(body, Layouts.Row.fill());

        table.setLogs(logs, 0);

        Panel split = new Panel(new Layouts.SplitLayout(0.42, 72, 2));
        split.setFillColorOverride(LogbookTheme.BLACK);
        split.addComponent(box(" LOGS ", table));
        split.addComponent(box(" ENTRY ", detail));

        firstFocus = table;
        return withFrame("VIEW LOGS", split,
            "↑↓ select   ·   Esc home");
    }

    private Component buildDelete() {
        List<LogEntry> logs = loadLogs();
        if (logs.isEmpty()) {
            return emptyState("DELETE LOG", "No logs found.",
                "There are no logs to delete.");
        }

        LogTable[] tableHolder = new LogTable[1];

        class DeleteConfirmation {
            final Panel area = new Panel(new Layouts.CenteredLayout(1, 0));
            Button primary;

            DeleteConfirmation() {
                area.setFillColorOverride(LogbookTheme.BLACK);
            }

            void showPrompt(LogEntry selected) {
                area.removeAllComponents();
                area.addComponent(label(
                    selected == null
                        ? "Select a log."
                        : "Selected: #" + selected.id + "  " +
                          oneLine(selected.title),
                    LogbookTheme.WHITE));
                primary = button("Delete Selected", () -> {
                    LogEntry target = tableHolder[0].selectedLog();
                    if (target == null) {
                        setStatus("Select a log first.", true);
                    } else {
                        showConfirm(target);
                    }
                });
                area.addComponent(actionsRow(primary,
                    button("Back", () -> show(View.HOME))));
            }

            void showConfirm(LogEntry target) {
                area.removeAllComponents();
                area.addComponent(label(
                    "Delete #" + target.id + " \"" +
                    oneLine(target.title) + "\"? This cannot be undone.",
                    LogbookTheme.WHITE));
                primary = button("Confirm Delete", () -> {
                    LogResult result = logOps.deleteLog(target.id);
                    show(View.DELETE);
                    setStatus(result.message, true);
                });
                area.addComponent(actionsRow(primary,
                    button("Cancel", () -> {
                        setStatus("Deletion cancelled.", true);
                        showPrompt(tableHolder[0].selectedLog());
                        if (currentWindow != null) {
                            currentWindow.setFocusedInteractable(primary);
                        }
                    })));
                if (currentWindow != null) {
                    currentWindow.setFocusedInteractable(primary);
                }
            }
        }

        DeleteConfirmation prompt = new DeleteConfirmation();
        LogTable table = new LogTable(
            () -> prompt.showPrompt(tableHolder[0].selectedLog()));
        tableHolder[0] = table;
        table.setEnterAction(() -> {
            LogEntry selected = tableHolder[0].selectedLog();
            if (selected != null) {
                LogResult result = logOps.deleteLog(selected.id);
                show(View.DELETE);
                setStatus(result.message, true);
            }
        });
        table.setLogs(logs, 0);

        Panel form = new Panel(new Layouts.ColumnLayout(4, 0, 0, 1, 76));
        form.setFillColorOverride(LogbookTheme.BLACK);
        form.addComponent(box(" SELECT LOG TO DELETE ", table),
            Layouts.Row.fill());
        form.addComponent(prompt.area, Layouts.Row.fixed(3));

        firstFocus = table;
        return withFrame("DELETE LOG", form,
            "↑↓ select   ·   Enter delete   ·   Esc home");
    }

    private Component buildExit() {
        Panel root = new Panel(new Layouts.CenteredLayout(1, -2));
        root.setFillColorOverride(LogbookTheme.BLACK);
        root.addComponent(label("──────────────", LogbookTheme.BLUE_DIM));
        root.addComponent(label("Exit the logbook?", LogbookTheme.WHITE));

        Button yes = button("Yes, Exit", () -> running = false);
        Button cancel = button("Cancel", () -> show(View.HOME));
        root.addComponent(actionsRow(yes, cancel));

        firstFocus = yes;
        return root;
    }

    private Component emptyState(String screenTitle, String message,
                                 String detail) {
        Panel center = new Panel(new Layouts.CenteredLayout(1, -1));
        center.setFillColorOverride(LogbookTheme.BLACK);
        center.addComponent(label(message, LogbookTheme.WHITE, SGR.BOLD));
        center.addComponent(label(detail, LogbookTheme.MUTED));
        Button back = button("Back", () -> show(View.HOME));
        center.addComponent(back);
        firstFocus = back;
        return withFrame(screenTitle, center, "Esc home");
    }

    // ------------------------------------------------------------------
    // Frame & component helpers
    // ------------------------------------------------------------------

    private Component withFrame(String subtitle, Component content,
                                String hint) {
        Panel root = new Panel(new BorderLayout());
        root.setFillColorOverride(LogbookTheme.BLACK);

        Panel header = new Panel(new HeaderLayout());
        header.setFillColorOverride(LogbookTheme.BLACK);
        header.addComponent(label(subtitle, LogbookTheme.WHITE));
        header.addComponent(new Separator(Direction.HORIZONTAL));

        Footer footer = new Footer(hint);
        currentFooter = footer;

        root.addComponent(header, BorderLayout.Location.TOP);
        root.addComponent(content, BorderLayout.Location.CENTER);
        root.addComponent(footer.panel, BorderLayout.Location.BOTTOM);
        return root;
    }

    private static final class HeaderLayout implements LayoutManager {
        @Override
        public TerminalSize getPreferredSize(List<Component> components) {
            return new TerminalSize(40, components.size());
        }
        @Override
        public boolean hasChanged() {
            return false;
        }
        @Override
        public void doLayout(TerminalSize size, List<Component> components) {
            int y = 0;
            for (Component c : components) {
                int width = c instanceof Separator
                    ? Math.max(8, Math.min(size.getColumns() - 4, 64))
                    : c.getPreferredSize().getColumns();
                width = Math.max(1, Math.min(width, size.getColumns()));
                c.setPosition(new TerminalPosition(
                    Math.max(0, (size.getColumns() - width) / 2), y));
                c.setSize(new TerminalSize(width, 1));
                y++;
            }
        }
    }

    private static final class Footer {
        final Panel panel;
        final Label status;

        Footer(String hint) {
            panel = new Panel(new Layouts.CenteredLayout(0, 0));
            panel.setFillColorOverride(LogbookTheme.BLACK);
            status = label("", LogbookTheme.WHITE);
            panel.addComponent(status);
            panel.addComponent(label(hint, LogbookTheme.MUTED));
        }

        void setStatus(String message, boolean highlight) {
            status.setText(message == null ? "" : oneLine(message));
            status.setForegroundColor(highlight
                ? LogbookTheme.BLUE_LIGHT
                : LogbookTheme.MUTED);
        }
    }

    private static Label label(String text, TextColor color, SGR... styles) {
        Label label = new Label(text);
        label.setForegroundColor(color);
        label.setBackgroundColor(LogbookTheme.BLACK);
        for (SGR style : styles) {
            label.addStyle(style);
        }
        return label;
    }

    private static final class HomeBanner extends AbstractComponent<HomeBanner> {
        private static final String[] ART = makeBanner();
        private static final String TAGLINE =
            "Your Personal Knowledge, Organized.";

        @Override
        protected ComponentRenderer<HomeBanner> createDefaultRenderer() {
            return new ComponentRenderer<>() {
                @Override
                public TerminalSize getPreferredSize(HomeBanner component) {
                    return new TerminalSize(41, 7);
                }

                @Override
                public void drawComponent(TextGUIGraphics graphics,
                                          HomeBanner component) {
                    int width = graphics.getSize().getColumns();
                    int height = graphics.getSize().getRows();
                    graphics.setBackgroundColor(LogbookTheme.BLACK).fill(' ');
                    if (width >= 41 && height >= 7) {
                        graphics.setForegroundColor(LogbookTheme.BLUE_LIGHT)
                            .enableModifiers(SGR.BOLD);
                        for (int row = 0; row < ART.length; row++) {
                            graphics.putString((width - ART[row].length()) / 2,
                                row, ART[row]);
                        }
                        drawCentered(graphics, TAGLINE, 6, width,
                            LogbookTheme.WHITE);
                    } else {
                        drawCentered(graphics, "LOGBOOK", 0, width,
                            LogbookTheme.BLUE_LIGHT);
                        if (height >= 3) {
                            drawCentered(graphics, TAGLINE, 2, width,
                                LogbookTheme.WHITE);
                        }
                    }
                }
            };
        }

        private static String[] makeBanner() {
            String[][] letters = {
                {"10000", "10000", "10000", "10000", "11111"},
                {"01110", "10001", "10001", "10001", "01110"},
                {"01110", "10001", "10000", "10111", "01110"},
                {"11110", "10001", "11110", "10001", "11110"},
                {"01110", "10001", "10001", "10001", "01110"},
                {"01110", "10001", "10001", "10001", "01110"},
                {"10001", "10001", "11111", "10001", "10001"}
            };
            String[] rows = new String[5];
            for (int row = 0; row < rows.length; row++) {
                StringBuilder line = new StringBuilder();
                for (int letter = 0; letter < letters.length; letter++) {
                    if (letter > 0) line.append(' ');
                    for (char pixel : letters[letter][row].toCharArray()) {
                        line.append(pixel == '1' ? '#' : ' ');
                    }
                }
                rows[row] = line.toString();
            }
            return rows;
        }

        private static void drawCentered(TextGUIGraphics graphics,
                                         String text, int row, int width,
                                         TextColor color) {
            graphics.setForegroundColor(color).enableModifiers(SGR.BOLD);
            graphics.putString(Math.max(0, (width - text.length()) / 2),
                row, text);
        }
    }

    private static Component homeLogo() {
        return new HomeBanner();
    }

    private static Button button(String text, Runnable action) {
        return new Button(text, action);
    }

    private static Panel actionsRow(Button... buttons) {
        Panel row = new Panel(
            new LinearLayout(Direction.HORIZONTAL).setSpacing(3));
        row.setFillColorOverride(LogbookTheme.BLACK);
        for (Button button : buttons) {
            row.addComponent(button);
        }
        return row;
    }

    private static Border box(String title, Component child) {
        Border border = Borders.singleLine(title);
        border.setComponent(child);
        return border;
    }

    private static TextBox titleBox() {
        TextBox box = new TextBox(new TerminalSize(40, 1), "",
            TextBox.Style.SINGLE_LINE);
        box.setVerticalFocusSwitching(false);
        box.setHorizontalFocusSwitching(false);
        return box;
    }

    private static TextBox contentBox() {
        TextBox box = new TextBox(new TerminalSize(40, 8), "",
            TextBox.Style.MULTI_LINE);
        box.setVerticalFocusSwitching(false);
        return box;
    }

    private static String centered(String text, int width) {
        String value = oneLine(text);
        if (value.length() >= width) {
            return value;
        }
        int left = (width - value.length()) / 2;
        int right = width - value.length() - left;
        return " ".repeat(left) + value + " ".repeat(right);
    }

    private static String oneLine(String text) {
        return text == null ? "" : text.replaceAll("\\s*\\r?\\n\\s*", " ");
    }

    private static String shortDate(String timestamp) {
        if (timestamp == null) {
            return "";
        }
        return timestamp.length() >= 16
            ? timestamp.substring(5, 16)
            : timestamp;
    }
}
