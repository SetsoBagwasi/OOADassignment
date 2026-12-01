package bank.view;

import bank.controller.AccountController;
import bank.controller.BankException;
import bank.controller.InterestRunResult;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Administrator screen: starts the monthly interest run and shows the summary. No business logic. */
public class InterestView {

    private final VBox root = new VBox(12);
    private final Label resultLabel = new Label();

    public InterestView(AccountController controller) {
        Label heading = new Label("Monthly interest");
        heading.setStyle(Dialogs.HEADING_STYLE);
        Label explanation = new Label("Pays 5% to every Investment account and 0.05% to every Savings account.");
        explanation.setWrapText(true);

        Button runButton = new Button("Run monthly interest");
        runButton.setOnAction(event -> {
            try {
                InterestRunResult result = controller.payMonthlyInterest();
                resultLabel.setStyle("-fx-text-fill: #1b5e20;");
                resultLabel.setText("Paid interest to " + result.accountsPaid() + " accounts, BWP "
                        + result.totalInterest().toPlainString() + " in total.");
            } catch (BankException e) {
                resultLabel.setStyle("-fx-text-fill: #b00020;");
                resultLabel.setText(e.getMessage());
            }
        });

        root.setPadding(new Insets(16));
        root.getChildren().add(heading);
        root.getChildren().add(explanation);
        root.getChildren().add(runButton);
        root.getChildren().add(resultLabel);
    }

    public Parent getRoot() {
        return root;
    }
}
