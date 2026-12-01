package bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A person or organisation that holds one or more accounts with the bank. */
public class Customer {

    private final int customerId;
    private String firstName;
    private String surname;
    private String address;
    private String phone;
    private String email;
    private final String idNumber;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(int customerId, String firstName, String surname, String address,
                    String phone, String email, String idNumber) {
        this.customerId = customerId;
        this.firstName = requireText(firstName, "First name");
        this.surname = requireText(surname, "Surname");
        this.address = requireText(address, "Address");
        this.phone = requireText(phone, "Phone");
        this.email = email == null ? "" : email.trim();
        this.idNumber = requireText(idNumber, "ID number");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    /**
     * Adds an account to this customer. Called by the Account constructor, so an
     * account is always attached to the customer that holds it. Adding the same
     * account twice has no effect.
     */
    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null.");
        }
        if (account.getOwner() != this) {
            throw new IllegalArgumentException("Account is held by a different customer.");
        }
        if (!accounts.contains(account)) {
            accounts.add(account);
        }
    }

    /** A read-only view of the accounts this customer holds. */
    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public String getFullName() {
        return firstName + " " + surname;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getAddress() {
        return address;
    }

    /** Contact details can change; the ID number and customer id cannot. */
    public void updateContactDetails(String address, String phone, String email) {
        this.address = requireText(address, "Address");
        this.phone = requireText(phone, "Phone");
        this.email = email == null ? "" : email.trim();
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getIdNumber() {
        return idNumber;
    }

    @Override
    public String toString() {
        return "Customer " + customerId + ": " + getFullName() + " (ID " + idNumber + ")";
    }
}
