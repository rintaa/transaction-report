DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
                          id BIGSERIAL PRIMARY KEY,
                          account_number VARCHAR(20) NOT NULL UNIQUE,
                          customer_name VARCHAR(100) NOT NULL,
                          account_type VARCHAR(30) NOT NULL,
                          opening_balance NUMERIC(18, 2) NOT NULL
);

CREATE TABLE transactions (
                              id BIGSERIAL PRIMARY KEY,
                              reference_no VARCHAR(40) NOT NULL UNIQUE,
                              account_id BIGINT NOT NULL REFERENCES accounts(id),
                              transaction_type VARCHAR(10) NOT NULL,
                              category VARCHAR(40) NOT NULL,
                              description VARCHAR(255) NOT NULL,
                              amount NUMERIC(18, 2) NOT NULL,
                              status VARCHAR(20) NOT NULL,
                              transaction_date TIMESTAMP NOT NULL
);