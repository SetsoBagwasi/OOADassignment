package bank.view;

import javafx.scene.control.Alert;

/** Small helpers for showing messages. Boundary code only: it displays text and decides nothing. */
final class Dialogs {

    private Dialogs() {
    }

    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Something went wrong");
        alert.showAndWait();
    }

    static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** Style used for the heading of each screen. */
    static final String HEADING_STYLE = "-fx-font-size: 16px; -fx-font-weight: bold;";
}
