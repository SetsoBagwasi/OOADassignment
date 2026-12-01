package bank.view;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.model.Role;
import bank.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * The main window after login. Which tabs appear depends on the role, but every action is
 * still checked again by the controllers, so hiding a tab is a convenience and not the security.
 */
public class MainView {

    private final BorderPane root = new BorderPane();

    public MainView(User user, LoginController loginController, CustomerController customerController,
                    AccountController accountController, Runnable onLoggedOut) {
        Label title = new Label("CSE202 Banking System");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label who = new Label(user.getUsername() + " (" + user.getRole() + ")");
        Button logoutButton = new Button("Log out");
        logoutButton.setOnAction(event -> {
            loginController.logout();
            onLoggedOut.run();
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, spacer, who, logoutButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setStyle("-fx-background-color: #eceff1;");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        if (user.getRole() == Role.CUSTOMER) {
            int ownId = user.getCustomer().getCustomerId();
            tabs.getTabs().add(new Tab("My accounts", new AccountView(accountController, ownId).getRoot()));
        } else {
            CustomerView customerView = new CustomerView(customerController);
            AccountView accountView = new AccountView(accountController, customerController);
            Tab customersTab = new Tab("Customers", customerView.getRoot());
            Tab accountsTab = new Tab("Accounts", accountView.getRoot());
            customersTab.setOnSelectionChanged(event -> {
                if (customersTab.isSelected()) {
                    customerView.refresh();
                }
            });
            accountsTab.setOnSelectionChanged(event -> {
                if (accountsTab.isSelected()) {
                    accountView.refresh();
                }
            });
            tabs.getTabs().add(customersTab);
            tabs.getTabs().add(accountsTab);
            if (user.getRole() == Role.ADMINISTRATOR) {
                tabs.getTabs().add(new Tab("Interest", new InterestView(accountController).getRoot()));
            }
        }

        root.setTop(header);
        root.setCenter(tabs);
    }

    public Parent getRoot() {
        return root;
    }
}
