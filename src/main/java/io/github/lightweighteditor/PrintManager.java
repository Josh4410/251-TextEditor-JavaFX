package io.github.lightweighteditor;

import javafx.print.PrinterJob;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;




public class PrintManager {
    private MainWindow window;

    public PrintManager(MainWindow window) {
        this.window = window;
    }

    public void printDocument() {
        try {
            // create a "print job"
            PrinterJob printerJob = PrinterJob.createPrinterJob();
            if (printerJob == null) {
                window.showErrorDialog("Unable to create print job. Please ensure a printer is installed and available.");
                return;
            }

            //   print dialog
            boolean proceed;
            boolean isMac = false;
            String OS = System.getProperty("os.name").toLowerCase();
            if (OS.contains("mac")) isMac = true;

            if (isMac){
                proceed = printerJob.showPrintDialog(null);
            } else {
                proceed = printerJob.showPrintDialog(window.getStage());
            }

            if (!proceed) {
                printerJob.endJob();
                return; // User cancelled
            }

            //Create a Text node with the content for printing
            Text printText = new Text();
            printText.setText(createPrintableText());
            printText.setFont(Font.font("Courier New", 12));
            printText.setWrappingWidth(500); //set width for wrapping

            //rint the text
            boolean success = printerJob.printPage(printText);

            if (success) {
                printerJob.endJob();
                window.showInfoDialog("Document printed successfully!");
            } else {
               window. showErrorDialog("Printing failed. Please try again.");
            }

        } catch (Exception ex) {
            window.showErrorDialog("Error printing document: " + ex.getMessage());
        }
    }

    private String createPrintableText() {
        StringBuilder printContent = new StringBuilder();

        //header
        String fileName = window.getCurrentFile() != null ? window.getCurrentFile().getName() : "Untitled";
        String currentDateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        printContent.append(fileName).append("\n");
        printContent.append("Printed on: ").append(currentDateTime).append("\n");
        printContent.append("----------------------------------------\n\n");

        //content
        printContent.append(window.getTextArea().getText());

        return printContent.toString();
    }



}
