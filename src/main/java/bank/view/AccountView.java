package bank.view;

import bank.controller.AccountController;
import bank.controller.BankException;
import bank.controller.CustomerController;
import bank.model.Account;
import bank.model.Customer;
import bank.model.Transaction;

import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Account screen: pick a customer (staff) or use your own accounts (customer), open accounts,
 * deposit, withdraw and read the transaction history. It only shows what the controllers return.
 */
public class AccountView {

    private final AccountController accountController;
    private final CustomerController customerController;
    private final boolean staffMode;
    private final int fixedCustomerId;

    private final VBox root = new VBox(12);
    private final ComboBox<Customer> customerBox = new ComboBox<>();
    private final TableView<Account> accountTable = new TableView<>();
    private final ListView<String> historyList = new ListView<>();
    private final Label balanceLabel = new Label("Select an account");
    private final TextField amountField = new TextField();
    private final Label transactionMessage = new Label();

    private final ChoiceBox<String> typeBox = new ChoiceBox<>(
            FXCollections.observableArrayList("Savings", "Investment", "Cheque"));
    private final TextField branchField = new TextField("Main Mall");
    private final TextField openingDepositField = new TextField();
    private final TextField employerNameField = new TextField();
    private final TextField employerAddressField = new TextField();
    private final Label openMessage = new Label();

    /** Staff mode: customerController is used to fill the customer list. */
    public AccountView(AccountController accountController, CustomerController customerController) {
        this(accountController, customerController, true, 0);
    }

    /** Customer mode: the screen is fixed to the logged-in customer's own accounts. */
    public AccountView(AccountController accountController, int ownCustomerId) {
        this(accountController, null, false, ownCustomerId);
    }

    private AccountView(AccountController accountController, CustomerController customerController,
                        boolean staffMode, int fixedCustomerId) {
        this.accountController = accountController;
        this.customerController = customerController;
        this.staffMode = staffMode;
        this.fixedCustomerId = fixedCustomerId;
        build();
        refresh();
    }

    public Parent getRoot() {
        return root;
    }

    /** Reloads the customer list (staff) and the accounts of the chosen customer. */
    public void refresh() {
        try {
            if (staffMode) {
                Customer previous = customerBox.getValue();
                List<Customer> all = customerController.listCustomers();
                customerBox.setItems(FXCollections.observableArrayList(all));
                if (previous != null) {
                    for (Customer c : all) {
                        if (c.getCustomerId() == previous.getCustomerId()) {
                            customerBox.setValue(c);
                        }
                    }
                }
            }
            loadAccounts(null);
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void build() {
        root.setPadding(new Insets(16));

        HBox topRow = new HBox(8);
        if (staffMode) {
            customerBox.setPromptText("Choose a customer");
            customerBox.setPrefWidth(320);
            customerBox.setOnAction(event -> loadAccounts(null));
            topRow.getChildren().add(new Label("Customer:"));
            topRow.getChildren().add(customerBox);
        } else {
            Label heading = new Label("My accounts");
            heading.setStyle(Dialogs.HEADING_STYLE);
            topRow.getChildren().add(heading);
        }

        accountTable.getColumns().add(column("Account number", 150, a -> a.getAccountNumber()));
        accountTable.getColumns().add(column("Type", 100, a -> a.getAccountType()));
        accountTable.getColumns().add(column("Branch", 110, a -> a.getBranch()));
        accountTable.getColumns().add(column("Balance (BWP)", 120, a -> a.getBalance().toPlainString()));
        accountTable.setPrefHeight(180);
        accountTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> showSelected(selected));

        HBox middle = new HBox(12, buildTransactionPane(), buildOpenPane());
        VBox tablePane = new VBox(8, accountTable);
        VBox.setVgrow(historyList, Priority.ALWAYS);

        Label historyHeading = new Label("Transaction history (newest first)");
        historyHeading.setStyle(Dialogs.HEADING_STYLE);
        historyList.setStyle("-fx-font-family: monospace;");

        root.getChildren().add(topRow);
        root.getChildren().add(tablePane);
        root.getChildren().add(middle);
        root.getChildren().add(historyHeading);
        root.getChildren().add(historyList);
    }

    private TitledPane buildTransactionPane() {
        amountField.setPromptText("Amount, e.g. 250.00");
        Button depositButton = new Button("Deposit");
        depositButton.setOnAction(event -> onDeposit());
        Button withdrawButton = new Button("Withdraw");
        withdrawButton.setOnAction(event -> onWithdraw());
        balanceLabel.setStyle("-fx-font-weight: bold;");
        transactionMessage.setWrapText(true);

        VBox box = new VBox(8, balanceLabel, amountField, new HBox(8, depositButton, withdrawButton), transactionMessage);
        box.setPadding(new Insets(8));
        TitledPane pane = new TitledPane("Deposit / Withdraw", box);
        pane.setCollapsible(false);
        pane.setPrefWidth(320);
        return pane;
    }

    private TitledPane buildOpenPane() {
        typeBox.setValue("Savings");
        employerNameField.setPromptText("Employer name (Cheque only)");
        employerAddressField.setPromptText("Employer address (Cheque only)");
        openingDepositField.setPromptText("Opening deposit (Investment: min 500.00)");
        employerNameField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo("Cheque"));
        employerAddressField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo("Cheque"));
        openingDepositField.disableProperty().bind(typeBox.valueProperty().isEqualTo("Cheque"));

        Button openButton = new Button("Open account");
        openButton.setOnAction(event -> onOpenAccount());
        openMessage.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(8));
        grid.add(new Label("Type"), 0, 0);
        grid.add(typeBox, 1, 0);
        grid.add(new Label("Branch"), 0, 1);
        grid.add(branchField, 1, 1);
        grid.add(new Label("Deposit"), 0, 2);
        grid.add(openingDepositField, 1, 2);
        grid.add(new Label("Employer"), 0, 3);
        grid.add(employerNameField, 1, 3);
        grid.add(new Label("Address"), 0, 4);
        grid.add(employerAddressField, 1, 4);
        grid.add(openButton, 1, 5);
        grid.add(openMessage, 0, 6, 2, 1);

        TitledPane pane = new TitledPane("Open a new account", grid);
        pane.setCollapsible(false);
        HBox.setHgrow(pane, Priority.ALWAYS);
        return pane;
    }

    private interface Text {
        String of(Account account);
    }

    private static TableColumn<Account, String> column(String title, double width, Text text) {
        TableColumn<Account, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new SimpleStringProperty(text.of(cell.getValue())));
        return column;
    }

    /** The customer whose accounts are shown, or -1 if none is chosen. */
    private int currentCustomerId() {
        if (!staffMode) {
            return fixedCustomerId;
        }
        Customer chosen = customerBox.getValue();
        return chosen == null ? -1 : chosen.getCustomerId();
    }

    /** Loads the accounts table. If a number is given that account is selected again afterwards. */
    private void loadAccounts(String reselectNumber) {
        int customerId = currentCustomerId();
        if (customerId < 0) {
            accountTable.setItems(FXCollections.observableArrayList());
            showSelected(null);
            return;
        }
        try {
            List<Account> accounts = accountController.getAccountsFor(customerId);
            accountTable.setItems(FXCollections.observableArrayList(accounts));
            if (reselectNumber != null) {
                for (Account account : accounts) {
                    if (account.getAccountNumber().equals(reselectNumber)) {
                        accountTable.getSelectionModel().select(account);
                    }
                }
            }
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void showSelected(Account selected) {
        if (selected == null) {
            balanceLabel.setText("Select an account");
            historyList.setItems(FXCollections.observableArrayList());
            return;
        }
        balanceLabel.setText(selected.getAccountType() + " " + selected.getAccountNumber()
                + ": BWP " + selected.getBalance().toPlainString());
        try {
            List<Transaction> history = accountController.getTransactionHistory(selected.getAccountNumber());
            historyList.setItems(FXCollections.observableArrayList(
                    history.stream().map(Transaction::describe).toList()));
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private Account selectedAccount() {
        return accountTable.getSelectionModel().getSelectedItem();
    }

    private void onDeposit() {
        Account selected = selectedAccount();
        if (selected == null) {
            showTransactionError("Select an account first.");
            return;
        }
        try {
            accountController.deposit(selected.getAccountNumber(), amountField.getText());
            showTransactionOk("Deposit saved.");
            amountField.clear();
            loadAccounts(selected.getAccountNumber());
        } catch (BankException e) {
            showTransactionError(e.getMessage());
        }
    }

    private void onWithdraw() {
        Account selected = selectedAccount();
        if (selected == null) {
            showTransactionError("Select an account first.");
            return;
        }
        try {
            accountController.withdraw(selected.getAccountNumber(), amountField.getText());
            showTransactionOk("Withdrawal saved.");
            amountField.clear();
            loadAccounts(selected.getAccountNumber());
        } catch (BankException e) {
            showTransactionError(e.getMessage());
        }
    }

    private void onOpenAccount() {
        int customerId = currentCustomerId();
        if (customerId < 0) {
            openMessage.setStyle("-fx-text-fill: #b00020;");
            openMessage.setText("Choose a customer first.");
            return;
        }
        try {
            Account opened;
            String type = typeBox.getValue();
            if ("Investment".equals(type)) {
                opened = accountController.openInvestment(customerId, branchField.getText(), openingDepositField.getText());
            } else if ("Cheque".equals(type)) {
                opened = accountController.openCheque(customerId, branchField.getText(),
                        employerNameField.getText(), employerAddressField.getText());
            } else {
                opened = accountController.openSavings(customerId, branchField.getText(), openingDepositField.getText());
            }
            openMessage.setStyle("-fx-text-fill: #1b5e20;");
            openMessage.setText("Opened " + opened.getAccountType() + " account " + opened.getAccountNumber() + ".");
            openingDepositField.clear();
            employerNameField.clear();
            employerAddressField.clear();
            loadAccounts(opened.getAccountNumber());
        } catch (BankException e) {
            openMessage.setStyle("-fx-text-fill: #b00020;");
            openMessage.setText(e.getMessage());
        }
    }

    private void showTransactionOk(String text) {
        transactionMessage.setStyle("-fx-text-fill: #1b5e20;");
        transactionMessage.setText(text);
    }

    private void showTransactionError(String text) {
        transactionMessage.setStyle("-fx-text-fill: #b00020;");
        transactionMessage.setText(text);
    }
}
