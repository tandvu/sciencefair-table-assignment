package com.sciencefair.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Helpers for portrait print HTML: splitting rows across pages and scaling per quadrant.
 */
public final class PrintLayoutUtil {

    /** Approximate printable width (~7in at 96dpi). */
    public static final double PRINT_TARGET_WIDTH_PX = 672;
    public static final double LABEL_WIDTH_PX = 70;
    /** 2×48px slots + gap, padding, border, margin (matches print CSS). */
    public static final double TABLE_BLOCK_WIDTH_PX = 108;
    /** Slight shrink so scaled rows stay inside portrait margins. */
    public static final double PRINT_SCALE_FUDGE = 0.96;

    public static final class PrintLayoutMetrics {
        public final double scale;
        public final double contentWidthPx;
        public final double layoutWidthPx;
        public final int maxTablesInQuadrant;

        public PrintLayoutMetrics(double scale, double contentWidthPx, double layoutWidthPx, int maxTablesInQuadrant) {
            this.scale = scale;
            this.contentWidthPx = contentWidthPx;
            this.layoutWidthPx = layoutWidthPx;
            this.maxTablesInQuadrant = maxTablesInQuadrant;
        }
    }

    private PrintLayoutUtil() {
    }

    public static final class RowHalves {
        public final List<Integer> upper;
        public final List<Integer> lower;

        public RowHalves(List<Integer> upper, List<Integer> lower) {
            this.upper = Collections.unmodifiableList(new ArrayList<>(upper));
            this.lower = Collections.unmodifiableList(new ArrayList<>(lower));
        }
    }

    public static RowHalves splitRowsHalf(List<Integer> rows) {
        if (rows == null || rows.isEmpty()) {
            return new RowHalves(List.of(), List.of());
        }
        int mid = (rows.size() + 1) / 2;
        return new RowHalves(
                new ArrayList<>(rows.subList(0, mid)),
                new ArrayList<>(rows.subList(mid, rows.size())));
    }

    public static int maxTablesInRows(List<Integer> rows, Map<Integer, Integer> rowTableCounts) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        return rows.stream()
                .mapToInt(r -> rowTableCounts.getOrDefault(r, 0))
                .max()
                .orElse(1);
    }

    public static double estimateContentWidthPx(int maxTablesInRow) {
        if (maxTablesInRow <= 0) {
            return LABEL_WIDTH_PX;
        }
        return LABEL_WIDTH_PX + maxTablesInRow * TABLE_BLOCK_WIDTH_PX;
    }

    public static PrintLayoutMetrics layoutMetricsForRows(
            List<Integer> rows,
            Map<Integer, Integer> rowTableCounts,
            double targetWidthPx) {
        int maxTables = maxTablesInRows(rows, rowTableCounts);
        if (maxTables <= 0) {
            return new PrintLayoutMetrics(1.0, LABEL_WIDTH_PX, LABEL_WIDTH_PX, 0);
        }
        double contentWidth = estimateContentWidthPx(maxTables);
        double scale = Math.min(1.0, targetWidthPx / contentWidth) * PRINT_SCALE_FUDGE;
        double layoutWidth = contentWidth * scale;
        return new PrintLayoutMetrics(scale, contentWidth, layoutWidth, maxTables);
    }

    public static double printScaleForRows(
            List<Integer> rows,
            Map<Integer, Integer> rowTableCounts,
            double targetWidthPx) {
        return layoutMetricsForRows(rows, rowTableCounts, targetWidthPx).scale;
    }

    public static String formatRowRange(List<Integer> rows) {
        if (rows == null || rows.isEmpty()) {
            return "—";
        }
        if (rows.size() == 1) {
            return String.valueOf(rows.get(0));
        }
        return rows.get(0) + "–" + rows.get(rows.size() - 1);
    }
}