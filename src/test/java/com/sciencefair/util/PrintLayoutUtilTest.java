package com.sciencefair.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PrintLayoutUtilTest {

    @Test
    void splitRowsHalfSplitsThreeRowsTwoPlusOne() {
        PrintLayoutUtil.RowHalves halves = PrintLayoutUtil.splitRowsHalf(Arrays.asList(1, 2, 3));
        assertEquals(Arrays.asList(1, 2), halves.upper);
        assertEquals(List.of(3), halves.lower);
    }

    @Test
    void splitRowsHalfSplitsFourRowsEvenly() {
        PrintLayoutUtil.RowHalves halves = PrintLayoutUtil.splitRowsHalf(Arrays.asList(1, 2, 3, 4));
        assertEquals(Arrays.asList(1, 2), halves.upper);
        assertEquals(Arrays.asList(3, 4), halves.lower);
    }

    @Test
    void splitRowsHalfSingleRowGoesToUpperOnly() {
        PrintLayoutUtil.RowHalves halves = PrintLayoutUtil.splitRowsHalf(List.of(1));
        assertEquals(List.of(1), halves.upper);
        assertTrue(halves.lower.isEmpty());
    }

    @Test
    void splitRowsHalfUsesCeilingHalfForUpperSection() {
        List<Integer> seventeen = IntStream.rangeClosed(1, 17).boxed().toList();
        PrintLayoutUtil.RowHalves halves = PrintLayoutUtil.splitRowsHalf(seventeen);
        assertEquals(9, halves.upper.size());
        assertEquals(8, halves.lower.size());
        assertEquals(1, halves.upper.get(0));
        assertEquals(9, halves.upper.get(8));
        assertEquals(10, halves.lower.get(0));
        assertEquals(17, halves.lower.get(7));
        assertEquals("1–9", PrintLayoutUtil.formatRowRange(halves.upper));
        assertEquals("10–17", PrintLayoutUtil.formatRowRange(halves.lower));
    }

    @Test
    void printScaleShrinksWhenMoreTablesInRow() {
        Map<Integer, Integer> counts = new HashMap<>();
        counts.put(1, 5);
        PrintLayoutUtil.PrintLayoutMetrics narrow = PrintLayoutUtil.layoutMetricsForRows(List.of(1), counts, 672);
        counts.put(2, 12);
        PrintLayoutUtil.PrintLayoutMetrics wide = PrintLayoutUtil.layoutMetricsForRows(List.of(2), counts, 672);
        assertTrue(wide.scale < narrow.scale);
        assertTrue(narrow.layoutWidthPx <= 672 + 1);
        assertTrue(wide.layoutWidthPx <= 672 + 1);
        assertTrue(narrow.scale <= 1.0);
        assertTrue(wide.scale < 1.0);
    }
}