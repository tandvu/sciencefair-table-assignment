package com.sciencefair;

import com.sciencefair.model.ScienceProject;
import com.sciencefair.model.SlotAssignment;
import com.sciencefair.model.TableSlot;
import com.sciencefair.service.ScienceFairAssignmentService;
import com.sciencefair.util.HallLayoutUtil;
import com.sciencefair.util.OutputFiles;
import com.sciencefair.util.ScienceFairCsvUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PrintHtmlGenerationTest {

    @TempDir
    Path tempDir;

    @Test
    void generateHtmlAlsoWritesFourPagePrintFileForAisleLayout() throws Exception {
        List<TableSlot> slots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1_test2.csv");
        List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
        HallLayoutUtil layout = new HallLayoutUtil(3);
        List<SlotAssignment> assignments = new ScienceFairAssignmentService()
                .assignProjectsToSlots(projects, slots, layout);

        Path htmlPath = tempDir.resolve(OutputFiles.NORMAL_VIEW_HTML);
        ScienceFairTableAssignmentApp.generateHtmlLayout(
                assignments, htmlPath.toString(), null, true, null, layout);

        Path printPath = tempDir.resolve(OutputFiles.PRINTER_FRIENDLY_HTML);
        assertTrue(Files.exists(printPath), OutputFiles.PRINTER_FRIENDLY_HTML + " should exist");
        String normalContent = Files.readString(htmlPath);
        assertTrue(normalContent.contains("Printer-friendly"), "normal view should link to printer-friendly layout");
        assertTrue(normalContent.contains(OutputFiles.PRINTER_FRIENDLY_HTML), normalContent);

        String content = Files.readString(printPath);
        assertTrue(content.contains("Normal view"), "printer-friendly should link back to normal view");
        assertTrue(content.contains("window.print()"), "printer-friendly should include Print button");
        assertTrue(content.contains("Left side — upper"), content);
        int leftLowerIdx = content.indexOf("Left side — lower");
        assertTrue(leftLowerIdx > 0, "expected left lower section");
        String leftUpperSection = content.substring(content.indexOf("Left side — upper"), leftLowerIdx);
        assertTrue(leftUpperSection.contains("Row 1"),
                "left upper print quadrant should render row 1 tables, not an empty shell");
        assertTrue(content.contains("print-scale-wrap") && content.contains("zoom: "),
                "print quadrants should be scaled with zoom so the layout box shrinks too");
        assertFalse(content.contains("transform: scale("),
                "transform-based scaling leaves an unscaled layout box that clips the aisle-side tables");
        assertTrue(content.contains("fitPrintQuadrants"), "print layout should fit quadrants to measured width");
        assertTrue(content.contains("Left side — upper") && content.contains("Right side —"),
                "full section headings should appear in print HTML");
        assertTrue(content.contains("Right side — lower"), content);
        assertTrue(content.contains("print-page"), content);
        long pageCount = content.lines().filter(l -> l.contains("class='print-page'")).count();
        assertEquals(4, pageCount);
    }

    @Test
    void printerFriendlyLayoutAppliesRowGroupingMargins() throws Exception {
        List<TableSlot> slots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1_test2.csv");
        List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
        HallLayoutUtil layout = HallLayoutUtil.disabled();
        List<SlotAssignment> assignments = new ScienceFairAssignmentService()
                .assignProjectsToSlots(projects, slots, layout);

        Map<Integer, Integer> groupIndex = new HashMap<>();
        groupIndex.put(1, 0);
        groupIndex.put(2, 0);
        groupIndex.put(3, 1);
        groupIndex.put(4, 1);
        groupIndex.put(5, 2);
        groupIndex.put(6, 2);

        Path htmlPath = tempDir.resolve(OutputFiles.NORMAL_VIEW_HTML);
        ScienceFairTableAssignmentApp.generateHtmlLayout(
                assignments, htmlPath.toString(), null, false, null, layout, groupIndex);

        String printContent = Files.readString(tempDir.resolve(OutputFiles.PRINTER_FRIENDLY_HTML));
        assertTrue(printContent.contains("margin-top: 48px"),
                "Printer-friendly HTML should use large gap between row groups");
        assertTrue(printContent.contains("margin-top: 2px"),
                "Printer-friendly HTML should use tight gap within a row group");
    }
}