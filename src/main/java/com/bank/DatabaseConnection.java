
package com.bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:bank.db";

    public static Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void initializeDatabase() {

        String createAccounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_holder TEXT NOT NULL,
                    balance INTEGER NOT NULL DEFAULT 0
                        CHECK(balance >= 0),
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String createTransactions = """
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_number INTEGER NOT NULL,
                    transaction_type TEXT NOT NULL,
                    amount INTEGER NOT NULL CHECK(amount > 0),
                    transaction_date TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (account_number)
                    REFERENCES accounts(account_number),
                    CHECK(transaction_type IN ('DEPOSIT', 'WITHDRAWAL'))
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(createAccounts);
            statement.execute(createTransactions);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
