package utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

public class TableReport {
    private static StringBuilder htmlBuilder = new StringBuilder();
    private static int testCaseCounter = 1;
    private static String latestReportFolder = null;

    // Initialize HTML Header
    public static void initialize() {
        testCaseCounter = 1;
        htmlBuilder.setLength(0);
        htmlBuilder.append("<!DOCTYPE html>");
        htmlBuilder.append("<html><head><title>Execution Summary</title>");
        htmlBuilder.append("<meta charset='UTF-8'>");
        htmlBuilder.append("<style>");
        htmlBuilder.append("body { font-family: Arial, sans-serif; background-color: #f9f9f9; margin: 20px; }");
        htmlBuilder.append("h2 { color: #333; text-align: center; }");
        htmlBuilder.append("table { width: 100%; border-collapse: collapse; background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,0.2); }");
        htmlBuilder.append("th { background-color: #007bff; color: white; padding: 12px; text-align: left; }");
        htmlBuilder.append("td { border: 1px solid #ddd; padding: 10px; vertical-align: middle; }");
        htmlBuilder.append("tr:nth-child(even) { background-color: #f2f2f2; }");
        htmlBuilder.append(".pass { color: green; font-weight: bold; }");
        htmlBuilder.append(".fail { color: red; font-weight: bold; }");
        // Fixed thumbnail size to prevent layout breakage
        htmlBuilder.append(".thumb { width: 150px; height: 100px; object-fit: cover; border: 1px solid #ccc; cursor: pointer; }");
        htmlBuilder.append("</style></head><body>");
        htmlBuilder.append("<h2>Execution Summary Table</h2>");
        htmlBuilder.append("<table>");
        htmlBuilder.append("<tr><th style='width: 50px;'>#</th><th>Test Case Name</th><th style='width: 100px;'>Status</th><th>Screenshot</th></tr>");
    }

    // Find the most recent AutomationSuite folder
    private static String getLatestScreenshotPath() {
        if (latestReportFolder != null) return latestReportFolder;

        File reportDir = new File("reports");
        if (reportDir.exists()) {
            // Find folders starting with "AutomationSuite_"
            File[] files = reportDir.listFiles((d, name) -> name.startsWith("AutomationSuite_"));
            if (files != null && files.length > 0) {
                // Sort by last modified (newest first)
                Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
                latestReportFolder = files[0].getName(); // Get the folder name e.g., "AutomationSuite_2026..."
                return latestReportFolder;
            }
        }
        return ""; // Fallback if no folder found
    }

    public static void addResult(String testName, String status, String screenshotName) {
        String statusClass = status.equalsIgnoreCase("PASS") ? "pass" : "fail";

        // Dynamic path: ./AutomationSuite_XXXXXX/screenshots-v3/Web chrome/image.png
        String folderName = getLatestScreenshotPath();
        String relativePath = "";

        if (!folderName.isEmpty()) {
            relativePath = "./" + folderName + "/screenshots-v3/Web chrome/" + screenshotName;
        } else {
            relativePath = "screenshots-v3/Web chrome/" + screenshotName; // Fallback
        }

        htmlBuilder.append("<tr>");
        htmlBuilder.append("<td>").append(testCaseCounter++).append("</td>");
        htmlBuilder.append("<td>").append(testName).append("</td>");
        htmlBuilder.append("<td class='").append(statusClass).append("'>").append(status).append("</td>");

        if (screenshotName != null && !screenshotName.isEmpty()) {
            htmlBuilder.append("<td>");
            htmlBuilder.append("<a href='").append(relativePath).append("' target='_blank'>");
            htmlBuilder.append("<img class='thumb' src='").append(relativePath).append("' alt='Click to Open'/>");
            htmlBuilder.append("</a></td>");
        } else {
            htmlBuilder.append("<td>No Image</td>");
        }
        htmlBuilder.append("</tr>");
    }

    public static void saveReport(String outputDirectory) {
        StringBuilder finalOutput = new StringBuilder(htmlBuilder);
        finalOutput.append("</table></body></html>");

        File reportDir = new File(outputDirectory);
        if (!reportDir.exists()) reportDir.mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputDirectory + "/SummaryTable.html"))) {
            writer.write(finalOutput.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}