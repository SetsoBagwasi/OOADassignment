package bank.view;

import bank.controller.BankException;
import bank.controller.LoginController;
import bank.model.User;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * The FXML controller of login.fxml. It is part of the view layer: it reads the two fields,
 * hands the text to bank.controller.LoginController and shows the result. No business logic.
 *
 * (Two different "controllers": this class belongs to the screen, LoginController belongs to the
 * application logic. This class only forwards to it.)
 */
public class LoginFxController {

    // These names must match the fx:id values set in Scene Builder.
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label messageLabel;

    private LoginController loginController;
    private Consumer<User> onLoggedIn;

    /** Called by MainApp right after the FXML file is loaded. */
    public void init(LoginController loginController, Consumer<User> onLoggedIn) {
        this.loginController = loginController;
        this.onLoggedIn = onLoggedIn;
    }

    /** Runs when the Log in button is clicked or Enter is pressed (the button is the default button). */
    @FXML
    private void handleLogin() {
        try {
            User user = loginController.login(usernameField.getText(), passwordField.getText());
            passwordField.clear();
            messageLabel.setText("");
            onLoggedIn.accept(user);
        } catch (BankException e) {
            messageLabel.setText(e.getMessage());
            passwordField.clear();
        }
    }
}
