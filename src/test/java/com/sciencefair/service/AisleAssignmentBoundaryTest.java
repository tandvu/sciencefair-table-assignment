package com.sciencefair.service;

import com.sciencefair.model.ScienceProject;
import com.sciencefair.model.SlotAssignment;
import com.sciencefair.model.TableSlot;
import com.sciencefair.util.HallLayoutUtil;
import com.sciencefair.util.ScienceFairCsvUtil;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AisleAssignmentBoundaryTest {

    @Test
    void pivotFourCrossingAisleContinuesWithP157OnRowFive() throws Exception {
        List<TableSlot> slots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1_test2.csv");
        List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
        HallLayoutUtil layout = new HallLayoutUtil(4);

        List<SlotAssignment> assignments = new ScienceFairAssignmentService()
                .assignProjectsToSlots(projects, slots, layout);

        Optional<SlotAssignment> row4AisleSlot = assignments.stream()
                .filter(a -> a.getRow() == 4 && a.getTableSlotID() == 1)
                .findFirst();
        assertTrue(row4AisleSlot.isPresent());
        assertEquals(144, row4AisleSlot.get().getProjectID(),
                "Row 4 slot 1 (aisle-facing when row 4 is reversed) should be P144");

        Optional<SlotAssignment> row5Start = assignments.stream()
                .filter(a -> a.getRow() == 5 && a.getTableSlotID() == 1)
                .findFirst();
        assertTrue(row5Start.isPresent());
        assertEquals(157, row5Start.get().getProjectID(),
                "First slot on row 5 after crossing the aisle should be P157");

        Optional<SlotAssignment> lastFilledOnRow4 = assignments.stream()
                .filter(a -> a.getRow() == 4 && !a.isUnassigned() && !a.isReserved())
                .max(Comparator.comparingInt(SlotAssignment::getTableSlotID));
        assertTrue(lastFilledOnRow4.isPresent());
        assertEquals(156, lastFilledOnRow4.get().getProjectID(),
                "Last assigned non-reserved slot on row 4 (slot 13) should be P156 before row 5");
    }
}
