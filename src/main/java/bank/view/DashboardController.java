package bank.view;

import bank.controller.AccountController;
import bank.controller.BankException;
import bank.controller.LoginController;
import bank.model.Account;
import bank.model.Transaction;
import bank.model.User;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;

/**
 * FXML controller of dashboard.fxml (view layer). It shows data and forwards clicks to
 * AccountController; the business rules stay in the model and controller packages.
 */
public class DashboardController {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label welcomeLabel;
    @FXML private ComboBox<Account> accountBox;
    @FXML private Label accountNumberLabel;
    @FXML private Label accountTypeLabel;
    @FXML private Label balanceLabel;
    @FXML private TableView<Transaction> transactionsTable;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, String> amountColumn;
    @FXML private TableColumn<Transaction, String> balanceColumn;
    @FXML private Button depositButton;
    @FXML private Button withdrawButton;
    @FXML private Button customersButton;
    @FXML private Button logoutButton;

    private User user;
    private LoginController loginController;
    private AccountController accountController;
    private Runnable onLogout;

    /** Called by MainApp right after dashboard.fxml is loaded. */
    public void init(User user, LoginController loginController, AccountController accountController,
                     Runnable onOpenFullView, Runnable onLogout) {
        this.user = user;
        this.loginController = loginController;
        this.accountController = accountController;
        this.onLogout = onLogout;

        welcomeLabel.setText("Welcome, " + (user.getCustomer() != null
                ? user.getCustomer().getFullName() : user.getUsername()));

        // Staff get the full management screen (customers, new accounts, interest) behind this button.
        customersButton.setVisible(user.getRole() != bank.model.Role.CUSTOMER);
        customersButton.setManaged(customersButton.isVisible());
        customersButton.setOnAction(e -> onOpenFullView.run());

        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateTime().format(WHEN)));
        typeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().toString()));
        amountColumn.setCellValueFactory(c -> new SimpleStringProperty(money(c.getValue().getAmount())));
        balanceColumn.setCellValueFactory(c -> new SimpleStringProperty(money(c.getValue().getBalanceAfter())));

        loadAccounts(null);
    }

    private void loadAccounts(String keepNumber) {
        try {
            List<Account> list = user.getCustomer() != null
                    ? accountController.getAccountsFor(user.getCustomer().getCustomerId())
                    : accountController.listAllAccounts();
            accountBox.getItems().setAll(list);
            Account pick = list.stream().filter(a -> a.getAccountNumber().equals(keepNumber))
                    .findFirst().orElse(list.isEmpty() ? null : list.get(0));
            accountBox.getSelectionModel().select(pick);
            showAccount(pick);
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void showAccount(Account account) {
        boolean none = account == null;
        accountNumberLabel.setText(none ? "-" : account.getAccountNumber());
        accountTypeLabel.setText(none ? "-" : account.getClass().getSimpleName().replace("Account", ""));
        balanceLabel.setText(none ? "-" : money(account.getBalance()));
        transactionsTable.getItems().setAll(none ? List.of()
                : accountController.getTransactionHistory(account.getAccountNumber()));
        depositButton.setDisable(none);
        withdrawButton.setDisable(none);
    }

    @FXML
    private void handleAccountChosen() {
        Account chosen = accountBox.getValue();
        if (chosen != null) {
            showAccount(chosen);
        }
    }

    @FXML
    private void handleDeposit() {
        askAmount("Deposit", true);
    }

    @FXML
    private void handleWithdraw() {
        askAmount("Withdraw", false);
    }

    @FXML
    private void handleCustomers() {
        // Replaced in init() with the callback that opens the full management screen.
    }

    @FXML
    private void handleLogout() {
        loginController.logout();
        onLogout.run();
    }

    private void askAmount(String title, boolean deposit) {
        Account selected = accountBox.getValue();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(title + " - " + selected.getAccountNumber());
        dialog.setContentText("Amount (BWP):");
        Optional<String> text = dialog.showAndWait();
        if (text.isEmpty()) {
            return;
        }
        try {
            BigDecimal balance = deposit
                    ? accountController.deposit(selected.getAccountNumber(), text.get())
                    : accountController.withdraw(selected.getAccountNumber(), text.get());
            Dialogs.info(title + " done. New balance: " + money(balance));
            loadAccounts(selected.getAccountNumber());
        } catch (BankException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private static String money(BigDecimal amount) {
        return "BWP " + amount.setScale(2, java.math.RoundingMode.UNNECESSARY).toPlainString();
    }
}
