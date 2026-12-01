-- CSE202 Banking System: database schema (SQLite)
-- Money is stored as whole thebe (BWP 1.00 = 100 thebe) in INTEGER columns,
-- so balances are exact and never suffer floating-point rounding.

CREATE TABLE IF NOT EXISTS customers (
    customer_id  INTEGER PRIMARY KEY,
    first_name   TEXT NOT NULL,
    surname      TEXT NOT NULL,
    address      TEXT NOT NULL,
    phone        TEXT NOT NULL,
    email        TEXT,
    id_number    TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    username       TEXT PRIMARY KEY COLLATE NOCASE,
    salt           TEXT NOT NULL,
    password_hash  TEXT NOT NULL,
    role           TEXT NOT NULL CHECK (role IN ('CUSTOMER', 'TELLER', 'ADMINISTRATOR')),
    customer_id    INTEGER REFERENCES customers (customer_id),
    CHECK (role <> 'CUSTOMER' OR customer_id IS NOT NULL)
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number    TEXT PRIMARY KEY,
    account_type      TEXT NOT NULL CHECK (account_type IN ('SAVINGS', 'INVESTMENT', 'CHEQUE')),
    customer_id       INTEGER NOT NULL REFERENCES customers (customer_id),
    branch            TEXT NOT NULL,
    open_date         TEXT NOT NULL,
    balance_thebe     INTEGER NOT NULL CHECK (balance_thebe >= 0),
    employer_name     TEXT,
    employer_address  TEXT,
    CHECK (account_type <> 'CHEQUE' OR (employer_name IS NOT NULL AND employer_address IS NOT NULL))
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    account_number       TEXT NOT NULL REFERENCES accounts (account_number),
    date_time            TEXT NOT NULL,
    type                 TEXT NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'INTEREST')),
    amount_thebe         INTEGER NOT NULL CHECK (amount_thebe > 0),
    balance_after_thebe  INTEGER NOT NULL CHECK (balance_after_thebe >= 0),
    note                 TEXT
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts (customer_id);
CREATE INDEX IF NOT EXISTS idx_transactions_account ON transactions (account_number);
