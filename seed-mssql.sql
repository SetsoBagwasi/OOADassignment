/* CSE202 Banking System: sample data for Microsoft SQL Server (T-SQL)
   Run schema-mssql.sql first, then run this whole script in SSMS.
   10 customers, 15 accounts, 15 transactions and 5 logins (every password is 123456).
   Safe to run more than once: rows that already exist are skipped. */

USE BankingDB;
GO

SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- Customers
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 1)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (1, 'Thabo', 'Moatlhodi', 'Plot 123, Gaborone', '71234567', 'thabo.moatlhodi@example.com', '123456789');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 2)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (2, 'Neo', 'Kgosi', 'Block 5, Francistown', '72345678', 'neo.kgosi@example.com', '234567891');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 3)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (3, 'Lesedi', 'Mothibi', 'Plot 77, Maun', '73456789', 'lesedi.mothibi@example.com', '345678912');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 4)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (4, 'Kabo', 'Sebego', 'Plot 45, Gaborone', '74567891', 'kabo.sebego@example.com', '456789123');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 5)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (5, 'Tshepo', 'Mogapi', 'Mogoditshane', '75678912', 'tshepo.mogapi@example.com', '567891234');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 6)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (6, 'Boitumelo', 'Ramotswa', 'Plot 8, Palapye', '76789123', 'boitumelo.ramotswa@example.com', '678912345');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 7)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (7, 'Kagiso', 'Seretse', 'Tlokweng', '77891234', 'kagiso.seretse@example.com', '789123456');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 8)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (8, 'Mpho', 'Dikgang', 'Plot 30, Lobatse', '78912345', 'mpho.dikgang@example.com', '891234567');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 9)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (9, 'Naledi', 'Phiri', 'Plot 2, Orapa', '79123456', 'naledi.phiri@example.com', '912345678');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE customer_id = 10)
    INSERT INTO dbo.customers (customer_id, first_name, surname, address, phone, email, id_number) VALUES (10, 'Onkabetse', 'Gaobakwe', 'Plot 61, Serowe', '70123456', 'onkabetse.gaobakwe@example.com', '102345678');

-- Accounts (balance in thebe: 1 pula = 100)
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1001')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1001', 'SAVINGS', 1, 'Main Mall', '2026-11-30', 200000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1002')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1002', 'INVESTMENT', 1, 'Main Mall', '2026-11-30', 150000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1003')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1003', 'CHEQUE', 1, 'Main Mall', '2026-11-30', 850000, 'Acme Ltd', 'Plot 9, Francistown');
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1004')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1004', 'SAVINGS', 2, 'Francistown', '2026-11-30', 80000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1005')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1005', 'INVESTMENT', 3, 'Maun', '2026-11-30', 500000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1006')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1006', 'CHEQUE', 4, 'Main Mall', '2026-11-30', 1200000, 'Botswana Power Corporation', 'Plot 9, Gaborone');
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1007')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1007', 'SAVINGS', 4, 'Main Mall', '2026-11-30', 30000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1008')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1008', 'SAVINGS', 5, 'Main Mall', '2026-11-30', 125050, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1009')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1009', 'INVESTMENT', 6, 'Main Mall', '2026-11-30', 75000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1010')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1010', 'SAVINGS', 6, 'Main Mall', '2026-11-30', 10000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1011')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1011', 'CHEQUE', 7, 'Main Mall', '2026-11-30', 640000, 'Choppies Enterprises', 'Gaborone');
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1012')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1012', 'SAVINGS', 8, 'Main Mall', '2026-11-30', 450000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1013')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1013', 'INVESTMENT', 9, 'Maun', '2026-11-30', 250000, NULL, NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1014')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1014', 'CHEQUE', 9, 'Maun', '2026-11-30', 1500000, 'Debswana', 'Orapa');
IF NOT EXISTS (SELECT 1 FROM dbo.accounts WHERE account_number = 'ACC1015')
    INSERT INTO dbo.accounts (account_number, account_type, customer_id, branch, open_date, balance_thebe, employer_name, employer_address) VALUES ('ACC1015', 'SAVINGS', 10, 'Main Mall', '2026-11-30', 65000, NULL, NULL);

-- One opening transaction per account (only added if the account has none yet)
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1001', '2026-11-30T09:00:00', 'DEPOSIT', 200000, 200000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1001');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1002', '2026-11-30T09:00:00', 'DEPOSIT', 150000, 150000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1002');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1003', '2026-11-30T09:00:00', 'DEPOSIT', 850000, 850000, 'Salary' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1003');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1004', '2026-11-30T09:00:00', 'DEPOSIT', 80000, 80000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1004');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1005', '2026-11-30T09:00:00', 'DEPOSIT', 500000, 500000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1005');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1006', '2026-11-30T09:00:00', 'DEPOSIT', 1200000, 1200000, 'Salary' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1006');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1007', '2026-11-30T09:00:00', 'DEPOSIT', 30000, 30000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1007');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1008', '2026-11-30T09:00:00', 'DEPOSIT', 125050, 125050, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1008');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1009', '2026-11-30T09:00:00', 'DEPOSIT', 75000, 75000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1009');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1010', '2026-11-30T09:00:00', 'DEPOSIT', 10000, 10000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1010');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1011', '2026-11-30T09:00:00', 'DEPOSIT', 640000, 640000, 'Salary' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1011');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1012', '2026-11-30T09:00:00', 'DEPOSIT', 450000, 450000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1012');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1013', '2026-11-30T09:00:00', 'DEPOSIT', 250000, 250000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1013');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1014', '2026-11-30T09:00:00', 'DEPOSIT', 1500000, 1500000, 'Salary' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1014');
INSERT INTO dbo.transactions (account_number, date_time, type, amount_thebe, balance_after_thebe, note) SELECT 'ACC1015', '2026-11-30T09:00:00', 'DEPOSIT', 65000, 65000, 'Opening deposit' WHERE NOT EXISTS (SELECT 1 FROM dbo.transactions WHERE account_number = 'ACC1015');

-- Logins: every password is 123456, stored as SHA-256(salt + password), the same rule the Java User class uses
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'admin')
    INSERT INTO dbo.users (username, salt, password_hash, role, customer_id) VALUES ('admin', 'a1b2c3d4e5f60718293a4b5c6d7e8f90', '457a2ff654a76ac5a19ce5a4e04e5c54ad717e94712db4dc28d54c03d13c452b', 'ADMINISTRATOR', NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'teller')
    INSERT INTO dbo.users (username, salt, password_hash, role, customer_id) VALUES ('teller', '0f1e2d3c4b5a69788796a5b4c3d2e1f0', '7ba2800631d72e3824c71f116f2f5b3850f1c6cab4030d514f464a01d98d8380', 'TELLER', NULL);
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'thabo')
    INSERT INTO dbo.users (username, salt, password_hash, role, customer_id) VALUES ('thabo', '1234567890abcdef1234567890abcdef', '0a01e67c5b8b76cdd887c278013720d0612440d0e88f83213146d92217f9cb2a', 'CUSTOMER', 1);
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'neo')
    INSERT INTO dbo.users (username, salt, password_hash, role, customer_id) VALUES ('neo', 'fedcba0987654321fedcba0987654321', '1e6da4789924500a811bb9cc33d7e54bd750eaf1d47ba777870ca53e28a8952b', 'CUSTOMER', 2);
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE username = 'lesedi')
    INSERT INTO dbo.users (username, salt, password_hash, role, customer_id) VALUES ('lesedi', '0123456789abcdeffedcba9876543210', 'ec37ff267fb99b3d9ceb76151bc9e1422c8b6677f6ddfabdc6f8ad207a509a37', 'CUSTOMER', 3);

COMMIT TRANSACTION;
GO

/* Check:
   SELECT COUNT(*) AS customers    FROM dbo.customers;     -- 10
   SELECT COUNT(*) AS accounts     FROM dbo.accounts;      -- 15
   SELECT COUNT(*) AS transactions FROM dbo.transactions;  -- 15
   SELECT COUNT(*) AS users        FROM dbo.users;         -- 5 */
