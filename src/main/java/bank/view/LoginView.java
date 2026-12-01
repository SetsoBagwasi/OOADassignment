package bank.view;

import bank.controller.BankException;
import bank.controller.LoginController;
import bank.model.User;

import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** The login screen. It collects the username and password and shows the result. No business logic. */
public class LoginView {

    private final VBox root = new VBox(16);
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label messageLabel = new Label();

    public LoginView(LoginController controller, Consumer<User> onLoggedIn) {
        Label title = new Label("CSE202 Banking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label subtitle = new Label("Please log in");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Log in");
        loginButton.setDefaultButton(true);
        loginButton.setPrefWidth(120);

        messageLabel.setStyle("-fx-text-fill: #b00020;");
        messageLabel.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Username"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(passwordField, 1, 1);
        form.setAlignment(Pos.CENTER);

        loginButton.setOnAction(event -> {
            try {
                User user = controller.login(usernameField.getText(), passwordField.getText());
                passwordField.clear();
                messageLabel.setText("");
                onLoggedIn.accept(user);
            } catch (BankException e) {
                messageLabel.setText(e.getMessage());
                passwordField.clear();
            }
        });

        root.setPadding(new Insets(32));
        root.setAlignment(Pos.CENTER);
        root.getChildren().add(title);
        root.getChildren().add(subtitle);
        root.getChildren().add(form);
        root.getChildren().add(loginButton);
        root.getChildren().add(messageLabel);
    }

    public Parent getRoot() {
        return root;
    }
}
