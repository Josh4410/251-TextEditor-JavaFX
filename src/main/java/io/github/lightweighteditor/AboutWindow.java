package io.github.lightweighteditor;
import javafx.scene.control.Alert;

public class AboutWindow {
    public void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Basic Text Editor with Syntax Highlighting");
        alert.showAndWait();
    }
}