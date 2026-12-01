# CSE202 Banking System

Object-oriented banking system in Java: JavaFX screens, controllers, domain model and a SQLite database through JDBC.

## Layers

```
View (JavaFX)      bank.view         LoginView, MainView, CustomerView, AccountView, InterestView
   |  only calls
Controller         bank.controller   LoginController, CustomerController, AccountController, Session
   |  only calls
Model + DAO        bank.model        Customer, Account (abstract), Savings/Investment/Cheque, Transaction, User
                   bank.dao          CustomerDAO, AccountDAO, TransactionDAO, UserDAO (interfaces)
                                     Jdbc*DAO (JDBC implementations), Database, SampleData
Database           src/main/resources/schema.sql   (SQLite file banking.db, created on first run)
```

Views hold no business logic. Controllers validate text, check the user's role, call the model and save through the DAO interfaces. The model knows nothing about screens or SQL.

## Run it in GitHub Codespaces

The `.devcontainer` folder gives you Java 21, Maven and a browser-based desktop.

1. Push this project to your GitHub repository and open it in a Codespace.
2. Run the tests: `mvn test`
3. Start the app: `mvn javafx:run`
4. A JavaFX window needs a desktop. Open the **Ports** tab, open port **6080** in the browser and enter the password `vscode`, then run the command in a terminal.

The first start creates `banking.db` and fills it with sample data: 10 customers, 15 accounts and their transactions.

## Demo logins

| Username | Password | Role |
| --- | --- | --- |
| admin | admin123 | Administrator: everything, plus the monthly interest run |
| teller | teller123 | Teller: register customers, open accounts, deposits, withdrawals |
| thabo | password1 | Customer (3 accounts) |
| neo | password2 | Customer |
| lesedi | password3 | Customer |

To reset the data, stop the app and delete `banking.db`.

## Business rules

- Savings: deposits only, 0.05% interest per month.
- Investment: opens with at least BWP 500.00, deposits and withdrawals, 5% interest per month.
- Cheque: any deposit or withdrawal; only with employer name and address.
- A customer can hold several accounts; an account cannot exist without a customer.
- Three wrong passwords lock a username until the app restarts.

## Tests

| Test class | What it covers | Database |
| --- | --- | --- |
| `AccountTest` | Domain model rules | none |
| `InMemoryFlowTest` | Controllers, roles, full user flow | in-memory fakes |
| `JdbcFlowTest` | The same flow tests through real JDBC and SQLite | SQLite in memory |
| `JdbcDaoTest` | DAO CRUD, constraints, rollback, sample data | SQLite in memory |

`mvn test` runs all of them. The two flow classes share one set of 34 tests (`BankFlowTestBase`), so the same behaviour is checked with and without the database.

## Console demo (no GUI, no database)

```
mvn compile
java -cp target/classes bank.ConsoleDemo
```

## Money in the database

Amounts are stored as whole thebe (BWP 1.00 = 100) in INTEGER columns, so balances are exact. In Java they are `BigDecimal`.
