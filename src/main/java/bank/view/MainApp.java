package bank.view;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.controller.Session;
import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.Database;
import bank.dao.JdbcAccountDAO;
import bank.dao.JdbcCustomerDAO;
import bank.dao.JdbcUserDAO;
import bank.dao.SampleData;
import bank.dao.UserDAO;
import bank.model.User;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Starts the application and connects the layers: database, DAOs, controllers and views.
 * Layers only talk downwards: View, then Controller, then Model and DAO, then Database.
 */
public class MainApp extends Application {

    private Database database;
    private Stage stage;
    private LoginController loginController;
    private CustomerController customerController;
    private AccountController accountController;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        database = Database.fromConfig();

        CustomerDAO customers = new JdbcCustomerDAO(database);
        AccountDAO accounts = new JdbcAccountDAO(database);
        UserDAO users = new JdbcUserDAO(database);
        if (SampleData.seedIfEmpty(customers, accounts, users)) {
            System.out.println("Empty database: sample data was added (see README for the demo logins).");
        }

        Session session = new Session();
        loginController = new LoginController(users, session);
        customerController = new CustomerController(customers, users, session);
        accountController = new AccountController(customers, accounts, session);

        stage.setTitle("CSE202 Banking System");
        showLogin();
        stage.show();
    }

    /** Loads the login page that was designed in Scene Builder (src/main/resources/bank/view/login.fxml). */
    private void showLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bank/view/login.fxml"));
            Parent root = loader.load();
            LoginFxController screen = loader.getController();
            screen.init(loginController, this::showMain);
            stage.setScene(new Scene(root, 440, 360));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load login.fxml", e);
        }
    }

    /** Loads the dashboard designed in Scene Builder (dashboard.fxml). */
    private void showMain(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bank/view/dashboard.fxml"));
            Parent root = loader.load();
            DashboardController screen = loader.getController();
            screen.init(user, loginController, accountController,
                    () -> showFullView(user), this::showLogin);
            stage.setScene(new Scene(root, 900, 600));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load dashboard.fxml", e);
        }
    }

    /** The code-built management screen (customers, accounts, interest) for staff. */
    private void showFullView(User user) {
        MainView view = new MainView(user, loginController, customerController, accountController, this::showLogin);
        stage.setScene(new Scene(view.getRoot(), 1040, 700));
    }

    @Override
    public void stop() {
        if (database != null) {
            database.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
