package io.github.lightweighteditor;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.swing.*;

/***
 * Class responsible for making a window to show configuration options.
 * Allows user to change font size and select a theme for the text editor.
 */
public class ConfigurationWindow {
    private MainWindow mainWindow;
    private final Stage stage;

    private Button cancelButton;
    private Button applyButton;
    private Label changeFontSizeLabel, changeTheme;
    private ComboBox<Integer> changeFontSizeBox;
    private ComboBox<String> changeThemeBox;


    public ConfigurationWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        stage = new Stage();
        stage.setTitle("Configuration Window");
        stage.setWidth(500);
        stage.setHeight(300);
        stage.setResizable(true);
        stage.initOwner(mainWindow.getStage());
        stage.initModality(Modality.WINDOW_MODAL);

        createUIComponents();
        setActions();

        stage.show();
    }

    /***
     * Creates the UI layout fpr the window.
     */
    private void createUIComponents() {

        cancelButton = new Button("Exit");
        applyButton = new Button("Apply Changes");

        changeFontSizeLabel = new Label("Change Font Size");
        changeTheme = new Label("Change Theme");

        changeThemeBox = new ComboBox<>();
        changeThemeBox.getItems().addAll(
                "Dark Mode", "Light Mode/Default", "Slate Mode"
                ,"Pastel Yellow" , "Sky Blue" , "Mint Green"
        );
        changeThemeBox.setPromptText("Select a Theme");

        changeFontSizeBox = new ComboBox<>();
        for (int i = 6; i <= 72; i++) {
            changeFontSizeBox.getItems().add(i);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setAlignment(Pos.TOP_LEFT);

        ColumnConstraints columnConstraints = new ColumnConstraints();
        columnConstraints.setMinWidth(Region.USE_PREF_SIZE);
        columnConstraints.setHgrow(Priority.NEVER);
        ColumnConstraints columnConstraints1 = new ColumnConstraints();
        columnConstraints1.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(columnConstraints, columnConstraints1);
        grid.addRow(0, changeFontSizeLabel, changeFontSizeBox);
        grid.addRow(1, changeTheme, changeThemeBox);

        GridPane.setHgrow(changeFontSizeBox, Priority.ALWAYS);
        GridPane.setHgrow(changeThemeBox, Priority.ALWAYS);



        HBox buttons = new HBox(12, applyButton, cancelButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        VBox vBox = new VBox(18, grid, buttons);

        vBox.setPadding(new Insets(16));
        Scene scene = new Scene(vBox);
        stage.setScene(scene);
    }


    /***
     * Deals with the logic/actions of UI components (buttons).
     * Works with both the MainWindow class and Configurations class to achieve desired UI
     * changes.
     */
    private void setActions(){
        // event handler for apply button. Applies user selected font and theme changes.
        applyButton.setOnAction(e -> {
            String theme = changeThemeBox.getValue();
            String fileName = changeTheme(theme);
            Integer fontSize = changeFontSizeBox.getValue();

            if (fontSize == null && fileName == null) {
                return;
            }

            if (fontSize != null && fileName == null) {
                // as setFont is an RSyntaxArea method must apply on the swing EDT other undefined behaviour
                SwingUtilities.invokeLater(() -> {
                    mainWindow.getTextArea().setFont(mainWindow.getTextArea().getFont().deriveFont((float) fontSize));
                });
                return;
            }

            if (fileName == null) return;

            try {
                mainWindow.getConfiguration().readConfig(fileName);
                mainWindow.getConfiguration().setConfigurations(mainWindow.getTextArea());
                if (fontSize != null) {
                    // must invoke any RSyntaxArea methods in swing EDT not current FX thread
                    SwingUtilities.invokeLater(() -> {
                        mainWindow.getTextArea().setFont(mainWindow.getTextArea().getFont().deriveFont((float) fontSize));
                    });
                }

            } catch (Exception exp) {
                    mainWindow.showErrorDialog("Unable to load configuration file" + exp.getMessage());


            }
            stage.close();

        });

        cancelButton.setOnAction(e -> {
            stage.close();
        });
    }

    /***
     * Returns file name for the selected theme.
     * @param theme
     * @return
     */
    public String changeTheme(String theme) {
        if (theme == null) { return null;}
        String fileName = null;
        fileName = switch (theme){
            case "Light Mode/Default" -> "config.yml";
            case "Dark Mode" -> "darkmode.yml";
            case "Slate Mode" -> "slate.yml";
            case "Pastel Yellow" -> "pastelyellow.yml";
            case "Sky Blue" -> "skyblue.yml";
            case "Mint Green" -> "mintgreen.yml";
            default -> null;

        };
        return fileName;
    }

}
