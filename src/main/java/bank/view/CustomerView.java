package bank.view;

import bank.controller.BankException;
import bank.controller.CustomerController;
import bank.model.Customer;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Staff screen: register customers, create their logins and list them. No business logic. */
public class CustomerView {

    private final CustomerController controller;
    private final HBox root = new HBox(16);

    private final TextField firstNameField = new TextField();
    private final TextField surnameField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField idNumberField = new TextField();
    private final Label registerMessage = new Label();

    private final TextField loginUsernameField = new TextField();
    private final PasswordField loginPasswordField = new PasswordField();
    private final Label loginMessage = new Label();

    private final TableView<Customer> table = new TableView<>();

    public CustomerView(CustomerController controller) {
        this.controller = controller;
        root.setPadding(new Insets(16));
        root.getChildren().add(buildFormsColumn());
        root.getChildren().add(buildTableColumn());
        refresh();
    }

    public Parent getRoot() {
        return root;
    }

    /** Reloads the customer list from the controller. */
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(controller.listCustomers()));
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private VBox buildFormsColumn() {
        GridPane register = new GridPane();
        register.setHgap(8);
        register.setVgap(8);
        register.setPadding(new Insets(8));
        addRow(register, 0, "First name", firstNameField);
        addRow(register, 1, "Surname", surnameField);
        addRow(register, 2, "Address", addressField);
        addRow(register, 3, "Phone", phoneField);
        addRow(register, 4, "Email", emailField);
        addRow(register, 5, "ID number", idNumberField);

        Button registerButton = new Button("Register customer");
        registerButton.setOnAction(event -> onRegister());
        register.add(registerButton, 1, 6);
        register.add(registerMessage, 0, 7, 2, 1);
        registerMessage.setWrapText(true);

        TitledPane registerPane = new TitledPane("Register a new customer", register);
        registerPane.setCollapsible(false);

        GridPane login = new GridPane();
        login.setHgap(8);
        login.setVgap(8);
        login.setPadding(new Insets(8));
        loginUsernameField.setPromptText("Username");
        loginPasswordField.setPromptText("At least 6 characters");
        addRow(login, 0, "Username", loginUsernameField);
        addRow(login, 1, "Password", loginPasswordField);
        Button loginButton = new Button("Create login for selected customer");
        loginButton.setOnAction(event -> onCreateLogin());
        login.add(loginButton, 0, 2, 2, 1);
        login.add(loginMessage, 0, 3, 2, 1);
        loginMessage.setWrapText(true);

        TitledPane loginPane = new TitledPane("Customer login", login);
        loginPane.setCollapsible(false);

        VBox column = new VBox(12, registerPane, loginPane);
        column.setPrefWidth(340);
        return column;
    }

    private VBox buildTableColumn() {
        Label heading = new Label("Customers");
        heading.setStyle(Dialogs.HEADING_STYLE);

        TableColumn<Customer, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCustomerId())));
        TableColumn<Customer, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameColumn.setPrefWidth(160);
        TableColumn<Customer, String> idNumberColumn = new TableColumn<>("ID number");
        idNumberColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdNumber()));
        TableColumn<Customer, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        TableColumn<Customer, String> addressColumn = new TableColumn<>("Address");
        addressColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));
        addressColumn.setPrefWidth(180);
        TableColumn<Customer, String> accountsColumn = new TableColumn<>("Accounts");
        accountsColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAccounts().size())));

        table.getColumns().add(idColumn);
        table.getColumns().add(nameColumn);
        table.getColumns().add(idNumberColumn);
        table.getColumns().add(phoneColumn);
        table.getColumns().add(addressColumn);
        table.getColumns().add(accountsColumn);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refresh());

        VBox column = new VBox(8, heading, table, refreshButton);
        HBox.setHgrow(column, Priority.ALWAYS);
        return column;
    }

    private void onRegister() {
        try {
            Customer customer = controller.registerCustomer(firstNameField.getText(), surnameField.getText(),
                    addressField.getText(), phoneField.getText(), emailField.getText(), idNumberField.getText());
            registerMessage.setStyle("-fx-text-fill: #1b5e20;");
            registerMessage.setText("Registered " + customer.getFullName() + " (customer " + customer.getCustomerId() + ").");
            firstNameField.clear();
            surnameField.clear();
            addressField.clear();
            phoneField.clear();
            emailField.clear();
            idNumberField.clear();
            refresh();
        } catch (BankException e) {
            registerMessage.setStyle("-fx-text-fill: #b00020;");
            registerMessage.setText(e.getMessage());
        }
    }

    private void onCreateLogin() {
        Customer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            loginMessage.setStyle("-fx-text-fill: #b00020;");
            loginMessage.setText("Select a customer in the table first.");
            return;
        }
        try {
            controller.createCustomerLogin(selected.getCustomerId(), loginUsernameField.getText(),
                    loginPasswordField.getText());
            loginMessage.setStyle("-fx-text-fill: #1b5e20;");
            loginMessage.setText("Login created for " + selected.getFullName() + ".");
            loginUsernameField.clear();
            loginPasswordField.clear();
        } catch (BankException e) {
            loginMessage.setStyle("-fx-text-fill: #b00020;");
            loginMessage.setText(e.getMessage());
        }
    }

    private static void addRow(GridPane grid, int row, String label, TextField field) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
    }
}
