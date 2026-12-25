package com.logbook.ui;

import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.LayoutData;
import com.googlecode.lanterna.gui2.LayoutManager;
import java.util.List;

/** Small, deterministic Lanterna layout managers for the logbook screens. */
final class Layouts {

    private Layouts() {
    }

    /** Per-component size specification for {@link ColumnLayout}. */
    static class Row implements LayoutData {
        final int height;      // > 0 = fixed rows, < 0 = share leftover space
        final boolean fillWidth;

        Row(int height, boolean fillWidth) {
            this.height = height;
            this.fillWidth = fillWidth;
        }

        static Row fixed(int height) {
            return new Row(height, true);
        }

        static Row fill() {
            return new Row(-1, true);
        }

        static Row compact(int height) {
            return new Row(height, false);
        }
    }

    /** Vertical column of bordered boxes / action rows, centred horizontally. */
    static class ColumnLayout implements LayoutManager {
        private final int sideMargin;
        private final int topMargin;
        private final int bottomMargin;
        private final int gap;
        private final int maxWidth;

        ColumnLayout(int sideMargin, int topMargin, int bottomMargin,
                     int gap, int maxWidth) {
            this.sideMargin = sideMargin;
            this.topMargin = topMargin;
            this.bottomMargin = bottomMargin;
            this.gap = gap;
            this.maxWidth = maxWidth;
        }

        @Override
        public TerminalSize getPreferredSize(List<Component> components) {
            int height = topMargin + bottomMargin +
                Math.max(0, components.size() - 1) * gap;
            for (Component c : components) {
                Row row = (Row) c.getLayoutData();
                height += row != null && row.height > 0
                    ? row.height
                    : c.getPreferredSize().getRows();
            }
            return new TerminalSize(Math.min(maxWidth, 76), height);
        }

        @Override
        public boolean hasChanged() {
            return false;
        }

        @Override
        public void doLayout(TerminalSize size, List<Component> components) {
            int columns = size.getColumns();
            int rows = size.getRows();
            int formWidth = Math.max(8,
                Math.min(columns - 2 * sideMargin, maxWidth));
            int formX = Math.max(0, (columns - formWidth) / 2);

            int fixed = topMargin + bottomMargin +
                Math.max(0, components.size() - 1) * gap;
            int flexible = 0;
            for (Component c : components) {
                Row row = (Row) c.getLayoutData();
                if (row != null && row.height < 0) {
                    flexible++;
                } else {
                    fixed += row != null ? row.height
                        : c.getPreferredSize().getRows();
                }
            }
            int flexHeight = flexible > 0
                ? Math.max(1, (rows - fixed) / flexible)
                : 0;

            int y = topMargin;
            for (int i = 0; i < components.size(); i++) {
                Component c = components.get(i);
                Row row = (Row) c.getLayoutData();
                int height = row != null
                    ? (row.height < 0 ? flexHeight : row.height)
                    : c.getPreferredSize().getRows();
                height = Math.max(1,
                    Math.min(height, Math.max(1, rows - y - bottomMargin)));
                if (row != null && row.height < 0 &&
                    i == components.size() - 1) {
                    height = Math.max(1, rows - y - bottomMargin);
                }

                int width = row != null && row.fillWidth
                    ? formWidth
                    : Math.min(c.getPreferredSize().getColumns(),
                               formWidth);
                width = Math.max(1, width);
                int x = row != null && row.fillWidth
                    ? formX
                    : Math.max(0, (columns - width) / 2);

                c.setSize(new TerminalSize(width, height));
                c.setPosition(new TerminalPosition(x, y));
                y += height + gap;
            }
        }
    }

    /** Centers a block of components vertically and horizontally. */
    static class CenteredLayout implements LayoutManager {
        private final int gap;
        private final int verticalBias;

        CenteredLayout(int gap, int verticalBias) {
            this.gap = gap;
            this.verticalBias = verticalBias;
        }

        @Override
        public TerminalSize getPreferredSize(List<Component> components) {
            int height = Math.max(0, components.size() - 1) * gap;
            int width = 1;
            for (Component c : components) {
                TerminalSize s = c.getPreferredSize();
                height += s.getRows();
                width = Math.max(width, s.getColumns());
            }
            return new TerminalSize(width, height);
        }

        @Override
        public boolean hasChanged() {
            return false;
        }

        @Override
        public void doLayout(TerminalSize size, List<Component> components) {
            int columns = size.getColumns();
            int rows = size.getRows();
            int totalHeight = getPreferredSize(components).getRows();
            int y = Math.max(0,
                rows / 2 + verticalBias - totalHeight / 2);
            for (Component c : components) {
                TerminalSize preferred = c.getPreferredSize();
                int width = Math.min(preferred.getColumns(), columns);
                TerminalSize target = new TerminalSize(
                    Math.max(1, width), Math.max(1, preferred.getRows()));
                c.setSize(target);
                c.setPosition(new TerminalPosition(
                    Math.max(0, (columns - target.getColumns()) / 2), y));
                y += target.getRows() + gap;
            }
        }
    }

    /** Home layout: large app title, divider, choices, and keyboard hint. */
    static class HomeLayout implements LayoutManager {
        @Override
        public TerminalSize getPreferredSize(List<Component> components) {
            return new TerminalSize(40, 20);
        }

        @Override
        public boolean hasChanged() {
            return false;
        }

        @Override
        public void doLayout(TerminalSize size, List<Component> components) {
            if (components.size() < 4) {
                return;
            }
            int columns = size.getColumns();
            int rows = size.getRows();

            Component title = components.get(0);
            TerminalSize titleSize = title.getPreferredSize();
            int titleHeight = rows >= 18 ? titleSize.getRows()
                : rows >= 14 ? 4 : 2;
            titleHeight = Math.min(titleHeight, Math.max(1, rows - 8));
            int titleRow = Math.max(1, rows / 8);
            title.setSize(new TerminalSize(columns, titleHeight));
            title.setPosition(new TerminalPosition(0, titleRow));

            Component divider = components.get(1);
            int dividerWidth = Math.max(8,
                Math.min(columns - 8, 44));
            int dividerRow = Math.min(rows - 3, titleRow + titleHeight + 1);
            divider.setSize(new TerminalSize(dividerWidth, 1));
            divider.setPosition(new TerminalPosition(
                Math.max(0, (columns - dividerWidth) / 2), dividerRow));

            Component menu = components.get(2);
            TerminalSize menuSize = menu.getPreferredSize();
            int menuRow = Math.min(dividerRow + 2,
                Math.max(dividerRow + 1, rows - menuSize.getRows() - 1));
            menu.setSize(menuSize);
            menu.setPosition(new TerminalPosition(
                Math.max(0, (columns - menuSize.getColumns()) / 2),
                menuRow));

            Component footer = components.get(3);
            int footerWidth = Math.min(
                footer.getPreferredSize().getColumns(), columns);
            footer.setSize(new TerminalSize(Math.max(1, footerWidth), 1));
            footer.setPosition(new TerminalPosition(
                Math.max(0, (columns - footerWidth) / 2),
                Math.max(0, rows - 1)));
        }
    }

    /** Two panes side by side on wide terminals, stacked on narrow ones. */
    static class SplitLayout implements LayoutManager {
        private final double leftRatio;
        private final int minWideColumns;
        private final int gap;

        SplitLayout(double leftRatio, int minWideColumns, int gap) {
            this.leftRatio = leftRatio;
            this.minWideColumns = minWideColumns;
            this.gap = gap;
        }

        @Override
        public TerminalSize getPreferredSize(List<Component> components) {
            return new TerminalSize(minWideColumns, 16);
        }

        @Override
        public boolean hasChanged() {
            return false;
        }

        @Override
        public void doLayout(TerminalSize size, List<Component> components) {
            if (components.size() < 2) {
                return;
            }
            int columns = size.getColumns();
            int rows = size.getRows();
            Component first = components.get(0);
            Component second = components.get(1);
            if (columns >= minWideColumns) {
                int leftWidth = Math.max(12,
                    (int) ((columns - gap) * leftRatio));
                int rightWidth = Math.max(12, columns - gap - leftWidth);
                first.setSize(new TerminalSize(leftWidth, rows));
                first.setPosition(TerminalPosition.TOP_LEFT_CORNER);
                second.setSize(new TerminalSize(rightWidth, rows));
                second.setPosition(new TerminalPosition(
                    leftWidth + gap, 0));
            } else {
                int topHeight = Math.max(3, (rows - gap) / 3);
                int bottomHeight = Math.max(1, rows - gap - topHeight);
                first.setSize(new TerminalSize(columns, topHeight));
                first.setPosition(TerminalPosition.TOP_LEFT_CORNER);
                second.setSize(new TerminalSize(columns, bottomHeight));
                second.setPosition(new TerminalPosition(0,
                    topHeight + gap));
            }
        }
    }
}
