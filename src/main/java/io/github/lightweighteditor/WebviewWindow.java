package io.github.lightweighteditor;

import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.scene.web.WebView;


/***
 * WebviewWindow class is responsible for creating a javaFX webview window which can be used to display HTML
 * content in a separate window.
 * Is primarily used to display RTF and ODT documents (as alllows formatting to
 * be preserved rather than just displaying unformatted plain text), however can be expanded to display any form of HTML/CSS
 * content.
 * Has separate print and search functions as prior classes not compatible with webview (used for rendering content)
 * and only compatible with ODT/RTF files which are converted to HTML to show.
 */


public class WebviewWindow {
    private MainWindow window;
    private WebView webView;
    private Stage stage;

    // Constructor
    public WebviewWindow(){
        stage = new Stage();

        webView = new WebView();
        ToolBar toolBar = createToolbar();
        Scene scene  = new Scene(new BorderPane(webView, toolBar, null, null, null), 800, 800);
        //Scene scene = new Scene(webView, 800,800);
        stage.setTitle("Document Viewer READ ONLY");
        stage.setScene(scene);
        stage.setResizable(true);

    }

    /**
     * Creates Tool Bar with close, select All, copy, search and print features.
     * @return
     */
    private ToolBar createToolbar(){
        ToolBar toolbar = new ToolBar();
        Button closeButton = new Button("Close");
        Button selectButton = new Button("Select All");
        Button copyButton = new Button("Copy");

        Button printButton = new Button("Print");

        TextField searchField = new TextField();
        searchField.setPromptText("Search");
        Button findButton = new Button("Find");
        Label findInfo = new Label("Click find again to jump the next match (if it exists)");

        toolbar.getItems().addAll(
                closeButton, selectButton, copyButton, printButton, new Separator(), searchField,
                findButton, findInfo);

        closeButton.setOnAction(e -> {
            stage.close();
        });
        selectButton.setOnAction(e -> {
            webView.getEngine().executeScript("document.execCommand(\"selectAll\");");

        });

        copyButton.setOnAction(e -> {
           Object select = webView.getEngine().executeScript("window.getSelection().toString()");
           String text;
           if (select == null) {
               text = "";
           } else {
               text = select.toString();
           }
           ClipboardContent content = new ClipboardContent();
           content.putString(text);
           Clipboard.getSystemClipboard().setContent(content);
        });

        findButton.setOnAction(e -> {
            // Relies on using JavaScript (using WebEngine) to handle search functionality.
            // This is separate from the main searchcontroller functionality.
            String findText = searchField.getText();
            if (findText != null && !findText.isEmpty()) {
                // escape \ and ' used so that string provided to JS window.find() method is safe/doesn't error.
                String temp = findText.replace("\\", "\\\\").replace("'", "\\");
                // uses window.find() JS method
                try{
                    webView.getEngine().executeScript("window.find('"+  temp+"', false, false, true, false, true, false);");

                } catch (Exception ex){
                    // prevents whole application failing if exceptions from window.find().
                    System.err.println("Failed Search/invalid input" + ex.getMessage());
                }

            }
        });

        printButton.setOnAction(e -> {
            try {
                javafx.print.PrinterJob printerJob = PrinterJob.createPrinterJob();
                if (printerJob != null){
                    boolean proceed = printerJob.showPrintDialog(stage);
                    if (proceed){
                        //uses WebKits print method for printing
                        webView.getEngine().print(printerJob);
                        printerJob.endJob();
                    }
                }
            } catch (Exception ex){
                // catch any exceptions to prevent program from failing
                System.err.println("Error printing" + ex.getMessage());
                window.showErrorDialog("Error printing" + ex.getMessage());
            }
        });

        return toolbar;
    }



    /**
     * Displays HTML content in webview window.
     * @param html String formatted in HTML style
     */
    public void display(String html){
        webView.getEngine().loadContent(html, "text/html");
        stage.show();
    }

    /**
     * Allows user to close window
     */
    public void closeWindow(){
        stage.close();
    }




}
