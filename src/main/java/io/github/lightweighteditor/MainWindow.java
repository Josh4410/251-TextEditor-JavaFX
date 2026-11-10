package io.github.lightweighteditor;

//java fx imports
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.Timeline;
import javafx.embed.swing.SwingNode;


import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.RTextScrollPane;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.io.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


import static org.fife.ui.rsyntaxtextarea.SyntaxConstants.SYNTAX_STYLE_NONE;

public class MainWindow {
    private Stage stage;
    private File currentFile;
    private volatile boolean isModified = false;
    private FileManager fileHandler;
    private AboutWindow aboutController;
    private PrintManager printManager;
    private FileIO getResourceFile; // FileIO object used to retrieve help.html file (MainWindow class doesn't otherwise communicate with fileIO)
    private Label dateTimeLabel;
    private Timeline timeline;
    private RSyntaxTextArea textArea;
    private Configurations config;
    private SearchController searchController;

    // dropdown menu items
    private MenuItem newItem, openItem, saveItem, saveAsItem, printItem, exitItem;
    private MenuItem cutItem, copyItem, pasteItem, insertDateItem, selectAllItem;
    private MenuItem aboutItem;
    private MenuItem changeAppearanceItem;
    private MenuItem helpItem;

    // Static list of all open windows. Used to track which ones have unchanged changes etc for close all windows.
    private static final List<MainWindow> openWindows = new ArrayList<>();

    public MainWindow(Stage stage) {
        this.stage = stage;
        this.fileHandler = new FileManager(this);
        this.aboutController = new AboutWindow();
        this.searchController = new SearchController(this);
        this.initializeGUI(stage);
        this.printManager = new PrintManager(this);
        this.getResourceFile = new FileIO();
        openWindows.add(this);


    }

    public void show(){
        stage.show();





    }


    /***
     * Creates and adds configurations for Swing Node used for RSyntaxTextArea (for syntax highlighting).
     * Runs on the Swing Event Dispatch Thread allowing thread safety.
     *
     * @param swingNode - the Swing Node that will hold the RSyntaxTextArea.
     */


    private void createAndSetSwingContent(final SwingNode swingNode) {
        // must create RSyntaxArea (Swing library) on the Swing Event Dispatch Thread not javaFX thread
        SwingUtilities.invokeLater((new Runnable() {
            @Override
            public void run() {
                textArea = new RSyntaxTextArea(20, 60);

                try{
                    config = new Configurations();
                } catch (Exception e) {
                    // revert to defaults
                    System.err.println("Unable to load configurations, revert to default ");
                    config = new Configurations(14, "Consolas", "#FAFAFA", "#2E2E2E", true, "#E6F2FA",
                            "#007ACC");
                }
                config.setConfigurations(textArea);
                textArea.setSyntaxEditingStyle(SYNTAX_STYLE_NONE);
                documentChangeTracker();
                //allows scrolling
                RTextScrollPane sp = new RTextScrollPane(textArea);
                swingNode.setContent(sp);
            }
        }));
    }


    /**
     * Tracks if any changes are made to the text area. Modifies the isModified field if this is the case.
     */
    public void documentChangeTracker(){
        textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { isModified = true; }
            @Override public void removeUpdate(DocumentEvent e) { isModified = true; }
            @Override public void changedUpdate(DocumentEvent e) { isModified = true; }
        });
    }

    /**
     * Initializes GUI for the texteditor window
     * @param stage
     */
    public void initializeGUI(Stage stage) {
        stage.setTitle("Text Editor");
        stage.setWidth(800);
        stage.setHeight(600);

        BorderPane root = new BorderPane();

        // Create SwingNode to allow RSyntaxArea usage -
        SwingNode swingNode = new SwingNode();
        createAndSetSwingContent(swingNode); // initializes Rsyntaxarea asynchronously on the swing EDT
        //wrap in stackpane to prevent gaps from appearing between the swingnode and menubar
        StackPane center = new StackPane(swingNode);
        center.setPadding(Insets.EMPTY);
        StackPane.setMargin(swingNode, Insets.EMPTY);
        root.setCenter(center);

        MenuBar menuBar = createMenuBar();
        menuBar.setUseSystemMenuBar(false);
        menuBar.setPadding(Insets.EMPTY);
        BorderPane.setMargin(menuBar, Insets.EMPTY);



        root.setTop(menuBar);

        stage.setScene(new Scene(root, 800, 600));

        // Handle close request
        stage.setOnCloseRequest(e -> {
            if (!checkUnsavedChanges()) {
                e.consume();
            } else {
                openWindows.remove(this);
            }
        });

        updateTitle();
    }


    /**
     * Creates menu bar + adds/sets event handlers.
     * @return
     */

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        //file Menu
        Menu fileMenu = new Menu("File");
        //new
        newItem = new MenuItem("New");
        newItem.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));
        newItem.setOnAction(e -> newFile());
        fileMenu.getItems().add(newItem);
        //open
        openItem = new MenuItem("Open");
        openItem.setAccelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN));
        openItem.setOnAction(e -> fileHandler.openFile());
        fileMenu.getItems().add(openItem);

        fileMenu.getItems().add(new SeparatorMenuItem()); //just separates items / groups

        //save file
        saveItem = new MenuItem("Save");
        saveItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN));
        saveItem.setOnAction(e -> fileHandler.saveFile());
        fileMenu.getItems().add(saveItem);

        //save as
        saveAsItem = new MenuItem("Save As...");
        saveAsItem.setAccelerator(new KeyCodeCombination(KeyCode.S,
                KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN));
        saveAsItem.setOnAction(e -> fileHandler.saveAsFile());
        fileMenu.getItems().add(saveAsItem);

        fileMenu.getItems().add(new SeparatorMenuItem()); //just separates items / groups

        //Print menu item
        printItem = new MenuItem("Print...");
        printItem.setAccelerator(new KeyCodeCombination(KeyCode.P, KeyCombination.CONTROL_DOWN));
        printItem.setOnAction(e -> printManager.printDocument());
        fileMenu.getItems().add(printItem);

        saveAsItem = new MenuItem("Save to PDF");
        saveAsItem.setAccelerator(new KeyCodeCombination(KeyCode.L,
                KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN));
        saveAsItem.setOnAction(e -> fileHandler.saveToPDF());
        fileMenu.getItems().add(saveAsItem);

        fileMenu.getItems().add(new SeparatorMenuItem()); //just separates items / groups

        exitItem = new MenuItem("Exit All Windows");
        exitItem.setOnAction(e -> {
            exitApplication();
        });
        fileMenu.getItems().add(exitItem);

        menuBar.getMenus().add(fileMenu);

        //Edit  Menu
        Menu editMenu = new Menu("Edit");

        cutItem = new MenuItem("Cut");
        cutItem.setAccelerator(new KeyCodeCombination(KeyCode.X, KeyCombination.CONTROL_DOWN));
        cutItem.setOnAction(e -> textArea.cut());
        editMenu.getItems().add(cutItem);

        copyItem = new MenuItem("Copy");
        copyItem.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copyItem.setOnAction(e -> textArea.copy()
        );


        editMenu.getItems().add(copyItem);




        pasteItem = new MenuItem("Paste");
        pasteItem.setAccelerator(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN));
        pasteItem.setOnAction(e -> textArea.paste());
        editMenu.getItems().add(pasteItem);

        editMenu.getItems().add(new SeparatorMenuItem());

        insertDateItem = new MenuItem("Insert Date");
        insertDateItem.setOnAction(e -> insertCurrentDate());
        editMenu.getItems().add(insertDateItem);

        editMenu.getItems().add(new SeparatorMenuItem());

        selectAllItem = new MenuItem("Select All");
        selectAllItem.setAccelerator(new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN));
        selectAllItem.setOnAction(e -> textArea.selectAll());
        editMenu.getItems().add(selectAllItem);

        editMenu.getItems().add(new SeparatorMenuItem());

        MenuItem findItem = new MenuItem("Find...");
        findItem.setAccelerator(new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN));
        findItem.setOnAction(e ->{
            if (currentFile != null) {
                if (currentFile.getName().endsWith(".rtf") || currentFile.getName().endsWith(".odt")) {
                    showErrorDialog("Please use search button in document viewer for rtf and odt files");
                    return;
                }
            }

            searchController.showSearchDialog();
        });
        editMenu.getItems().add(findItem);

        MenuItem findNextItem = new MenuItem("Find Next");
        findNextItem.setAccelerator(new KeyCodeCombination(KeyCode.F3));
        findNextItem.setOnAction(e -> searchController.quickFindNext());
        editMenu.getItems().add(findNextItem);

        menuBar.getMenus().add(editMenu);


        // View Menu
        Menu viewMenu = new Menu("View");
        changeAppearanceItem = new MenuItem("Appearance Settings" );
        changeAppearanceItem.setOnAction(e->{
            ConfigurationWindow configwindow = new ConfigurationWindow(this);
        });
        viewMenu.getItems().add(changeAppearanceItem);
        menuBar.getMenus().add(viewMenu);


        // Help Menu
        Menu helpMenu = new Menu("Help");
        aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> aboutController.showAbout());
        helpMenu.getItems().add(aboutItem);


        helpItem = new MenuItem("Help");
        helpItem.setOnAction(e -> {
            // Display HTML file in webview with information about application
            URL url = MainWindow.class.getResource("/help.html");
            if (url == null) {
                System.err.println("help.html resource file not found!");
                showErrorDialog("Error: help.html resource file not found!");
                return;
            }
            File help = new File(url.getFile());
            String text = null;
            try{
                text = getResourceFile.getTextFromFile(help);
            } catch (Exception exception){
                showErrorDialog("Error: File Formating Error!");
                System.err.println(exception.getMessage());
            }

            if (text != null) {
                WebviewWindow helpWindow = new WebviewWindow();
                helpWindow.display(text);
            }
        });
        helpMenu.getItems().add(helpItem);



        menuBar.getMenus().add(helpMenu);
        return menuBar;
    }

    /**
     * Inserts current date and time  to the top of the text field
     */
    private void insertCurrentDate() {
        SwingUtilities.invokeLater(() -> { // run on Swing EDT
            LocalDateTime date = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy, HH:mm");
            String formattedDate = date.format(formatter) + "\n";
            textArea.insert(formattedDate,0);

        });

        setModified(true); // Document has changed (time added). Has to occur on the javaFX thread
    }

    /**
     * Opens new window (used when user clicks New or Crtl N). Keeps pre-existing window open.
     */
    private void newFile() {
        Stage newStage = new Stage();
        MainWindow newWindow = new MainWindow(newStage);
        newWindow.show();
    }


    /**
     * Checks whether file modified and prompts uses to save prior to closing down the window and/or the whole
     * program. Will not prompt for read only files (ODT and RTF).
     * @return true/false
     */
    public boolean checkUnsavedChanges() {
        // if file is null can return true as there are no unsaved changes to check for.
        if (currentFile != null) {
            String fileName = currentFile.getName().toLowerCase();
            if (fileName.endsWith(".rtf") ||
                    fileName.endsWith(".odt")) {
                return true;
            }
        }


        if (isModified) {
            //file is modified prompt user to save changes, discard or cancel close event.
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("You have unsaved changes.");
            alert.setContentText("Do you want to save them?");

            ButtonType saveButton = new ButtonType("Save");
            ButtonType dontSaveButton = new ButtonType("Don't Save");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(saveButton, dontSaveButton, cancelButton);

            Optional<ButtonType> result = alert.showAndWait();

            if (result.get() == saveButton) {
                fileHandler.saveFile();
                return !isModified; //  true only if save was successful
            } else if (result.get() == cancelButton) {
                return false;
            } if (result.get() == dontSaveButton) {
                return true;
            }
        }
        return true; // means that it is okay to proceed with next action (closing a window/opening a new file)
    }


    /**
     * Functionality to completely terminate the whole programme (closing ALL open windows).
     * Checks if user has any unsaved changes on any text or source code files (not readonly ODT/RTF files)
     * on all open windows and prompts the user to save changes or cancel (and not exit the program).
     */
    private void exitApplication() {
        List<MainWindow> windows = openWindows;
        for (MainWindow window : windows) {
            if (window.isModified && !window.checkUnsavedChanges()) {
                return;
            }

        }
        Platform.exit();
        System.exit(0); // required for program to fully terminate on macOS

    }

    /**
     * Used to display Success alert - eg file saving etc.
     * @param message
     */
    public void showInfoDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Error message dialogue. Used with exceptions to alert user that an action was unsuccessful.
     * @param message
     */

    public void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Change state of boolean isModified. Used particularily after files are saved to indicate the file is now
     * unmodified.
     * @param modified
     */
    public void setModified(boolean modified) {
        this.isModified = modified;
        updateTitle();
    }


    public void updateTitle() {
        String title = "Text Editor";
        if (currentFile != null) {
            title += " - " + currentFile.getName();
        } else {
            title += " - Untitled";
        }
        if (isModified) {
            title += " *";
        }
        stage.setTitle(title);
    }

    // Getters and setters to be used by other classes (esp FileManager, Configurations and SearchController classes)
    public RSyntaxTextArea getTextArea() {
        return textArea;
    }

    public Stage getStage() {
        return stage;
    }

    public File getCurrentFile() {
        return currentFile;
    }

    public void setCurrentFile(File file) {
        this.currentFile = file;
    }

    public boolean isModified() {
        return isModified;
    }

    public Configurations getConfiguration() {
        return config;
    }


}
