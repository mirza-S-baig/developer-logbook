package com.logbook.ui;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.PropertyTheme;
import com.googlecode.lanterna.graphics.Theme;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Matte-black Lanterna theme with white text and blue selection accents.
 */
final class LogbookTheme {

    static final TextColor BLUE_LIGHT = new TextColor.RGB(96, 165, 250);
    static final TextColor BLUE_DIM = new TextColor.RGB(37, 99, 235);
    static final TextColor MUTED = TextColor.ANSI.WHITE;
    static final TextColor WHITE = TextColor.ANSI.WHITE;
    static final TextColor BLACK = TextColor.ANSI.BLACK;

    private LogbookTheme() {
    }

    static Theme create() {
        Properties props = new Properties();
        try (InputStream in =
                 LogbookTheme.class.getResourceAsStream(
                     "/default-theme.properties")) {
            if (in != null) {
                props.load(new InputStreamReader(
                    in, StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {
            // Fall back to the explicit properties set below.
        }

        // Base palette: white on matte black, blue selection.
        set(props, "foreground", "white");
        set(props, "background", "black");
        set(props, "sgr", "");
        setStyle(props, "", "SELECTED", "#4DA3FF", "#000080", "bold");
        setStyle(props, "", "PRELIGHT", "#4DA3FF", "#000080", "bold");
        setStyle(props, "", "ACTIVE", "#4DA3FF", "#000080", "bold");
        setStyle(props, "", "INSENSITIVE", "white", "black", "");

        // No window shadow or heavy decorations.
        set(props, "postrenderer", "");
        set(props, "windowdecoration", "");
        setStyle(props,
            "com.googlecode.lanterna.gui2.GUIBackdrop",
            "", "black", "black", "");

        // Panels and windows stay completely black.
        setStyle(props, "com.googlecode.lanterna.gui2.Panel",
            "", "white", "black", "");
        setStyle(props, "com.googlecode.lanterna.gui2.BasicWindow",
            "", "white", "black", "");
        setStyle(props, "com.googlecode.lanterna.gui2.AbstractWindow",
            "", "white", "black", "");

        // Thin blue dividers.
        setStyle(props, "com.googlecode.lanterna.gui2.Separator",
            "", "#2563EB", "black", "");

        // Box borders: subtle blue outline, bright blue label when focused.
        String border = "com.googlecode.lanterna.gui2.AbstractBorder";
        setStyle(props, border, "", "#2563EB", "black", "");
        setStyle(props, border, "SELECTED", "#4DA3FF", "#000080", "bold");
        setStyle(props, border, "PRELIGHT", "#4DA3FF", "#000080", "bold");
        setStyle(props, border, "ACTIVE", "#4DA3FF", "#000080", "bold");
        setStyle(props, border, "INSENSITIVE", "white", "black", "");

        // Flat buttons: white normally, blue when focused.
        String button = "com.googlecode.lanterna.gui2.Button";
        set(props, button + ".renderer",
            "com.googlecode.lanterna.gui2.Button$FlatButtonRenderer");
        setStyle(props, button, "", "white", "black", "");
        setStyle(props, button, "SELECTED", "#4DA3FF", "#000080", "bold");
        setStyle(props, button, "PRELIGHT", "#4DA3FF", "#000080", "bold");
        setStyle(props, button, "ACTIVE", "#4DA3FF", "#000080", "bold");
        setStyle(props, button, "INSENSITIVE", "white", "black", "");

        // Text input boxes: black canvas, white characters.
        String textBox = "com.googlecode.lanterna.gui2.TextBox";
        setStyle(props, textBox, "", "white", "black", "");
        setStyle(props, textBox, "SELECTED", "#4DA3FF", "#000080", "bold");
        setStyle(props, textBox, "PRELIGHT", "#4DA3FF", "#000080", "bold");
        setStyle(props, textBox, "ACTIVE", "#4DA3FF", "#000080", "bold");
        setStyle(props, textBox, "INSENSITIVE", "white", "black", "");

        // Log list tables: white header and blue selected row.
        String table = "com.googlecode.lanterna.gui2.table.Table";
        setStyle(props, table, "", "white", "black", "");
        setStyle(props, table, "SELECTED", "#4DA3FF", "#000080", "bold");
        setStyle(props, table, "PRELIGHT", "#4DA3FF", "#000080", "bold");
        setStyle(props, table, "ACTIVE", "#4DA3FF", "#000080", "bold");
        setStyle(props, table, "INSENSITIVE", "white", "black", "");
        setStyle(props, table, "HEADER", "white", "black", "bold");

        return new PropertyTheme(props);
    }

    private static void set(Properties props, String key, String value) {
        props.setProperty(key, value);
    }

    private static void setStyle(Properties props, String definition,
                                 String style, String fg, String bg,
                                 String sgr) {
        String prefix = definition.isEmpty()
            ? "" : definition + ".";
        String suffix = style.isEmpty() ? "" : "[" + style + "]";
        set(props, prefix + "foreground" + suffix, fg);
        set(props, prefix + "background" + suffix, bg);
        set(props, prefix + "sgr" + suffix, sgr);
    }
}
