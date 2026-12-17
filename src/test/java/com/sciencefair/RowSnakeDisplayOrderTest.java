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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RowSnakeDisplayOrderTest {

    private static final Pattern PROJECT_IN_ROW = Pattern.compile("<strong>P(\\d+)</strong>");

    @TempDir
    Path tempDir;

    @Test
    void row2NormalViewShowsSnakeOrderAlongRow() throws Exception {
        List<TableSlot> slots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1_test2.csv");
        List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
        HallLayoutUtil layout = HallLayoutUtil.disabled();
        List<SlotAssignment> assignments = new ScienceFairAssignmentService()
                .assignProjectsToSlots(projects, slots, layout);

        Path htmlPath = tempDir.resolve(OutputFiles.NORMAL_VIEW_HTML);
        ScienceFairTableAssignmentApp.generateHtmlLayout(
                assignments, htmlPath.toString(), null, true, null, layout);

        String html = Files.readString(htmlPath);
        List<Integer> row2Projects = projectIdsForRow(html, 2);
        List<SlotAssignment> row2 = assignments.stream()
                .filter(a -> a.getRow() == 2)
                .sorted(Comparator.comparingInt(SlotAssignment::getTableSlotID))
                .collect(Collectors.toList());

        assertFalse(row2Projects.isEmpty());
        assertNotEquals(row2Projects.get(0), projectIdAtSlot(row2, 1),
                "Reversed row 2 must not start with wall-end project (Earl bug: P114 first)");
        assertEquals(expectedSnakeDisplayProjectIds(row2, true), row2Projects);
    }

    @Test
    void row2WithAisleLayoutAlsoShowsSnakeOrder() throws Exception {
        List<TableSlot> slots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1_test2.csv");
        List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
        HallLayoutUtil layout = new HallLayoutUtil(3);
        List<SlotAssignment> assignments = new ScienceFairAssignmentService()
                .assignProjectsToSlots(projects, slots, layout);

        Path htmlPath = tempDir.resolve(OutputFiles.NORMAL_VIEW_HTML);
        ScienceFairTableAssignmentApp.generateHtmlLayout(
                assignments, htmlPath.toString(), null, true, null, layout);

        String html = Files.readString(htmlPath);
        List<Integer> row2Projects = projectIdsForRow(html, 2);
        List<SlotAssignment> row2 = assignments.stream()
                .filter(a -> a.getRow() == 2)
                .sorted(Comparator.comparingInt(SlotAssignment::getTableSlotID))
                .collect(Collectors.toList());
        var allRows = assignments.stream().map(SlotAssignment::getRow).collect(Collectors.toSet());
        boolean reverseRow = layout.buildRowReverseMap(allRows).get(2);

        assertFalse(row2Projects.isEmpty());
        assertEquals(expectedSnakeDisplayProjectIds(row2, reverseRow), row2Projects);
    }

    private static Integer projectIdAtSlot(List<SlotAssignment> rowAssignments, int slotId) {
        return rowAssignments.stream()
                .filter(a -> a.getTableSlotID() == slotId)
                .findFirst()
                .map(SlotAssignment::getProjectID)
                .orElse(null);
    }

    /** Mirrors renderSingleRow DOM project order for tests. */
    static List<Integer> expectedSnakeDisplayProjectIds(List<SlotAssignment> rowAssignments, boolean reverseRow) {
        List<SlotAssignment> sorted = new ArrayList<>(rowAssignments);
        sorted.sort(Comparator.comparingInt(SlotAssignment::getTableSlotID));
        int tableCount = sorted.size() / 2;
        List<Integer> ids = new ArrayList<>();
        for (int position = 0; position < tableCount; position++) {
            int tableIndex = reverseRow ? tableCount - 1 - position : position;
            int i = tableIndex * 2;
            SlotAssignment a1 = sorted.get(i);
            SlotAssignment a2 = sorted.get(i + 1);
            if (reverseRow) {
                addProjectId(ids, a2);
                addProjectId(ids, a1);
            } else {
                addProjectId(ids, a1);
                addProjectId(ids, a2);
            }
        }
        return ids;
    }

    private static void addProjectId(List<Integer> ids, SlotAssignment a) {
        if (a != null && !a.isUnassigned() && a.getProjectID() != null) {
            ids.add(a.getProjectID());
        }
    }

    private static List<Integer> projectIdsForRow(String html, int rowNumber) {
        String marker = "Row " + rowNumber + "</div>";
        int start = html.indexOf(marker);
        assertTrue(start >= 0, "Row " + rowNumber + " not found in HTML");
        int nextRow = html.indexOf("<div class='row-label'>Row ", start + marker.length());
        String segment = nextRow > 0 ? html.substring(start, nextRow) : html.substring(start);

        List<Integer> ids = new ArrayList<>();
        Matcher m = PROJECT_IN_ROW.matcher(segment);
        while (m.find()) {
            ids.add(Integer.parseInt(m.group(1)));
        }
        return ids;
    }
}