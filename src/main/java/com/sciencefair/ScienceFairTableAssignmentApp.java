package com.sciencefair;

import com.sciencefair.gui.ScienceFairAssignmentGui;
import com.sciencefair.model.ScienceProject;
import com.sciencefair.model.SlotAssignment;
import com.sciencefair.model.TableSlot;
import com.sciencefair.service.ScienceFairAssignmentService;
import com.sciencefair.util.HallLayoutUtil;
import com.sciencefair.util.OutputFiles;
import com.sciencefair.util.PrintLayoutUtil;
import com.sciencefair.util.ScienceFairCsvUtil;

import javax.swing.SwingUtilities;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Main application class for Science Fair Table Assignment
 * Updated to work with specific CSV format requirements
 */
public class ScienceFairTableAssignmentApp {
    /**
     * Generates an HTML layout from a CSV file (for GUI use)
     */
    public static void generateHtmlLayoutFromCsv(String csvFile, String htmlFile) throws Exception {
        generateHtmlLayoutFromCsv(csvFile, htmlFile, HallLayoutUtil.disabled());
    }

    public static void generateHtmlLayoutFromCsv(String csvFile, String htmlFile, HallLayoutUtil hallLayout) throws Exception {
        List<SlotAssignment> assignments = com.sciencefair.util.ScienceFairCsvUtil.readSlotAssignments(csvFile);
        generateHtmlLayout(assignments, htmlFile, null, true, null, hallLayout);
    }
    
    public static void main(String[] args) {
        // Debug mode
        if (args.length == 1 && args[0].equals("--debug")) {
            runDebugMode();
            return;
        }
        
        // Check if running in GUI mode (no command line arguments) or CLI mode
        if (args.length == 0) {
            // Launch GUI
            SwingUtilities.invokeLater(() -> {
                System.out.println("Starting Science Fair Table Assignment GUI...");
                new ScienceFairAssignmentGui().setVisible(true);
            });
        } else if (args.length == 3) {
            // Run in command line mode
            String tableSlotsFile = args[0];  // SampleInputCSV1.csv
            String projectsFile = args[1];    // SampleInputCSV2.csv  
            String outputFile = args[2];      // SampleOutputCSV.csv
            
            runCommandLine(tableSlotsFile, projectsFile, outputFile);
        } else {
            printUsage();
        }
    }
    
    private static void runDebugMode() {
        try {
            System.out.println("=== DEBUGGING TABLE SLOTS ===");
            List<TableSlot> tableSlots = ScienceFairCsvUtil.readTableSlots("data/SampleInputCSV1.csv");
            System.out.println("Total slots loaded: " + tableSlots.size());
            
            // Show first few and last few slots
            System.out.println("\nFirst 5 slots:");
            for (int i = 0; i < Math.min(5, tableSlots.size()); i++) {
                TableSlot slot = tableSlots.get(i);
                System.out.println(String.format("Row=%d, SlotID=%d, Reserved=%s", 
                    slot.getRow(), slot.getTableSlotID(), slot.isReserved()));
            }
            
            System.out.println("\nLast 5 slots:");
            for (int i = Math.max(0, tableSlots.size() - 5); i < tableSlots.size(); i++) {
                TableSlot slot = tableSlots.get(i);
                System.out.println(String.format("Row=%d, SlotID=%d, Reserved=%s", 
                    slot.getRow(), slot.getTableSlotID(), slot.isReserved()));
            }
            
            long availableSlots = tableSlots.stream().filter(slot -> !slot.isReserved()).count();
            System.out.println("\nAvailable slots: " + availableSlots);
            System.out.println("Reserved slots: " + (tableSlots.size() - availableSlots));
            
            System.out.println("\n=== DEBUGGING PROJECTS ===");
            List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects("data/SampleInputCSV2.csv");
            System.out.println("Total projects loaded: " + projects.size());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void runCommandLine(String tableSlotsFile, String projectsFile, String outputFile) {
        runCommandLine(tableSlotsFile, projectsFile, outputFile, HallLayoutUtil.disabled());
    }

    public static void runCommandLine(String tableSlotsFile, String projectsFile, String outputFile, HallLayoutUtil hallLayout) {
        try {
            System.out.println("Science Fair Table Assignment - Command Line Mode");
            System.out.println("=".repeat(50));
            
            // Validate input files
            if (!new File(tableSlotsFile).exists()) {
                System.err.println("Error: Table slots file does not exist: " + tableSlotsFile);
                System.exit(1);
            }
            
            if (!new File(projectsFile).exists()) {
                System.err.println("Error: Projects file does not exist: " + projectsFile);
                System.exit(1);
            }
            
            // Load data
            System.out.println("Loading table slots from: " + tableSlotsFile);
            List<TableSlot> tableSlots = ScienceFairCsvUtil.readTableSlots(tableSlotsFile);
            System.out.println("Loaded " + tableSlots.size() + " table slots");
            
            System.out.println("Loading projects from: " + projectsFile);
            List<ScienceProject> projects = ScienceFairCsvUtil.readScienceProjects(projectsFile);
            System.out.println("Loaded " + projects.size() + " projects");
            
            // Run assignment
            System.out.println("Running assignment algorithm...");
            ScienceFairAssignmentService assignmentService = new ScienceFairAssignmentService();
            List<SlotAssignment> assignments = assignmentService.assignProjectsToSlots(projects, tableSlots, hallLayout);
            
            // Save results
            System.out.println("Saving results to: " + outputFile);
            ScienceFairCsvUtil.writeSlotAssignments(assignments, outputFile);
            
            String htmlOutFile = OutputFiles.normalViewBesideCsv(outputFile);
            System.out.println("Generating normal view HTML: " + htmlOutFile);
            generateHtmlLayout(assignments, htmlOutFile, null, true, null, hallLayout);
            System.out.println("Generating printer-friendly HTML: " + OutputFiles.printerFriendlySibling(htmlOutFile));
            
            // Print summary
            System.out.println("\n" + assignmentService.generateAssignmentSummary(assignments, projects, tableSlots));
            
            System.out.println("Assignment completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void printUsage() {
        System.out.println("Science Fair Table Assignment Tool");
        System.out.println("=".repeat(35));
        System.out.println();
        System.out.println("Usage:");
        System.out.println("  GUI Mode:");
        System.out.println("    java -jar science-fair-table-assignment.jar");
        System.out.println();
        System.out.println("  Command Line Mode:");
        System.out.println("    java -jar science-fair-table-assignment.jar <table_slots.csv> <projects.csv> <output.csv>");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("    java -jar science-fair-table-assignment.jar SampleInputCSV1.csv SampleInputCSV2.csv SampleOutputCSV.csv");
        System.out.println();
        System.out.println("CSV File Formats:");
        System.out.println("  Table Slots CSV (Input 1): Row,rowNumSlots,tableSlotID,isReserved");
        System.out.println("  Projects CSV (Input 2): projectID,isTeam,isFirstInCat,Category");
        System.out.println("  Output CSV: Row,tableSlotID,isUnassigned,projectID,isTeam,Category");
    }
    
    /**
     * Generates an HTML layout file showing table assignments in a visual table format
     */
    private static void generateHtmlLayout(List<SlotAssignment> assignments, String outputFile) {
        generateHtmlLayout(assignments, outputFile, null, true, null, HallLayoutUtil.disabled());
    }

    /**
     * Overloaded layout generator allowing custom row ordering and optional pair-spacing logic.
     * If rowOrder is provided, rows are rendered in that sequence (rows not found are ignored; extra rows skipped).
     * Pair spacing logic: when enabled, a very small vertical gap is used between even/odd consecutive pairs (2&3,4&5,...)
     */
    public static void generateHtmlLayout(List<SlotAssignment> assignments, String outputFile, List<Integer> rowOrder, boolean applyPairSpacing) {
        generateHtmlLayout(assignments, outputFile, rowOrder, applyPairSpacing, null, HallLayoutUtil.disabled());
    }

    /**
     * Advanced generator supporting explicit per-row margin-top overrides.
     * If rowMarginTop is provided, it takes precedence over pair-spacing logic.
     */
    public static void generateHtmlLayout(List<SlotAssignment> assignments, String outputFile, List<Integer> rowOrder, boolean applyPairSpacing, Map<Integer,Integer> rowMarginTop) {
        generateHtmlLayout(assignments, outputFile, rowOrder, applyPairSpacing, rowMarginTop, HallLayoutUtil.disabled(), null);
    }

    public static void generateHtmlLayout(
            List<SlotAssignment> assignments,
            String outputFile,
            List<Integer> rowOrder,
            boolean applyPairSpacing,
            Map<Integer,Integer> rowMarginTop,
            HallLayoutUtil hallLayout) {
        generateHtmlLayout(assignments, outputFile, rowOrder, applyPairSpacing, rowMarginTop, hallLayout, null);
    }

    public static void generateHtmlLayout(
            List<SlotAssignment> assignments,
            String outputFile,
            List<Integer> rowOrder,
            boolean applyPairSpacing,
            Map<Integer,Integer> rowMarginTop,
            HallLayoutUtil hallLayout,
            Map<Integer, Integer> rowGroupIndex) {
        HallLayoutUtil layout = hallLayout != null ? hallLayout : HallLayoutUtil.disabled();
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile, StandardCharsets.UTF_8))) {
            // Group assignments by row
            Map<Integer, List<SlotAssignment>> assignmentsByRow = assignments.stream()
                .collect(Collectors.groupingBy(
                    SlotAssignment::getRow,
                    TreeMap::new,
                    Collectors.toList()
                ));

            // Derive ordered list of rows
            List<Integer> orderedRows;
            if (rowOrder != null && !rowOrder.isEmpty()) {
                orderedRows = rowOrder.stream().filter(assignmentsByRow::containsKey).collect(Collectors.toList());
            } else {
                orderedRows = layout.getTraversalRowOrder(assignmentsByRow.keySet());
            }

            Map<Integer, Boolean> rowReverseMap = layout.buildRowReverseMap(assignmentsByRow.keySet());
            
            // HTML header with embedded CSS
            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("    <meta charset='UTF-8'>");
            writer.println("    <title>Science Fair Table Assignment — Normal View</title>");
            writer.println("    <style>");
            writer.println("        * { box-sizing: border-box; }");
            writer.println("        body { font-family: 'Segoe UI', system-ui, -apple-system, sans-serif; margin: 0; padding: 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; }");
            writer.println("        .container { max-width: min(3200px, 98vw); margin: 0 auto; background: rgba(255,255,255,0.95); padding: 30px; border-radius: 20px; box-shadow: 0 20px 60px rgba(0,0,0,0.1); backdrop-filter: blur(10px); }");
            writer.println("        h1 { color: #2d3748; text-align: center; margin-bottom: 8px; font-size: 2.5em; font-weight: 300; letter-spacing: -1px; }");
            writer.println("        .view-toolbar { display: flex; justify-content: center; align-items: center; gap: 14px; flex-wrap: wrap; margin: 0 0 28px; }");
            writer.println("        .view-label { margin: 0; color: #64748b; font-size: 0.95em; font-weight: 600; letter-spacing: 0.1em; text-transform: uppercase; }");
            writer.println("        .view-switch-btn { display: inline-block; padding: 10px 22px; background: #475569; color: white !important; text-decoration: none; border-radius: 8px; font-weight: 600; font-size: 14px; letter-spacing: 0.02em; box-shadow: 0 2px 8px rgba(0,0,0,0.12); }");
            writer.println("        .view-switch-btn:hover { background: #334155; }");
            writer.println("        @media print { .view-toolbar { display: none !important; } }");
            writer.println("        .table-container { overflow-x: auto; margin: 30px 0; border-radius: 12px; box-shadow: 0 8px 32px rgba(0,0,0,0.08); width: 100%; }");
            writer.println("        table { border-collapse: separate; border-spacing: 0; width: 100%; font-size: 11px; background: white; border-radius: 12px; overflow: hidden; }");
            writer.println("        .row-label { background: linear-gradient(135deg, #4a5568, #2d3748); color: white; padding: 12px 16px; font-weight: 600; text-align: center; font-size: 12px; text-shadow: 0 1px 2px rgba(0,0,0,0.3); min-width: 60px; flex: 0 0 auto; }");
            writer.println("        .row-wrapper { display: flex; flex-wrap: nowrap; align-items: flex-start; }");
            writer.println("        .row-tables { display: flex; flex-wrap: nowrap; flex: 1 1 auto; align-items: flex-start; min-width: 0; }");
            writer.println("        .slot { border-top: 2px solid transparent !important; border-bottom: 2px solid transparent !important; border-left: none !important; border-right: none !important; box-shadow: inset 0 0 0 2px transparent; padding: 4px 2px; text-align: center; min-width: 60px; font-weight: 500; position: relative; font-size: 9px; border-radius: 4px; }");
            // Table slot borders (not legend samples) - consistent 2px inset border for all categories
            writer.println("        .slot:not(.legend-sample).anim { border-color: #38a169 !important; box-shadow: inset 0 0 0 2px #38a169 !important; }");
            writer.println("        .slot:not(.legend-sample).behv { border-color: #3182ce !important; box-shadow: inset 0 0 0 2px #3182ce !important; }");
            writer.println("        .slot:not(.legend-sample).bioc { border-color: #b7791f !important; box-shadow: inset 0 0 0 2px #b7791f !important; }");
            writer.println("        .slot:not(.legend-sample).biom { border-color: #c05621 !important; box-shadow: inset 0 0 0 2px #c05621 !important; }");
            writer.println("        .slot:not(.legend-sample).chem { border-color: #2c7a7b !important; box-shadow: inset 0 0 0 2px #2c7a7b !important; }");
            writer.println("        .slot:not(.legend-sample).cbio { border-color: #3c366b !important; box-shadow: inset 0 0 0 2px #3c366b !important; }");
            writer.println("        .slot:not(.legend-sample).cell { border-color: #805ad5 !important; box-shadow: inset 0 0 0 2px #805ad5 !important; }");
            writer.println("        .slot:not(.legend-sample).comp { border-color: #2c7a7b !important; box-shadow: inset 0 0 0 2px #2c7a7b !important; }");
            writer.println("        .slot:not(.legend-sample).eaev { border-color: #22c55e !important; box-shadow: inset 0 0 0 2px #22c55e !important; }");
            writer.println("        .slot:not(.legend-sample).eemr { border-color: #9333ea !important; box-shadow: inset 0 0 0 2px #9333ea !important; }");
            writer.println("        .slot:not(.legend-sample).eemt { border-color: #f97316 !important; box-shadow: inset 0 0 0 2px #f97316 !important; }");
            writer.println("        .slot:not(.legend-sample).math { border-color: #ca8a04 !important; box-shadow: inset 0 0 0 2px #ca8a04 !important; }");
            writer.println("        .slot:not(.legend-sample).mcro { border-color: #0ea5e9 !important; box-shadow: inset 0 0 0 2px #0ea5e9 !important; }");
            writer.println("        .slot:not(.legend-sample).phys { border-color: #c026d3 !important; box-shadow: inset 0 0 0 2px #c026d3 !important; }");
            writer.println("        .slot:not(.legend-sample).plnt { border-color: #65a30d !important; box-shadow: inset 0 0 0 2px #65a30d !important; }");
            writer.println("        .slot:not(.legend-sample).prod { border-color: #e11d48 !important; box-shadow: inset 0 0 0 2px #e11d48 !important; }");
                        writer.println("        .slot { border-top: 2px solid transparent !important; border-bottom: 2px solid transparent !important; border-left: none !important; border-right: none !important; box-shadow: inset 0 0 0 2px transparent; padding: 4px 2px; text-align: center; min-width: 60px; min-height: 38px; height: 38px; font-weight: 500; position: relative; font-size: 9px; border-radius: 4px; }");
                        writer.println("        .slot:not(.legend-sample).empty { border-color: #a0aec0 !important; box-shadow: inset 0 0 0 2px #a0aec0 !important; background: linear-gradient(135deg, #f7fafc, #edf2f7); color: #a0aec0; border-left: 4px solid #cbd5e0; min-height: 38px; height: 38px; }");
                        writer.println("        .slot:not(.legend-sample).empty.reserved { background: linear-gradient(135deg, #ffe6e6, #ffd6d6); color: #b80000; border-left: 4px solid #ff6b6b; border-color: #ff6b6b !important; box-shadow: inset 0 0 0 2px #ff6b6b !important; min-height: 38px; height: 38px; }");
            writer.println("        .table-block.non-team-table { background: #e5e7eb !important; }");
            writer.println("        .table-block { display: block; flex: 0 0 auto; margin: 0 3px 4px 0; border: 2px solid #b8b8b8; border-radius: 6px; overflow: hidden; box-shadow: 0 1px 4px rgba(0,0,0,0.1); background: #fffbe6; position: relative; min-height: 70px; padding-left: 4px; padding-right: 4px; }");
            writer.println("        .table-slots { display: flex; gap: 8px; }");
            writer.println("        .table-block.empty-table { background: inherit !important; }");
            writer.println("        .table-block.team-table { background: #fffde3; }");
            writer.println("        .table-header { background: #e5e7eb; padding: 2px 4px; text-align: center; font-size: 8px; font-weight: 600; color: #495057; border-bottom: 1px solid #dee2e6; position: relative; }");
            writer.println("        .team-table .table-header { background: #fffde3 !important; }");
            writer.println("        .empty-table .table-header { background: inherit !important; }");
            // Removed table-level team icon styling (slot-level icons remain via .team::before)
            writer.println("        .table-slots { display: flex; }");
            writer.println("        .empty { background: linear-gradient(135deg, #f7fafc, #edf2f7); color: #a0aec0; border-left: 4px solid #cbd5e0; }");
            writer.println("        .anim { background: linear-gradient(135deg, #dcfce7, #86efac); color: #14532d; border-left: 4px solid #16a34a; }");
            writer.println("        .behv { background: linear-gradient(135deg, #dbeafe, #93c5fd); color: #1e3a8a; border-left: 4px solid #2563eb; }");
            writer.println("        .bioc { background: linear-gradient(135deg, #fef3c7, #fcd34d); color: #92400e; border-left: 4px solid #d97706; }");
            writer.println("        .biom { background: linear-gradient(135deg, #fed7aa, #fb923c); color: #9a3412; border-left: 4px solid #ea580c; }");
            writer.println("        .chem { background: linear-gradient(135deg, #a7f3d0, #34d399); color: #064e3b; border-left: 4px solid #059669; }");
            writer.println("        .cbio { background: linear-gradient(135deg, #fce7f3, #f9a8d4); color: #831843; border-left: 4px solid #be185d; }");
            writer.println("        .cell { background: linear-gradient(135deg, #ede9fe, #c4b5fd); color: #581c87; border-left: 4px solid #7c3aed; }");
            writer.println("        .comp { background: linear-gradient(135deg, #f0f9ff, #7dd3fc); color: #0c4a6e; border-left: 4px solid #0284c7; }");
            writer.println("        .eaev { background: linear-gradient(135deg, #f0fdf4, #bbf7d0); color: #14532d; border-left: 4px solid #22c55e; }");
            writer.println("        .eemr { background: linear-gradient(135deg, #fef7ff, #f3e8ff); color: #581c87; border-left: 4px solid #9333ea; }");
            writer.println("        .eemt { background: linear-gradient(135deg, #fff7ed, #fed7aa); color: #9a3412; border-left: 4px solid #f97316; }");
            writer.println("        .math { background: linear-gradient(135deg, #fefce8, #fde047); color: #713f12; border-left: 4px solid #ca8a04; }");
            writer.println("        .mcro { background: linear-gradient(135deg, #f0f9ff, #bae6fd); color: #0c4a6e; border-left: 4px solid #0ea5e9; }");
            writer.println("        .phys { background: linear-gradient(135deg, #fdf4ff, #f5d0fe); color: #86198f; border-left: 4px solid #c026d3; }");
            writer.println("        .plnt { background: linear-gradient(135deg, #f7fee7, #d9f99d); color: #365314; border-left: 4px solid #65a30d; }");
            writer.println("        .prod { background: linear-gradient(135deg, #fff1f2, #fda4af); color: #881337; border-left: 4px solid #e11d48; }");
            writer.println("        .anim.legend-sample { border: 3px solid #16a34a !important; }");
            writer.println("        .behv.legend-sample { border: 3px solid #2563eb !important; }");
            writer.println("        .bioc.legend-sample { border: 3px solid #d97706 !important; }");
            writer.println("        .biom.legend-sample { border: 3px solid #ea580c !important; }");
            writer.println("        .chem.legend-sample { border: 3px solid #059669 !important; }");
            writer.println("        .cbio.legend-sample { border: 3px solid #be185d !important; }");
            writer.println("        .cell.legend-sample { border: 3px solid #7c3aed !important; }");
            writer.println("        .comp.legend-sample { border: 3px solid #0284c7 !important; }");
            writer.println("        .eaev.legend-sample { border: 3px solid #22c55e !important; }");
            writer.println("        .eemr.legend-sample { border: 3px solid #9333ea !important; }");
            writer.println("        .eemt.legend-sample { border: 3px solid #f97316 !important; }");
            writer.println("        .math.legend-sample { border: 3px solid #ca8a04 !important; }");
            writer.println("        .mcro.legend-sample { border: 3px solid #0ea5e9 !important; }");
            writer.println("        .phys.legend-sample { border: 3px solid #c026d3 !important; }");
            writer.println("        .plnt.legend-sample { border: 3px solid #65a30d !important; }");
            writer.println("        .prod.legend-sample { border: 3px solid #e11d48 !important; }");
            writer.println("        .empty.legend-sample { border: 3px solid #cbd5e0 !important; }");
            writer.println("        .empty.reserved.legend-sample { border: 3px solid #ff6b6b !important; color: #b80000 !important; }");
            writer.println("        .team::before { content: '👥'; position: absolute; top: 1px; right: 2px; font-size: 8px; opacity: 0.7; }");
            writer.println("        .team { box-shadow: inset 0 0 0 2px currentColor; border-radius: 4px; }");
            writer.println("        .legend { margin-top: 24px; padding: 12px 10px; background: linear-gradient(135deg, #f8f9fa, #e9ecef); border-radius: 10px; }");
            writer.println("        .legend h3 { color: #495057; margin-bottom: 10px; font-size: 1em; font-weight: 500; }");
            writer.println("        .legend-table { font-size: 11px; width: 100%; border-collapse: collapse; border-spacing: 0; }");
            writer.println("        .legend-table td { padding: 1px 2px; vertical-align: middle; line-height: 1; }");
            writer.println("        .legend-table td:first-child { padding-right: 2px; }");
            // Legend layout: two vertical columns (first half left, second half right) using flex
            writer.println("        .legend-grid { display: flex; gap: 32px; align-items: flex-start; }");
            writer.println("        .legend-col { flex: 1; display: flex; flex-direction: column; gap: 4px; }");
            writer.println("        .legend-item { display: flex; align-items: center; font-size: 11px; line-height: 1.1; }");
            writer.println("        .legend-item .legend-sample { margin-right: 6px !important; }");
            writer.println("        .legend-item span { line-height: 1.1; }");
            writer.println("        @media (max-width: 700px) { .legend-grid { flex-direction: column; gap: 12px; } .legend-col { width: 100%; } }");
            writer.println("        .legend-sample { width: 32px !important; height: 16px !important; min-height: 16px !important; border-radius: 3px; font-size: 8px; display: flex; align-items: center; justify-content: center; border: 3px solid transparent !important; padding: 0 !important; }");
            writer.println("        .slot.legend-sample { min-width: 32px !important; width: 32px !important; height: 16px !important; min-height: 16px !important; padding: 0 !important; }");
            writer.println("        .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 8px; margin-bottom: 16px; }");
            writer.println("        .stat-card { background: white; padding: 8px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.04); text-align: center; }");
            writer.println("        .stat-number { font-size: 1.2em; font-weight: 700; color: #4a5568; }");
            writer.println("        .stat-label { color: #718096; font-size: 0.8em; margin-top: 2px; }");
            writer.println("        .center-aisle { margin: 20px 0 16px 76px; padding: 14px 0; text-align: center; border-top: 3px dashed #94a3b8; border-bottom: 3px dashed #94a3b8; background: linear-gradient(90deg, rgba(148,163,184,0.05), rgba(148,163,184,0.18), rgba(148,163,184,0.05)); }");
            writer.println("        .center-aisle-vertical { flex: 0 0 56px; display: flex; flex-direction: column; align-items: center; justify-content: center; align-self: stretch; border-left: 3px dashed #94a3b8; border-right: 3px dashed #94a3b8; background: linear-gradient(180deg, rgba(148,163,184,0.05), rgba(148,163,184,0.22), rgba(148,163,184,0.05)); margin: 28px 12px; padding: 20px 6px; border-radius: 8px; }");
            writer.println("        .center-aisle-vertical .center-aisle-label { writing-mode: vertical-rl; text-orientation: mixed; transform: rotate(180deg); white-space: nowrap; }");
            writer.println("        .center-aisle-vertical .center-aisle-note { writing-mode: vertical-rl; text-orientation: mixed; transform: rotate(180deg); margin-top: 0; margin-right: 8px; font-size: 9px; max-height: 180px; }");
            writer.println("        .hall-layout { display: flex; align-items: flex-start; gap: 0; width: 100%; min-width: fit-content; }");
            writer.println("        .hall-column { flex: 1 1 auto; min-width: 1050px; }");
            writer.println("        .hall-column-left { display: flex; flex-direction: column; align-items: flex-end; }");
            writer.println("        .hall-column-left .hall-side-label { align-self: stretch; }");
            writer.println("        .hall-column-right { display: flex; flex-direction: column; align-items: flex-start; }");
            writer.println("        .hall-column-right .hall-side-label { align-self: stretch; }");
            writer.println("        .hall-column .hall-side-label { margin-left: 0; margin-bottom: 8px; display: block; text-align: center; }");
            writer.println("        .center-aisle-label { display: inline-block; padding: 4px 18px; border-radius: 999px; background: #475569; color: white; font-size: 12px; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; }");
            writer.println("        .center-aisle-note { display: block; margin-top: 6px; color: #64748b; font-size: 10px; font-style: italic; }");
            writer.println("        .hall-side-label { display: inline-block; margin-left: 76px; margin-bottom: 4px; padding: 2px 10px; border-radius: 6px; background: #e2e8f0; color: #334155; font-size: 10px; font-weight: 600; letter-spacing: 0.04em; text-transform: uppercase; }");
            writer.println("        @media (max-width: 1100px) { .hall-layout { flex-direction: column; } .center-aisle-vertical { flex: none; flex-direction: row; width: auto; margin: 16px 0; padding: 12px 20px; border-left: none; border-right: none; border-top: 3px dashed #94a3b8; border-bottom: 3px dashed #94a3b8; } .center-aisle-vertical .center-aisle-label, .center-aisle-vertical .center-aisle-note { writing-mode: horizontal-tb; transform: none; } }");
            writer.println("        @media (max-width: 768px) { .container { padding: 15px; } h1 { font-size: 1.8em; } .slot { min-width: 70px; padding: 6px 2px; font-size: 10px; } .row-label { padding: 8px 10px; font-size: 10px; } .center-aisle { margin-left: 0; } .hall-side-label { margin-left: 0; } }");
            writer.println("    </style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("    <div class='container'>");
            writer.println("        <h1>Science Fair Table Assignment</h1>");
            writeNormalViewToolbar(writer, outputFile);
            
            // Only keep Team Projects, Total Projects, and Table Counts
            // Team Projects: count unique project IDs where isTeam is true
            Set<Integer> teamProjectIds = assignments.stream()
                .filter(a -> a.getIsTeam() != null && a.getIsTeam() && a.getProjectID() != null)
                .map(SlotAssignment::getProjectID)
                .collect(Collectors.toSet());
            int teamProjects = teamProjectIds.size();

            // Total Projects: count unique project IDs (assigned)
            Set<Integer> totalProjectIds = assignments.stream()
                .filter(a -> a.getProjectID() != null && !a.isUnassigned())
                .map(SlotAssignment::getProjectID)
                .collect(Collectors.toSet());
            int totalProjects = totalProjectIds.size();

            // Table Counts: count total tables (each table = 2 slots)
            int tableCount = assignments.size() / 2;

            // Row Count: distinct rows in the hall layout
            int rowCount = assignmentsByRow.size();

            writer.println("        <div class='stats'>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + totalProjects + "</div>");
            writer.println("                <div class='stat-label'>Total Projects</div>");
            writer.println("            </div>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + teamProjects + "</div>");
            writer.println("                <div class='stat-label'>Team Projects</div>");
            writer.println("            </div>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + tableCount + "</div>");
            writer.println("                <div class='stat-label'>Table Count</div>");
            writer.println("            </div>");
            writer.println("            <div class='stat-card'>");
            writer.println("                <div class='stat-number'>" + rowCount + "</div>");
            writer.println("                <div class='stat-label'>Row Count</div>");
            writer.println("            </div>");
            if (layout.isAisleLayoutEnabled()) {
                writer.println("            <div class='stat-card' style='grid-column: 1 / -1; text-align: center;'>");
                writer.println("                <div class='stat-label'>Center aisle after row "
                        + layout.getAislePivotRow() + " — assignments continue row "
                        + layout.getRightSideRows(assignmentsByRow.keySet()).stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(", "))
                        + "; right column shown top-down as "
                        + layout.getRightSideDisplayRows(assignmentsByRow.keySet()).stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(", "))
                        + "</div>");
                writer.println("            </div>");
            }
            writer.println("        </div>");
            
            // Generate table
            writer.println("        <div class='table-container'>");

            // First, collect all row information to calculate proper table numbers
            Map<Integer, Integer> rowTableCounts = new TreeMap<>();
            for (Map.Entry<Integer, List<SlotAssignment>> rowEntry : assignmentsByRow.entrySet()) {
                int rowNumber = rowEntry.getKey();
                int slotsInRow = rowEntry.getValue().size();
                int tablesInRow = slotsInRow / 2; // 2 slots per table
                rowTableCounts.put(rowNumber, tablesInRow);
            }
            Map<Integer, Map<Integer, Integer>> snakeTableNumbers = layout.buildSnakeTableNumbers(rowTableCounts);

            if (layout.isAisleLayoutEnabled()) {
                List<Integer> leftRows = layout.getLeftSideRows(assignmentsByRow.keySet());
                List<Integer> rightRows = layout.getRightSideDisplayRows(assignmentsByRow.keySet());

                writer.println("            <div class='hall-layout'>");
                writer.println("                <div class='hall-column hall-column-left'>");
                writer.println("                    <div class='hall-side-label'>Left side of hall</div>");
                renderRowSequence(writer, leftRows, assignmentsByRow, rowReverseMap, rowTableCounts,
                        snakeTableNumbers, rowMarginTop, rowGroupIndex, applyPairSpacing, layout);
                writer.println("                </div>");
                writer.println("                <div class='center-aisle-vertical'>");
                writer.println("                    <span class='center-aisle-label'>Center Aisle</span>");
                writer.println("                </div>");
                writer.println("                <div class='hall-column hall-column-right'>");
                writer.println("                    <div class='hall-side-label'>Right side of hall</div>");
                renderRowSequence(writer, rightRows, assignmentsByRow, rowReverseMap, rowTableCounts,
                        snakeTableNumbers, rowMarginTop, rowGroupIndex, applyPairSpacing, layout);
                writer.println("                </div>");
                writer.println("            </div>");
            } else {
                renderRowSequence(writer, orderedRows, assignmentsByRow, rowReverseMap, rowTableCounts,
                        snakeTableNumbers, rowMarginTop, rowGroupIndex, applyPairSpacing, layout);
            }
            writer.println("        </div>");
            
            // Add legend
            writer.println("        <div class='legend'>");
            writer.println("            <h3>🧬 Category Legend</h3>");
            // Build legend items dynamically, sort alphabetically, split into two columns
            List<String[]> legendItems = new ArrayList<>();
            legendItems.add(new String[]{"anim","Animal Sciences (ANIM)",""});
            legendItems.add(new String[]{"behv","Behavioral & Social Sciences (BEHV)",""});
            legendItems.add(new String[]{"bioc","Biochemistry (BIOC)",""});
            legendItems.add(new String[]{"biom","Biomedical/Health Sci & Eng (BIOM)",""});
            legendItems.add(new String[]{"cbio","Computational Bio & Info (CBIO)",""});
            legendItems.add(new String[]{"cell","Cellular & Molecular Biology (CELL)",""});
            legendItems.add(new String[]{"chem","Chemistry (CHEM)",""});
            legendItems.add(new String[]{"comp","Computer Science (COMP)",""});
            legendItems.add(new String[]{"eaev","Earth & Environmental Sci (EAEV)",""});
            legendItems.add(new String[]{"eemr","Eng: Electrical, Mech, Robotics (EEMR)",""});
            legendItems.add(new String[]{"eemt","Eng: Energy, Materials, Transport (EEMT)",""});
            legendItems.add(new String[]{"math","Mathematics (MATH)",""});
            legendItems.add(new String[]{"mcro","Microbiology (MCRO)",""});
            legendItems.add(new String[]{"phys","Physics & Astronomy (PHYS)",""});
            legendItems.add(new String[]{"plnt","Plant Sciences (PLNT)",""});
            legendItems.add(new String[]{"prod","Product Testing (PROD)",""});
            legendItems.add(new String[]{"empty","Unassigned slot","EMPTY"});
            legendItems.add(new String[]{"empty reserved","Reserved slot","RSRVD"});
            legendItems.sort(Comparator.comparing(a -> a[1].toLowerCase()));
            int half = legendItems.size() / 2; // even count splits evenly
            List<String[]> col1 = legendItems.subList(0, half);
            List<String[]> col2 = legendItems.subList(half, legendItems.size());
            writer.println("            <div class='legend-grid'>");
            writer.println("              <div class='legend-col'>");
            for (String[] it : col1) {
                String classes = it[0];
                String label = it[1];
                String boxText = it[2];
                writer.println("                <div class='legend-item'><div class='slot " + classes + " legend-sample'>" + boxText + "</div><span>" + label + "</span></div>");
            }
            writer.println("              </div>");
            writer.println("              <div class='legend-col'>");
            for (String[] it : col2) {
                String classes = it[0];
                String label = it[1];
                String boxText = it[2];
                writer.println("                <div class='legend-item'><div class='slot " + classes + " legend-sample'>" + boxText + "</div><span>" + label + "</span></div>");
            }
            writer.println("              </div>");
            writer.println("            </div>");
            writer.println("            <p style='font-size:10px; margin-top:6px;'><strong>💡 Note:</strong> T### = Table Number (snake flow), P### = Project ID. Team projects are marked with 👥</p>");
            writer.println("        </div>");
            
            writer.println("    </div>");
            writer.println("</body>");
            writer.println("</html>");
            
        } catch (IOException e) {
            System.err.println("Error writing HTML layout file: " + e.getMessage());
            return;
        }
        if (OutputFiles.shouldWritePrinterFriendlySibling(outputFile)) {
            generatePrintHtmlLayout(
                    assignments, outputFile, rowOrder, applyPairSpacing, rowMarginTop, layout, rowGroupIndex);
        }
    }

  /**
   * Portrait print layout: four pages (aisle) or two pages (single column).
   * Written as {@code output_printer_friendly.html} beside {@code output_normal_view.html}.
   */
    public static void generatePrintHtmlLayout(
            List<SlotAssignment> assignments,
            String screenHtmlOutputFile,
            List<Integer> rowOrder,
            boolean applyPairSpacing,
            Map<Integer, Integer> rowMarginTop,
            HallLayoutUtil hallLayout,
            Map<Integer, Integer> rowGroupIndex) {
        HallLayoutUtil layout = hallLayout != null ? hallLayout : HallLayoutUtil.disabled();
        String printFile = OutputFiles.printerFriendlySibling(screenHtmlOutputFile);
        try (PrintWriter writer = new PrintWriter(new FileWriter(printFile, StandardCharsets.UTF_8))) {
            Map<Integer, List<SlotAssignment>> assignmentsByRow = assignments.stream()
                    .collect(Collectors.groupingBy(SlotAssignment::getRow, TreeMap::new, Collectors.toList()));

            List<Integer> orderedRows;
            if (rowOrder != null && !rowOrder.isEmpty()) {
                orderedRows = rowOrder.stream().filter(assignmentsByRow::containsKey).collect(Collectors.toList());
            } else {
                orderedRows = layout.getTraversalRowOrder(assignmentsByRow.keySet());
            }

            Map<Integer, Boolean> rowReverseMap = layout.buildRowReverseMap(assignmentsByRow.keySet());
            Map<Integer, Integer> rowTableCounts = new TreeMap<>();
            for (Map.Entry<Integer, List<SlotAssignment>> rowEntry : assignmentsByRow.entrySet()) {
                rowTableCounts.put(rowEntry.getKey(), rowEntry.getValue().size() / 2);
            }
            Map<Integer, Map<Integer, Integer>> snakeTableNumbers = layout.buildSnakeTableNumbers(rowTableCounts);

            writer.println("<!DOCTYPE html>");
            writer.println("<html><head>");
            writer.println("    <meta charset='UTF-8'>");
            writer.println("    <title>Science Fair Table Assignment — Printer-friendly</title>");
            writePrintHtmlStyles(writer);
            writer.println("</head><body>");
            writePrinterFriendlyToolbar(writer);

            if (layout.isAisleLayoutEnabled()) {
                List<Integer> leftRows = layout.getLeftSideRows(assignmentsByRow.keySet());
                List<Integer> rightRows = layout.getRightSideDisplayRows(assignmentsByRow.keySet());
                PrintLayoutUtil.RowHalves leftHalves = PrintLayoutUtil.splitRowsHalf(leftRows);
                PrintLayoutUtil.RowHalves rightHalves = PrintLayoutUtil.splitRowsHalf(rightRows);

                writePrintQuadrantPage(writer, "Left side — upper", leftHalves.upper, true,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, false);
                writePrintQuadrantPage(writer, "Left side — lower", leftHalves.lower, true,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, false);
                writePrintQuadrantPage(writer, "Right side — upper", rightHalves.upper, false,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, false);
                writePrintQuadrantPage(writer, "Right side — lower", rightHalves.lower, false,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, true);
            } else {
                PrintLayoutUtil.RowHalves halves = PrintLayoutUtil.splitRowsHalf(orderedRows);
                writePrintQuadrantPage(writer, "Hall — upper rows", halves.upper, true,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, false);
                writePrintQuadrantPage(writer, "Hall — lower rows", halves.lower, true,
                        rowReverseMap, assignmentsByRow, rowTableCounts, snakeTableNumbers, layout,
                        rowMarginTop, rowGroupIndex, applyPairSpacing, true);
            }

            writePrintFitScript(writer);
            writer.println("</body></html>");
        } catch (IOException e) {
            System.err.println("Error writing print HTML layout: " + e.getMessage());
        }
    }

    /** Zoom each quadrant from its measured width; the server-side zoom is only a no-JS fallback. */
    private static void writePrintFitScript(PrintWriter writer) {
        writer.println("    <script>");
        writer.println("    function fitPrintQuadrants() {");
        writer.println("        document.querySelectorAll('.print-scale-wrap').forEach(function (wrap) {");
        writer.println("            wrap.style.zoom = 1;");
        writer.println("            var natural = wrap.scrollWidth;");
        writer.println("            var available = wrap.parentElement.clientWidth;");
        writer.println("            if (natural > 0 && available > 0) {");
        writer.println("                wrap.style.zoom = Math.min(1, (available - 2) / natural);");
        writer.println("            }");
        writer.println("        });");
        writer.println("    }");
        writer.println("    window.addEventListener('load', fitPrintQuadrants);");
        writer.println("    window.addEventListener('beforeprint', fitPrintQuadrants);");
        writer.println("    </script>");
    }

    private static void writeNormalViewToolbar(PrintWriter writer, String outputFile) {
        writer.println("        <div class='view-toolbar'>");
        writer.println("            <span class='view-label'>Normal view</span>");
        if (OutputFiles.shouldWritePrinterFriendlySibling(outputFile)) {
            writer.println("            <a class='view-switch-btn' href='" + OutputFiles.PRINTER_FRIENDLY_HTML
                    + "'>Printer-friendly</a>");
        }
        writer.println("        </div>");
    }

    private static void writePrinterFriendlyToolbar(PrintWriter writer) {
        writer.println("    <div class='view-toolbar'>");
        writer.println("        <span class='view-label'>Printer-friendly</span>");
        writer.println("        <a class='view-switch-btn' href='" + OutputFiles.NORMAL_VIEW_HTML + "'>Normal view</a>");
        writer.println("        <button type='button' class='view-print-btn' onclick='window.print()'>Print</button>");
        writer.println("    </div>");
    }

    private static void writePrintQuadrantPage(
            PrintWriter writer,
            String title,
            List<Integer> rows,
            boolean alignTowardAisleOnLeftSide,
            Map<Integer, Boolean> rowReverseMap,
            Map<Integer, List<SlotAssignment>> assignmentsByRow,
            Map<Integer, Integer> rowTableCounts,
            Map<Integer, Map<Integer, Integer>> snakeTableNumbers,
            HallLayoutUtil layout,
            Map<Integer, Integer> rowMarginTop,
            Map<Integer, Integer> rowGroupIndex,
            boolean applyPairSpacing,
            boolean includeLegend) {
        PrintLayoutUtil.PrintLayoutMetrics layoutMetrics = PrintLayoutUtil.layoutMetricsForRows(
                rows, rowTableCounts, PrintLayoutUtil.PRINT_TARGET_WIDTH_PX);
        writer.println("    <section class='print-page'>");
        writer.println("        <h2>" + title + " (rows " + PrintLayoutUtil.formatRowRange(rows) + ")</h2>");
        String hallClass = alignTowardAisleOnLeftSide ? "print-hall-left" : "print-hall-right";
        String outerClass = alignTowardAisleOnLeftSide ? "print-scale-outer-left" : "print-scale-outer-right";
        String scaleValue = String.format(Locale.US, "%.4f", layoutMetrics.scale);
        writer.println("        <div class='" + outerClass + "'>");
        writer.println("            <div class='print-scale-wrap' style='zoom: " + scaleValue + ";'>");
        writer.println("                <div class='" + hallClass + "'>");
        if (rows.isEmpty()) {
            writer.println("                <p class='print-empty-note'>No rows in this section.</p>");
        } else {
            renderRowSequence(writer, rows, assignmentsByRow, rowReverseMap, rowTableCounts,
                    snakeTableNumbers, rowMarginTop, rowGroupIndex, applyPairSpacing, layout);
        }
        writer.println("                </div>");
        writer.println("            </div>");
        writer.println("        </div>");
        if (includeLegend) {
            writePrintLegend(writer);
        }
        writer.println("    </section>");
    }

    private static void writePrintHtmlStyles(PrintWriter writer) {
        writer.println("    <style>");
        writer.println("        @page { size: portrait; margin: 0.5in; }");
        writer.println("        * { box-sizing: border-box; }");
        writer.println("        body { font-family: 'Segoe UI', system-ui, sans-serif; margin: 0; padding: 0; background: white; color: #1a202c; }");
        writer.println("        .view-toolbar { display: flex; justify-content: center; align-items: center; gap: 14px; flex-wrap: wrap; margin: 12px 0 8px; }");
        writer.println("        .view-label { margin: 0; color: #64748b; font-size: 12px; font-weight: 600; letter-spacing: 0.1em; text-transform: uppercase; }");
        writer.println("        .view-switch-btn { display: inline-block; padding: 8px 18px; background: #475569; color: white !important; text-decoration: none; border-radius: 8px; font-weight: 600; font-size: 13px; }");
        writer.println("        .view-switch-btn:hover { background: #334155; }");
        writer.println("        .view-print-btn { padding: 8px 22px; background: #2563eb; color: white; border: none; border-radius: 8px; font-weight: 600; font-size: 13px; cursor: pointer; font-family: inherit; }");
        writer.println("        .view-print-btn:hover { background: #1d4ed8; }");
        writer.println("        @media print { .view-toolbar { display: none !important; } }");
        writer.println("        .print-page { break-after: page; page-break-after: always; padding: 8px 4px; width: "
                + (int) PrintLayoutUtil.PRINT_TARGET_WIDTH_PX + "px; max-width: 100%; margin: 0 auto; box-sizing: border-box; }");
        writer.println("        .print-page:last-child { break-after: auto; page-break-after: avoid; }");
        writer.println("        h2 { font-size: 14px; margin: 0 0 8px 0; font-weight: 600; }");
        writer.println("        .print-scale-outer-left, .print-scale-outer-right { display: flex; width: 100%; }");
        writer.println("        .print-scale-outer-left { justify-content: flex-end; }");
        writer.println("        .print-scale-outer-right { justify-content: flex-start; }");
        writer.println("        .print-scale-wrap { width: max-content; flex: 0 0 auto; }");
        writer.println("        .print-hall-left, .print-hall-right { display: flex; flex-direction: column; align-items: flex-start; }");
        writer.println("        .print-empty-note { font-size: 12px; color: #718096; }");
        writer.println("        .row-wrapper { display: flex; flex-wrap: nowrap; align-items: flex-start; margin-bottom: 8px; }");
        writer.println("        .row-label { background: #4a5568; color: white; padding: 8px 10px; font-weight: 600; font-size: 10px; min-width: 52px; flex: 0 0 auto; }");
        writer.println("        .row-tables { display: flex; flex-wrap: nowrap; flex: 1 1 auto; min-width: 0; }");
        writer.println("        .slot { border: 2px solid transparent; padding: 3px 2px; text-align: center; min-width: 48px; min-height: 32px; height: 32px; font-size: 8px; border-radius: 3px; position: relative; }");
        writer.println("        .table-block { display: block; flex: 0 0 auto; margin: 0 2px 3px 0; border: 1px solid #b8b8b8; border-radius: 4px; background: #fffbe6; min-height: 52px; padding: 2px 3px; box-shadow: none; }");
        writer.println("        .table-header { background: #e5e7eb; padding: 1px 3px; font-size: 7px; font-weight: 600; text-align: center; }");
        writer.println("        .table-slots { display: flex; gap: 4px; }");
        writer.println("        .table-block.non-team-table { background: #e5e7eb !important; }");
        writePrintCategoryStyles(writer);
        writer.println("        .legend-print { margin-top: 12px; padding: 8px; border-top: 1px solid #e2e8f0; font-size: 8px; }");
        writer.println("        .legend-print h3 { margin: 0 0 6px 0; font-size: 10px; }");
        writer.println("        .legend-print-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 2px 12px; }");
        writer.println("        .legend-item { display: flex; align-items: center; gap: 4px; line-height: 1.2; }");
        writer.println("        .legend-sample { width: 24px !important; height: 12px !important; min-width: 24px !important; min-height: 12px !important; font-size: 6px; padding: 0 !important; display: flex; align-items: center; justify-content: center; }");
        writer.println("    </style>");
    }

    private static void writePrintCategoryStyles(PrintWriter writer) {
        writer.println("        .slot:not(.legend-sample).empty { border-color: #a0aec0; background: #f7fafc; color: #a0aec0; }");
        writer.println("        .slot:not(.legend-sample).empty.reserved { background: #ffe6e6; color: #b80000; border-color: #ff6b6b; }");
        writer.println("        .slot:not(.legend-sample).anim { border-color: #38a169; } .anim { background: #dcfce7; color: #14532d; }");
        writer.println("        .slot:not(.legend-sample).behv { border-color: #3182ce; } .behv { background: #dbeafe; color: #1e3a8a; }");
        writer.println("        .slot:not(.legend-sample).bioc { border-color: #b7791f; } .bioc { background: #fef3c7; color: #92400e; }");
        writer.println("        .slot:not(.legend-sample).biom { border-color: #c05621; } .biom { background: #fed7aa; color: #9a3412; }");
        writer.println("        .slot:not(.legend-sample).chem { border-color: #2c7a7b; } .chem { background: #a7f3d0; color: #064e3b; }");
        writer.println("        .slot:not(.legend-sample).cbio { border-color: #3c366b; } .cbio { background: #fce7f3; color: #831843; }");
        writer.println("        .slot:not(.legend-sample).cell { border-color: #805ad5; } .cell { background: #ede9fe; color: #581c87; }");
        writer.println("        .slot:not(.legend-sample).comp { border-color: #2c7a7b; } .comp { background: #f0f9ff; color: #0c4a6e; }");
        writer.println("        .slot:not(.legend-sample).eaev { border-color: #22c55e; } .eaev { background: #f0fdf4; color: #14532d; }");
        writer.println("        .slot:not(.legend-sample).eemr { border-color: #9333ea; } .eemr { background: #fef7ff; color: #581c87; }");
        writer.println("        .slot:not(.legend-sample).eemt { border-color: #f97316; } .eemt { background: #fff7ed; color: #9a3412; }");
        writer.println("        .slot:not(.legend-sample).math { border-color: #ca8a04; } .math { background: #fefce8; color: #713f12; }");
        writer.println("        .slot:not(.legend-sample).mcro { border-color: #0ea5e9; } .mcro { background: #f0f9ff; color: #0c4a6e; }");
        writer.println("        .slot:not(.legend-sample).phys { border-color: #c026d3; } .phys { background: #fdf4ff; color: #86198f; }");
        writer.println("        .slot:not(.legend-sample).plnt { border-color: #65a30d; } .plnt { background: #f7fee7; color: #365314; }");
        writer.println("        .slot:not(.legend-sample).prod { border-color: #e11d48; } .prod { background: #fff1f2; color: #881337; }");
        writer.println("        .team::before { content: '\uD83D\uDC65'; position: absolute; top: 0; right: 1px; font-size: 7px; }");
    }

    private static void writePrintLegend(PrintWriter writer) {
        List<String[]> legendItems = buildLegendItems();
        writer.println("        <div class='legend-print'>");
        writer.println("            <h3>Category legend</h3>");
        writer.println("            <div class='legend-print-grid'>");
        for (String[] it : legendItems) {
            writer.println("                <div class='legend-item'><div class='slot " + it[0]
                    + " legend-sample'>" + it[2] + "</div><span>" + it[1] + "</span></div>");
        }
        writer.println("            </div>");
        writer.println("            <p>T### = Table number (snake flow). P### = Project ID. Team projects: two-person icon.</p>");
        writer.println("        </div>");
    }

    private static List<String[]> buildLegendItems() {
        List<String[]> legendItems = new ArrayList<>();
        legendItems.add(new String[]{"anim", "Animal Sciences (ANIM)", ""});
        legendItems.add(new String[]{"behv", "Behavioral & Social Sciences (BEHV)", ""});
        legendItems.add(new String[]{"bioc", "Biochemistry (BIOC)", ""});
        legendItems.add(new String[]{"biom", "Biomedical/Health Sci & Eng (BIOM)", ""});
        legendItems.add(new String[]{"cbio", "Computational Bio & Info (CBIO)", ""});
        legendItems.add(new String[]{"cell", "Cellular & Molecular Biology (CELL)", ""});
        legendItems.add(new String[]{"chem", "Chemistry (CHEM)", ""});
        legendItems.add(new String[]{"comp", "Computer Science (COMP)", ""});
        legendItems.add(new String[]{"eaev", "Earth & Environmental Sci (EAEV)", ""});
        legendItems.add(new String[]{"eemr", "Eng: Electrical, Mech, Robotics (EEMR)", ""});
        legendItems.add(new String[]{"eemt", "Eng: Energy, Materials, Transport (EEMT)", ""});
        legendItems.add(new String[]{"math", "Mathematics (MATH)", ""});
        legendItems.add(new String[]{"mcro", "Microbiology (MCRO)", ""});
        legendItems.add(new String[]{"phys", "Physics & Astronomy (PHYS)", ""});
        legendItems.add(new String[]{"plnt", "Plant Sciences (PLNT)", ""});
        legendItems.add(new String[]{"prod", "Product Testing (PROD)", ""});
        legendItems.add(new String[]{"empty", "Unassigned slot", "EMPTY"});
        legendItems.add(new String[]{"empty reserved", "Reserved slot", "RSRVD"});
        legendItems.sort(Comparator.comparing(a -> a[1].toLowerCase()));
        return legendItems;
    }
    
    /**
     * Generates a visual layout file showing table assignments in a readable format
     */
    private static void generateVisualLayout(List<SlotAssignment> assignments, String outputFile) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            // Group assignments by row
            Map<Integer, List<SlotAssignment>> assignmentsByRow = assignments.stream()
                .collect(Collectors.groupingBy(
                    SlotAssignment::getRow,
                    TreeMap::new,
                    Collectors.toList()
                ));
            
            writer.println("Science Fair Table Assignment - Visual Layout");
            writer.println("===========================================");
            writer.println();
            
            for (Map.Entry<Integer, List<SlotAssignment>> rowEntry : assignmentsByRow.entrySet()) {
                int rowNumber = rowEntry.getKey();
                List<SlotAssignment> rowAssignments = rowEntry.getValue();
                
                // Sort by slot ID to get proper order
                rowAssignments.sort((a, b) -> Integer.compare(a.getTableSlotID(), b.getTableSlotID()));
                
                StringBuilder rowDisplay = new StringBuilder("Row " + rowNumber + ": ");
                
                for (SlotAssignment assignment : rowAssignments) {
                    String slotDisplay;
                    if (!assignment.isUnassigned() && assignment.getProjectID() != null) {
                        Integer projectID = assignment.getProjectID();
                        String category = assignment.getCategory();
                        String categoryAbbrev = getCategoryAbbreviation(category);
                        
                        if (assignment.getIsTeam() != null && assignment.getIsTeam()) {
                            // For team projects, show the project ID spanning multiple slots
                            String teamContent = projectID + "-" + categoryAbbrev + "---" + projectID + "-" + categoryAbbrev;
                            slotDisplay = String.format("[%-20s]", teamContent);
                        } else {
                            String individualContent = projectID + "-" + categoryAbbrev;
                            slotDisplay = String.format("[%-20s]", individualContent);
                        }
                    } else {
                        slotDisplay = String.format("[%-20s]", "EMPTY");
                    }
                    rowDisplay.append(slotDisplay).append(" ");
                }
                
                writer.println(rowDisplay.toString().trim());
            }
            
            writer.println();
            writer.println("Legend:");
            writer.println("  [123-ANIM           ] = Individual project 123 (Animal Sciences)");
            writer.println("  [123-BEHA---123-BEHA] = Team project 123 (Behavioral and Social Sciences, spans 2 slots)");
            writer.println("  [EMPTY              ] = Reserved or unassigned slot");
            writer.println();
            writer.println("Category Abbreviations:");
            writer.println("  ANIM = Animal Sciences");
            writer.println("  BEHA = Behavioral and Social Sciences");
            writer.println("  BCHM = Biochemistry");
            writer.println("  BMED = Biomedical/Health Sciences, and Biomedical Engineering");
            writer.println("  CELL = Cellular and Molecular Biology");
            writer.println("  CHEM = Chemistry");
            writer.println("  CBIO = Computational Biology and Bioinformatics");
            writer.println("  COMP = Computer Science and Systems Software");
            writer.println("  EAEV = Earth and Environmental Sciences");
            writer.println("  EEMR = Engineering: Electrical, Mechanical, and Robotics");
            writer.println("  EEMT = Engineering: Energy, Materials, and Transport");
            writer.println("  MATH = Mathematics");
            writer.println("  MCRO = Microbiology");
            writer.println("  PHYS = Physics and Astronomy");
            writer.println("  PLNT = Plant Sciences");
            writer.println("  PROD = Product Testing");
            
        } catch (IOException e) {
            System.err.println("Error writing visual layout file: " + e.getMessage());
        }
    }
    
    /**
     * Creates abbreviated category names for the visual layout
     */
    private static String getCategoryAbbreviation(String category) {
        if (category == null) return "UNKN";
        Map<String, String> lookup = new HashMap<>();
        lookup.put("Animal Sciences", "ANIM");
        lookup.put("Behavioral and Social Sciences", "BEHA");
        lookup.put("Biochemistry", "BCHM");
        lookup.put("Biomedical/Health Sciences, and Biomedical Engineering", "BMED");
        lookup.put("Cellular and Molecular Biology", "CELL");
        lookup.put("Chemistry", "CHEM");
        lookup.put("Computational Biology and Bioinformatics", "CBIO");
        lookup.put("Computer Science and Systems Software", "COMP");
        lookup.put("Earth and Environmental Sciences", "EAEV");
        lookup.put("Engineering: Electrical, Mechanical, and Robotics", "EEMR");
        lookup.put("Engineering: Energy, Materials, and Transport", "EEMT");
        lookup.put("Mathematics", "MATH");
        lookup.put("Microbiology", "MCRO");
        lookup.put("Physics and Astronomy", "PHYS");
        lookup.put("Plant Sciences", "PLNT");
        lookup.put("Product Testing", "PROD");
        if (lookup.containsKey(category)) return lookup.get(category);
        for (Map.Entry<String, String> entry : lookup.entrySet()) {
            if (category != null && category.contains(entry.getKey())) return entry.getValue();
        }
        return category.length() >= 4 ? category.substring(0, 4).toUpperCase() : category;
    }
    
    /**
     * Calculates the snake flow table number based on row and table position
     * Handles variable row sizes properly by calculating cumulative table counts
     * Row 1: 101-106 (6 tables, left to right)
     * Row 2: 112-107 (6 tables, right to left) 
     * Row 3: 113-118 (6 tables, left to right)
     * Row 4: 125-119 (7 tables, right to left)
     * Row 5: 126-132 (7 tables, left to right)
     * etc.
     */
    private static int calculateSnakeFlowTableNumber(int currentRow, int tablePosition, Map<Integer, Integer> rowTableCounts) {
        // Calculate total tables in all previous rows to get the base table number
        int cumulativeTablesBefore = 0;
        for (int row = 1; row < currentRow; row++) {
            cumulativeTablesBefore += rowTableCounts.getOrDefault(row, 0);
        }
        // Table numbers now start at 1 and increment by 1 for each table
        int tableNumber = 1 + cumulativeTablesBefore + (tablePosition - 1);
        return tableNumber;
    }
    
    private static final int GROUP_SMALL_GAP = 2;
    private static final int GROUP_LARGE_GAP = 48;
    private static final int DEFAULT_ROW_GAP = 24;

    private static void renderRowSequence(
            PrintWriter writer,
            List<Integer> rowNumbers,
            Map<Integer, List<SlotAssignment>> assignmentsByRow,
            Map<Integer, Boolean> rowReverseMap,
            Map<Integer, Integer> rowTableCounts,
            Map<Integer, Map<Integer, Integer>> snakeTableNumbers,
            Map<Integer, Integer> rowMarginTop,
            Map<Integer, Integer> rowGroupIndex,
            boolean applyPairSpacing,
            HallLayoutUtil layout) {
        Integer previousRowNumber = null;
        for (int rowNumber : rowNumbers) {
            int marginTop = computeRowMarginTop(
                    rowNumber, previousRowNumber, rowMarginTop, rowGroupIndex, applyPairSpacing, layout);
            previousRowNumber = rowNumber;
            renderSingleRow(writer, rowNumber, assignmentsByRow.get(rowNumber), rowReverseMap, rowTableCounts,
                    snakeTableNumbers, layout, marginTop, "            ");
        }
    }

    private static int computeRowMarginTop(
            int rowNumber,
            Integer previousRowNumber,
            Map<Integer, Integer> rowMarginTop,
            Map<Integer, Integer> rowGroupIndex,
            boolean applyPairSpacing,
            HallLayoutUtil layout) {
        if (previousRowNumber == null) {
            return 0;
        }
        if (rowGroupIndex != null && !rowGroupIndex.isEmpty()) {
            Integer prevGroup = rowGroupIndex.get(previousRowNumber);
            Integer rowGroup = rowGroupIndex.get(rowNumber);
            if (prevGroup != null && rowGroup != null) {
                return prevGroup.equals(rowGroup) ? GROUP_SMALL_GAP : GROUP_LARGE_GAP;
            }
            return DEFAULT_ROW_GAP;
        }
        if (rowMarginTop != null && rowMarginTop.containsKey(rowNumber)) {
            return rowMarginTop.get(rowNumber);
        }
        if (applyPairSpacing && !layout.isAisleLayoutEnabled()
                && previousRowNumber % 2 == 0 && rowNumber == previousRowNumber + 1) {
            return 4;
        }
        return DEFAULT_ROW_GAP;
    }

    private static void renderSingleRow(
            PrintWriter writer,
            int rowNumber,
            List<SlotAssignment> rowAssignments,
            Map<Integer, Boolean> rowReverseMap,
            Map<Integer, Integer> rowTableCounts,
            Map<Integer, Map<Integer, Integer>> snakeTableNumbers,
            HallLayoutUtil layout,
            int marginTop,
            String indent) {
        if (rowAssignments == null || rowAssignments.isEmpty()) {
            return;
        }

        rowAssignments.sort((a, b) -> Integer.compare(a.getTableSlotID(), b.getTableSlotID()));
        boolean reverseRow = rowReverseMap.getOrDefault(rowNumber, rowNumber % 2 == 0);

        writer.println(indent + "<div class='row-wrapper' style='margin-top: " + marginTop + "px; margin-bottom: 0;'>");
        writer.println(indent + "    <div class='row-label'>Row " + rowNumber + "</div>");
        writer.println(indent + "    <div class='row-tables'>");

        List<Integer> tableNumbers = new ArrayList<>();
        int tablesInRow = rowTableCounts.getOrDefault(rowNumber, 0);
        for (int i = 0; i < rowAssignments.size(); i += 2) {
            int tableIndex = i / 2;
            int tableNumber = layout.resolveTableNumber(snakeTableNumbers, rowNumber, tableIndex, tablesInRow, reverseRow);
            tableNumbers.add(tableNumber);
        }

        // On reversed snake rows, emit table blocks aisle-to-wall so DOM read order matches assignment flow.
        String tableIndent = indent + "    ";
        String slotIndent = indent + "        ";
        int tableCount = tableNumbers.size();
        for (int position = 0; position < tableCount; position++) {
            int tableIndex = reverseRow ? tableCount - 1 - position : position;
            int slotIndexStart = tableIndex * 2;
            int tableNumber = tableNumbers.get(tableIndex);
            SlotAssignment assignment1 = rowAssignments.get(slotIndexStart);
            SlotAssignment assignment2 = (slotIndexStart + 1 < rowAssignments.size()) ? rowAssignments.get(slotIndexStart + 1) : null;

            boolean isTeamTable = (assignment1.getIsTeam() != null && assignment1.getIsTeam())
                    || (assignment2 != null && assignment2.getIsTeam() != null && assignment2.getIsTeam());
            boolean isEmptyTable = assignment1.isUnassigned() && (assignment2 == null || assignment2.isUnassigned());
            boolean isNonTeamTable = !isTeamTable && !isEmptyTable;

            writer.println(tableIndent + "<div class='table-block"
                    + (isTeamTable ? " team-table" : "")
                    + (isEmptyTable ? " empty-table" : "")
                    + (isNonTeamTable ? " non-team-table" : "") + "'>");
            writer.println(tableIndent + "    <div class='table-header'>Table " + tableNumber + "</div>");
            writer.println(tableIndent + "    <div class='table-slots'>");
            if (reverseRow) {
                if (assignment2 != null) {
                    writer.println(slotIndent + "<div class='" + generateSlotCssClass(assignment2) + "'>"
                            + generateSlotContent(assignment2) + "</div>");
                }
                writer.println(slotIndent + "<div class='" + generateSlotCssClass(assignment1) + "'>"
                        + generateSlotContent(assignment1) + "</div>");
            } else {
                writer.println(slotIndent + "<div class='" + generateSlotCssClass(assignment1) + "'>"
                        + generateSlotContent(assignment1) + "</div>");
                if (assignment2 != null) {
                    writer.println(slotIndent + "<div class='" + generateSlotCssClass(assignment2) + "'>"
                            + generateSlotContent(assignment2) + "</div>");
                }
            }
            writer.println(tableIndent + "    </div>");
            writer.println(tableIndent + "</div>");
        }

        writer.println(indent + "    </div>");
        writer.println(indent + "</div>");
    }

    /**
     * Generates the content for a slot display
     */
    private static String generateSlotContent(SlotAssignment assignment) {
        if (!assignment.isUnassigned() && assignment.getProjectID() != null) {
            Integer projectID = assignment.getProjectID();
            String category = assignment.getCategory();
            String division = "";
            if (category != null && category.length() >= 2) {
                division = category.substring(0, 2).toUpperCase();
            }
            String categoryAbbrev = getCategoryAbbreviation(category);
            String label = division + "-" + categoryAbbrev;
            return "<strong>P" + projectID + "</strong><br><small>" + label + "</small>";
        } else if (assignment.isReserved()) {
            return "<strong>RSRVD</strong>";
        } else {
            return "<strong>EMPTY</strong>";
        }
    }
    
    /**
     * Generates the CSS class for a slot
     */
    private static String generateSlotCssClass(SlotAssignment assignment) {
        String cssClass = "slot ";
        if (!assignment.isUnassigned() && assignment.getProjectID() != null) {
            String category = assignment.getCategory();
            String categoryAbbrev = getCategoryAbbreviation(category);
            // Map official code to CSS class
            Map<String, String> codeToCss = new HashMap<>();
            codeToCss.put("ANIM", "anim");
            codeToCss.put("BEHA", "behv");
            codeToCss.put("BCHM", "bioc");
            codeToCss.put("BMED", "biom");
            codeToCss.put("CELL", "cell");
            codeToCss.put("CHEM", "chem");
            codeToCss.put("CBIO", "comp");
            codeToCss.put("COMP", "comp");
            codeToCss.put("EAEV", "eaev");
            codeToCss.put("EEMR", "eemr");
            codeToCss.put("EEMT", "eemt");
            codeToCss.put("MATH", "math");
            codeToCss.put("MCRO", "mcro");
            codeToCss.put("PHYS", "phys");
            codeToCss.put("PLNT", "plnt");
            codeToCss.put("PROD", "prod");
            String cssCat = codeToCss.getOrDefault(categoryAbbrev, "empty");
            cssClass += cssCat;
            if (assignment.getIsTeam() != null && assignment.getIsTeam()) {
                cssClass += " team";
            }
        } else if (assignment.isReserved()) {
            cssClass += "empty reserved";
        } else {
            cssClass += "empty";
        }
        return cssClass;
    }
}