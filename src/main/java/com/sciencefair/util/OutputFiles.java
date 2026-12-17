package com.sciencefair.util;

import java.io.File;

/** Standard output filenames beside {@code output.csv}. */
public final class OutputFiles {

    public static final String NORMAL_VIEW_HTML = "output_normal_view.html";
    public static final String PRINTER_FRIENDLY_HTML = "output_printer_friendly.html";

    private OutputFiles() {}

    public static String normalViewInFolder(String outputFolder) {
        return new File(outputFolder, NORMAL_VIEW_HTML).getPath();
    }

    public static String printerFriendlyInFolder(String outputFolder) {
        return new File(outputFolder, PRINTER_FRIENDLY_HTML).getPath();
    }

    public static String printerFriendlySibling(String screenHtmlOutputFile) {
        File parent = new File(screenHtmlOutputFile).getParentFile();
        if (parent == null) {
            return PRINTER_FRIENDLY_HTML;
        }
        return new File(parent, PRINTER_FRIENDLY_HTML).getPath();
    }

    public static String normalViewBesideCsv(String csvOutputFile) {
        File parent = new File(csvOutputFile).getParentFile();
        if (parent == null) {
            return NORMAL_VIEW_HTML;
        }
        return new File(parent, NORMAL_VIEW_HTML).getPath();
    }

    /** Print layout is generated only for the standard screen HTML, not custom previews. */
    public static boolean shouldWritePrinterFriendlySibling(String screenHtmlOutputFile) {
        return NORMAL_VIEW_HTML.equals(new File(screenHtmlOutputFile).getName());
    }
}