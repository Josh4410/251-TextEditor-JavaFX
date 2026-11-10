package io.github.lightweighteditor;


import javafx.stage.FileChooser;
import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;

import javax.swing.*;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;


import static io.github.lightweighteditor.SyntaxHighlight.syntaxConstant;

/***
 * File Manager Class.
 * Handles UI related interactions and logic with opening, saving, exporting and displaying files.
 * Works closely with FileIO class which deals with backend file input/output, MainWindow and WebviewWindow classes
 * to display file content.
 */
public class FileManager {
    private MainWindow window;
    private FileIO fileIO;
    private WebviewWindow webviewWindow;
    // include hashset of supported file types
    private static HashSet<String> allowedFiles = new HashSet<>(Arrays.asList("c", "cpp", "cs", "java", "py",
            "html", "js", "xml", "yaml", "md", "txt", "rtf",  "odt", "h", "hpp", "rs"));



    public FileManager(MainWindow window) {
        this.window = window;
        this.fileIO = new FileIO();
        webviewWindow = new WebviewWindow();
    }



    private File chooseFile(boolean openFile) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open File");
        File file = null;
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text File", "*.txt"),
                new FileChooser.ExtensionFilter("CPP File", "*.cpp"),
                new FileChooser.ExtensionFilter("Java File", "*.java"),
                new FileChooser.ExtensionFilter("XML File", "*.xml"),
                new FileChooser.ExtensionFilter("Python File", "*.py"),
                new FileChooser.ExtensionFilter("HTML File", "*.html"),
                new FileChooser.ExtensionFilter("C File", "*.c"),
                new FileChooser.ExtensionFilter("JavaScript File", "*.js"),
                new FileChooser.ExtensionFilter("Rich Text Format File", "*.rtf"),
                new FileChooser.ExtensionFilter("OpenDocument Text ", "*.odt"),
                new FileChooser.ExtensionFilter("MD Format File", "*.md"),
                new FileChooser.ExtensionFilter("C# Format File", "*.cs"),
                new FileChooser.ExtensionFilter("C Header file", "*.h"),
                new FileChooser.ExtensionFilter("C++ Header file", "*.hpp"),
                new FileChooser.ExtensionFilter("Rust file", "*.rs"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        fileChooser.setSelectedExtensionFilter(
                fileChooser.getExtensionFilters().get(fileChooser.getExtensionFilters().size() - 1)
        );
        if (openFile){
            file = fileChooser.showOpenDialog(window.getStage());
        } else {
            file = fileChooser.showSaveDialog(window.getStage());
        }

        return file;

    }

    public void saveFile(){
        if (window.getCurrentFile() != null) {
            String fileName = window.getCurrentFile().getName().toLowerCase();
            if (fileName.endsWith(".odt") ||
                    fileName.endsWith(".rtf")) {
                window.showErrorDialog("Unable to save RTF and ODT Files");
                return;
            }
        }

        if (window.getCurrentFile() == null) {
            saveAsFile();
        } else {
            try{
                fileIO.saveToFile(window.getCurrentFile(), window.getTextArea().getText());
            } catch(Exception ex){
                window.showErrorDialog("Error saving file" + ex.getMessage());
                return;
            }
            window.setModified(false);
            window.showInfoDialog("File saved!");
        }
    }

    /**
     * Allows user to save a file, select its name, location + type (text or source code).
     * Must be used for new text/source code files
     */
    public void saveAsFile() {
        if (window.getCurrentFile() != null) {
            String fileName = window.getCurrentFile().getName().toLowerCase();
            if (fileName.endsWith(".odt") ||
                    fileName.endsWith(".rtf")) {
                window.showErrorDialog("Unable to save RTF and ODT Files");
                return; // odt and rtf are read only hence exit method
            }
        }

        File file = chooseFile(false);
        if (file == null) { return;}
        String fileName = file.getName();
        String fileExtension = null;
        if (fileName.contains(".")) {
            fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1);
        }

        if ( file.isDirectory() ||fileExtension == null || !allowedFiles.contains(fileExtension.toLowerCase())) {
            window.showErrorDialog("Invalid Type Extension Selected, will save as .txt file");
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            fileExtension = "txt"; // default to .txt
        }

        String text = window.getTextArea().getText();
        try{
            fileIO.saveToFile(file, text);
        } catch (Exception e) {
            window.showErrorDialog("Error saving File" + e.getMessage());
            return;
        }

        if (!fileExtension.equalsIgnoreCase("txt")) {
            applyTextToEditor(window.getTextArea().getText(), file);
        } else {
            window.setCurrentFile(file);
            window.updateTitle();
        }

        window.setModified(false);
        window.showInfoDialog("Saved File Successfully");
    }

    /**
     * Saves plain text and source code files to PDF.
     */
    public void saveToPDF(){
        if (window.getCurrentFile() != null) {
            if (window.getCurrentFile().getName().toLowerCase().endsWith(".rtf")
                    || window.getCurrentFile().getName().toLowerCase().endsWith(".odt")) {
                window.showErrorDialog("Unable to save RTF and ODT Files as PDF files");
                return;
            }
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(window.getStage());
        if (file == null) {
            return;
        }
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }
        String text = window.getTextArea().getText();
        try {
            fileIO.saveToPDF(file, text);
        } catch (Exception e) {
            window.showErrorDialog("Error exporting to PDF" + e.getMessage());
        }
    }


    /**
     * Prompts user to select and open supported file types.
     */

    public void openFile(){
        if (!window.checkUnsavedChanges()) return;

        File file = chooseFile(true);
        if (file == null) {
            return;
        }

        String fileName = file.getName().toLowerCase();
        String fileExtension = null;
        if (fileName.contains(".")) {
            fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1);
        }

        if (!allowedFiles.contains(fileExtension)) {
            window.showErrorDialog("Invalid File Format");
            return;
        }
        String textContent = null;

        try {
            textContent = fileIO.getTextFromFile(file);
        } catch (Exception e) {
            window.showErrorDialog("Error reading Text From File" + e.getMessage());
        }

        if (textContent == null) {
            return;
        }

        if (webviewWindow != null) {
            webviewWindow.closeWindow();
        }

        if (fileExtension.equalsIgnoreCase("odt") || fileExtension.equalsIgnoreCase("rtf")) {
            SwingUtilities.invokeLater(() -> { // must run on swing EDT
                window.getTextArea().setText("Please view in Document Viewer.\n" +
                        "Note: ODT and RTF files are READ ONLY. No changes are permitted.\n" +
                        "Basic formatting (such as bold, italics, headers) are supported however images," +
                        "tables may not display in their intended format.\n" +
                        "Please use the Search, Select All, Copy, Print and Find buttons in the Document Viewer" +
                        " window NOT in the main window ");
                    });
            window.setCurrentFile(file);
            window.setModified(false);
            webviewWindow.display(textContent); // display HTML string in web view window
        }  else {
            applyTextToEditor(textContent, file);
        }


    }

    /**
     * Updates RSyntaxArea with text (passed as a string) from opened file.
     * Has to be performed on the Swing EDT
     * @param textContent
     * @param file
     */

    private void applyTextToEditor(String textContent, File file) {
        final String text = textContent;
        final File myFile = file;

        SwingUtilities.invokeLater(() -> { // as dealing with RSyntaxArea must run on swing EDT

            window.getTextArea().setCodeFoldingEnabled(false);
            window.getTextArea().setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
            window.getTextArea().setText("");

            window.getTextArea().setDocument(new RSyntaxDocument(syntaxConstant(myFile)));
            window.getTextArea().setSyntaxEditingStyle(syntaxConstant(myFile));
            window.getTextArea().setText(text);
            window.getTextArea().setCaretPosition(0);
            window.getTextArea().discardAllEdits();
            window.getTextArea().setCodeFoldingEnabled(true);
            window.documentChangeTracker();
            javafx.application.Platform.runLater(() -> {
                window.setCurrentFile(myFile);
                window.setModified(false);
                window.updateTitle();
            });

        });
    }



}
