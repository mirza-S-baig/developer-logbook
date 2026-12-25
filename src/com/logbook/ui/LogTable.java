package com.logbook.ui;

import com.googlecode.lanterna.gui2.Interactable;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.logbook.Operations.LogEntry;
import java.util.ArrayList;
import java.util.List;

/** Selectable list of logs with a selection-change callback. */
final class LogTable extends Table<String> {

    private final Runnable onSelectionChange;
    private Runnable onEnter;
    private List<LogEntry> logs = new ArrayList<>();
    private int lastSelectedRow = -1;

    LogTable(Runnable onSelectionChange) {
        super("ID", "TITLE", "UPDATED");
        this.onSelectionChange = onSelectionChange;
        setSelectAction(() -> {
            notifyIfChanged();
            if (onEnter != null) {
                onEnter.run();
            }
        });
    }

    @Override
    public synchronized Interactable.Result handleKeyStroke(
            KeyStroke keyStroke) {
        Interactable.Result result = super.handleKeyStroke(keyStroke);
        notifyIfChanged();
        return result;
    }

    void setLogs(List<LogEntry> entries, int preferredRow) {
        this.logs = new ArrayList<>(entries);
        getTableModel().clear();
        for (LogEntry log : logs) {
            getTableModel().addRow(
                String.valueOf(log.id),
                oneLine(log.title),
                formatDate(log.updatedAt)
            );
        }
        lastSelectedRow = -1;
        int row = logs.isEmpty()
            ? 0
            : Math.max(0, Math.min(preferredRow, logs.size() - 1));
        setSelectedRow(row);
        notifyIfChanged();
    }

    void setEnterAction(Runnable action) {
        onEnter = action;
    }

    LogEntry selectedLog() {
        int row = getSelectedRow();
        if (row < 0 || row >= logs.size()) {
            return null;
        }
        return logs.get(row);
    }

    private void notifyIfChanged() {
        int row = getSelectedRow();
        if (row != lastSelectedRow) {
            lastSelectedRow = row;
            if (onSelectionChange != null) {
                onSelectionChange.run();
            }
        }
    }

    private static String oneLine(String text) {
        return text == null ? "" : text.replaceAll("\\s*\\r?\\n\\s*", " ");
    }

    private static String formatDate(String timestamp) {
        if (timestamp == null) {
            return "";
        }
        return timestamp.length() >= 16
            ? timestamp.substring(5, 16)
            : timestamp;
    }
}
