package io.github.lightweighteditor;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

public class SearchController {
    private MainWindow mainWindow;
    private Stage searchStage;
    
    // Search state
    private String currentSearchTerm = "";
    private int lastFoundIndex = -1;
    private boolean caseSensitive = false;
    
    // UI Components
    private TextField searchField;
    private CheckBox caseSensitiveBox;
    private Label statusLabel;
    
    public SearchController(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }
    
    private RSyntaxTextArea getTextArea() {
        // Get textArea fresh each time to avoid null issues
        return mainWindow.getTextArea();
    }
    
    public void showSearchDialog() {
        if (searchStage != null && searchStage.isShowing()) {
            searchStage.toFront();
            searchField.requestFocus();
            return;
        }
        
        createSearchDialog();
        searchStage.show();
    }
    
    private void createSearchDialog() {
        searchStage = new Stage();
        searchStage.initModality(Modality.NONE);
        searchStage.setTitle("Find");
        searchStage.initOwner(mainWindow.getStage());
        
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(15));
        
        // Search field
        HBox searchBox = new HBox(10);
        searchBox.getChildren().addAll(new Label("Find:"), 
            searchField = new TextField());
        searchField.setPrefWidth(200);
        
        // Options
        caseSensitiveBox = new CheckBox("Case sensitive");
        
        // Buttons
        HBox buttonBox = new HBox(10);
        Button findNextButton = new Button("Find Next");
        Button closeButton = new Button("Close");
        buttonBox.getChildren().addAll(findNextButton, closeButton);
        
        // Status
        statusLabel = new Label(" ");
        statusLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");
        
        mainLayout.getChildren().addAll(searchBox, caseSensitiveBox, buttonBox, statusLabel);
        
        // Event handlers
        findNextButton.setOnAction(e -> findNext());
        closeButton.setOnAction(e -> searchStage.close());
        
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                findNext();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                searchStage.close();
            }
        });
        
        // Reset search when text changes
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.equals(currentSearchTerm)) {
                lastFoundIndex = -1;
                statusLabel.setText(" ");
            }
        });
        
        caseSensitiveBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            caseSensitive = newVal;
            lastFoundIndex = -1;
        });
        
        Scene scene = new Scene(mainLayout);
        searchStage.setScene(scene);
        searchStage.setResizable(false);
        
        // Pre-populate with selected text and focus
        Platform.runLater(() -> {
            searchField.requestFocus();
        });
    }
    
    private void findNext() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            statusLabel.setText("Enter text to search");
            return;
        }
        
        currentSearchTerm = searchTerm;
        caseSensitive = caseSensitiveBox.isSelected();
        
        // Use Swing EDT to access the text area (as currently on javaFX thread)
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                RSyntaxTextArea textArea = getTextArea();
                if (textArea == null) {
                    Platform.runLater(() -> updateStatus("Text editor not ready"));
                    return;
                }
                
                String text = textArea.getText();
                if (text == null || text.isEmpty()) {
                    Platform.runLater(() -> updateStatus("Document is empty"));
                    return;
                }
                
                String searchText = caseSensitive ? text : text.toLowerCase();
                String searchFor = caseSensitive ? searchTerm : searchTerm.toLowerCase();
                
                // Start searching from current position
                int startPos = lastFoundIndex + 1;
                if (startPos >= text.length()) {
                    startPos = 0; // Wrap around
                }
                
                int foundIndex = searchText.indexOf(searchFor, startPos);
                
                // If not found from current position, try from beginning
                if (foundIndex == -1 && startPos > 0) {
                    foundIndex = searchText.indexOf(searchFor, 0);
                }
                
                if (foundIndex != -1) {
                    lastFoundIndex = foundIndex;
                    final int searchLength = searchTerm.length();
                    
                    // Highlight the found text
                    textArea.setSelectionStart(foundIndex);
                    textArea.setSelectionEnd(foundIndex + searchLength);
                    
                    // Ensure visibility
                    textArea.requestFocusInWindow();
                    textArea.getCaret().setSelectionVisible(true);
                    
                    // Scroll to selection
                    try {
                        textArea.setCaretPosition(foundIndex);
                        textArea.getCaret().setDot(foundIndex);
                        textArea.getCaret().moveDot(foundIndex + searchLength);
                    } catch (Exception e) {
                        // Ignore caret positioning errors
                    }
                    
                    Platform.runLater(() -> updateStatus("Found"));
                } else {
                    lastFoundIndex = -1;
                    Platform.runLater(() -> updateStatus("Not found"));
                }
            } catch (Exception e) {
                Platform.runLater(() -> updateStatus("Search error: " + e.getMessage()));
            }
        });
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
        if ("Found".equals(message)) {
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-size: 11px;");
        } else if ("Not found".equals(message)) {
            statusLabel.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        } else {
            statusLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");
        }
    }
    
    public void quickFindNext() {
        if (searchStage != null && searchStage.isShowing()) {
            findNext();
        } else if (!currentSearchTerm.isEmpty()) {
            findNext();
        } else {
            showSearchDialog();
        }
    }

    // Getters for searchField, caseSensitiveBox (JUnit testing
    public TextField getSearchField() {
        return searchField;
    }
    public CheckBox getCaseSensitiveBox() {
        return caseSensitiveBox;
    }

}