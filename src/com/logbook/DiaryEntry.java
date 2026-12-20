package com.logbook;

import java.time.LocalDateTime;

/**
 * Represents one developer diary entry.
 */
public class DiaryEntry {
    private final int logId;
    private final LocalDateTime date;
    private final String content;

    public DiaryEntry(int logId, LocalDateTime date, String content) {
        this.logId = logId;
        this.date = date;
        this.content = content;
    }

    public int getLogId() {
        return logId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getContent() {
        return content;
    }
}
