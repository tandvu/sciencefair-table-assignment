package com.sciencefair;

public class ScienceFairLauncher {
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                com.sciencefair.gui.ScienceFairAssignmentGui.main(new String[]{});
                return;
            }
            if (args.length == 3 && !args[0].startsWith("-")) {
                ScienceFairTableAssignmentApp.runCommandLine(args[0], args[1], args[2]);
                return;
            }
            if (args.length != 1) {
                printUsage();
                return;
            }
            switch (args[0]) {
                case "--cli":
                    ScienceFairCli.main(new String[]{});
                    break;
                case "--gui":
                    com.sciencefair.gui.ScienceFairAssignmentGui.main(new String[]{});
                    break;
                case "--html":
                    com.sciencefair.gui.HtmlGeneratorGui.main(new String[]{});
                    break;
                case "--batch":
                    System.out.println("Batch mode not yet implemented.");
                    break;
                default:
                    System.out.println("Unknown option: " + args[0]);
                    printUsage();
            }
        } catch (Exception e) {
            System.err.println("Error running mode: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar science-fair-table-assignment.jar [mode]");
        System.out.println("  (no args) : Assignment GUI (default)");
        System.out.println("  --gui     : Assignment GUI");
        System.out.println("  --cli     : Interactive command-line mode");
        System.out.println("  --html    : HTML Generator GUI (from existing output.csv)");
        System.out.println("  --batch   : Batch mode (not yet implemented)");
        System.out.println("  Or: java -jar science-fair-table-assignment.jar <table_slots.csv> <projects.csv> <output.csv>");
    }
}
