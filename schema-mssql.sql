/* CSE202 Banking System: database schema for Microsoft SQL Server (T-SQL)
   Run this whole script once in SQL Server Management Studio (SSMS) or Azure Data Studio.
   It is safe to run again: nothing is created twice.

   Money is stored as whole thebe (BWP 1.00 = 100 thebe) in BIGINT columns, so balances are exact.
   Dates and times are stored as ISO text (for example 2026-11-30 and 2026-11-30T09:00:00),
   which is the format the Java code reads and writes. */

IF DB_ID('BankingDB') IS NULL
    CREATE DATABASE BankingDB;
GO

USE BankingDB;
GO

IF OBJECT_ID('dbo.customers', 'U') IS NULL
CREATE TABLE dbo.customers (
    customer_id  INT           NOT NULL PRIMARY KEY,
    first_name   NVARCHAR(60)  NOT NULL,
    surname      NVARCHAR(60)  NOT NULL,
    address      NVARCHAR(200) NOT NULL,
    phone        NVARCHAR(30)  NOT NULL,
    email        NVARCHAR(120) NULL,
    id_number    NVARCHAR(30)  NOT NULL UNIQUE
);
GO

IF OBJECT_ID('dbo.users', 'U') IS NULL
CREATE TABLE dbo.users (
    username       NVARCHAR(50) NOT NULL PRIMARY KEY,
    salt           VARCHAR(64)  NOT NULL,
    password_hash  VARCHAR(64)  NOT NULL,
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'TELLER', 'ADMINISTRATOR')),
    customer_id    INT          NULL REFERENCES dbo.customers (customer_id),
    CHECK (role <> 'CUSTOMER' OR customer_id IS NOT NULL)
);
GO

IF OBJECT_ID('dbo.accounts', 'U') IS NULL
CREATE TABLE dbo.accounts (
    account_number    VARCHAR(20)   NOT NULL PRIMARY KEY,
    account_type      VARCHAR(12)   NOT NULL CHECK (account_type IN ('SAVINGS', 'INVESTMENT', 'CHEQUE')),
    customer_id       INT           NOT NULL REFERENCES dbo.customers (customer_id),
    branch            NVARCHAR(60)  NOT NULL,
    open_date         VARCHAR(10)   NOT NULL,
    balance_thebe     BIGINT        NOT NULL CHECK (balance_thebe >= 0),
    employer_name     NVARCHAR(120) NULL,
    employer_address  NVARCHAR(200) NULL,
    CHECK (account_type <> 'CHEQUE' OR (employer_name IS NOT NULL AND employer_address IS NOT NULL))
);
GO

IF OBJECT_ID('dbo.transactions', 'U') IS NULL
CREATE TABLE dbo.transactions (
    transaction_id       INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    account_number       VARCHAR(20)   NOT NULL REFERENCES dbo.accounts (account_number),
    date_time            VARCHAR(30)   NOT NULL,
    type                 VARCHAR(12)   NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'INTEREST')),
    amount_thebe         BIGINT        NOT NULL CHECK (amount_thebe > 0),
    balance_after_thebe  BIGINT        NOT NULL CHECK (balance_after_thebe >= 0),
    note                 NVARCHAR(200) NULL
);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_accounts_customer')
    CREATE INDEX idx_accounts_customer ON dbo.accounts (customer_id);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_transactions_account')
    CREATE INDEX idx_transactions_account ON dbo.transactions (account_number);
GO
