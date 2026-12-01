package bank;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InterestBearing;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import bank.model.Withdrawable;

import java.math.BigDecimal;

/**
 * Console demo of the core model (no GUI or database yet).
 * Run it to see deposits, withdrawals, the Savings rule and the monthly interest run.
 */
public class ConsoleDemo {

    public static void main(String[] args) {
        Customer customer = new Customer(1, "Thabo", "Moatlhodi", "Plot 123, Gaborone",
                "71234567", "thabo@example.com", "123456789");
        System.out.println(customer);

        // One customer, all three account types
        SavingsAccount savings = new SavingsAccount(customer, "Main Mall", new BigDecimal("2000.00"));
        InvestmentAccount investment = new InvestmentAccount(customer, "Main Mall", new BigDecimal("500.00"));
        ChequeAccount cheque = new ChequeAccount(customer, "Main Mall", "Acme Ltd", "Plot 9, Francistown");

        cheque.deposit(new BigDecimal("8500.00"), "Salary");
        System.out.println("\nWithdraw BWP 1500 from cheque: " + cheque.withdraw(new BigDecimal("1500.00")));
        System.out.println("Withdraw BWP 9999 from investment (too much): "
                + investment.withdraw(new BigDecimal("9999.00")));

        try {
            new InvestmentAccount(customer, "Main Mall", new BigDecimal("499.99"));
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        // Polymorphism: a SavingsAccount is not Withdrawable, so it cannot be asked to withdraw
        System.out.println("\nSavings can withdraw? " + (savings instanceof Withdrawable));

        // Polymorphism: one loop, every account decides its own interest
        System.out.println("\nMonthly interest run:");
        for (Account account : customer.getAccounts()) {
            if (account instanceof InterestBearing payer) {
                System.out.printf("  %s: rate %s, interest BWP %s%n",
                        account.getAccountType(), payer.getInterestRate(), payer.calcInterest());
                payer.payInterest();
            }
        }

        System.out.println("\nAccounts of " + customer.getFullName() + ":");
        for (Account account : customer.getAccounts()) {
            System.out.println("  " + account);
        }

        System.out.println("\nInvestment history:");
        for (Transaction t : investment.getTransactions()) {
            System.out.println("  " + t.describe());
        }
    }
}
