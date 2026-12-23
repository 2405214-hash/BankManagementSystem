
package com.bank;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class BankService {
    public BankAccount createAccount(String name) {

        String sql = "INSERT INTO accounts (account_holder) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.executeUpdate();

            try (Statement result = connection.createStatement();
                 ResultSet rs = result.executeQuery("SELECT last_insert_rowid()")) {

                if (rs.next()) {
                    int accountNumber = rs.getInt(1);

                    System.out.println("Account created successfully!");
                    System.out.println("Account Number: " + accountNumber);

                    return new BankAccount(accountNumber, name, 0);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return null;
    }

    public boolean deposit(int accountNumber, long amount) {

        if (amount <= 0) {
            System.out.println("Invalid deposit amount!");
            return false;
        }

        String updateSql =
                "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        String transactionSql =
                "INSERT INTO transactions (account_number, transaction_type, amount) VALUES (?, 'DEPOSIT', ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement update = connection.prepareStatement(updateSql);
                 PreparedStatement transaction = connection.prepareStatement(transactionSql)) {

                update.setLong(1, amount);
                update.setInt(2, accountNumber);

                if (update.executeUpdate() == 0) {
                    connection.rollback();
                    System.out.println("Account not found!");
                    return false;
                }

                transaction.setInt(1, accountNumber);
                transaction.setLong(2, amount);
                transaction.executeUpdate();

                connection.commit();

                System.out.println("Deposit successful!");
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean withdraw(int accountNumber, long amount) {

        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return false;
        }

        String updateSql =
                "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND balance >= ?";

        String transactionSql =
                "INSERT INTO transactions (account_number, transaction_type, amount) VALUES (?, 'WITHDRAWAL', ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement update = connection.prepareStatement(updateSql);
                 PreparedStatement transaction = connection.prepareStatement(transactionSql)) {

                update.setLong(1, amount);
                update.setInt(2, accountNumber);
                update.setLong(3, amount);

                if (update.executeUpdate() == 0) {
                    connection.rollback();
                    System.out.println("Insufficient balance or account not found!");
                    return false;
                }

                transaction.setInt(1, accountNumber);
                transaction.setLong(2, amount);
                transaction.executeUpdate();

                connection.commit();

                System.out.println("Withdrawal successful!");
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public void checkBalance(int accountNumber) {

        String sql = "SELECT account_holder, balance FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Account Holder: " + rs.getString("account_holder"));
                    System.out.println("Current Balance: Rs. " + rs.getLong("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void transactionHistory(int accountNumber) {

        String sql = """
            SELECT transaction_id, transaction_type, amount, transaction_date
            FROM transactions
            WHERE account_number = ?
            ORDER BY transaction_id DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {

                System.out.println("\n----- TRANSACTION HISTORY -----");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("Transaction ID: " + rs.getInt("transaction_id"));
                    System.out.println("Type: " + rs.getString("transaction_type"));
                    System.out.println("Amount: Rs. " + rs.getLong("amount"));
                    System.out.println("Date: " + rs.getString("transaction_date"));
                    System.out.println("-----------------------------");
                }

                if (!found) {
                    System.out.println("No transactions found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public BankAccount getAccount(int accountNumber) {

        String sql = "SELECT account_number, account_holder, balance FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new BankAccount(
                            rs.getInt("account_number"),
                            rs.getString("account_holder"),
                            rs.getLong("balance")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Unable to fetch account details", e);
        }

        return null;
    }

    public List<Map<String, Object>> getTransactionHistory(int accountNumber) {

        String sql = """
        SELECT transaction_id, transaction_type, amount, transaction_date
        FROM transactions
        WHERE account_number = ?
        ORDER BY transaction_id DESC
        """;

        List<Map<String, Object>> history = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> transaction = new HashMap<>();

                    transaction.put("transactionId", rs.getInt("transaction_id"));
                    transaction.put("type", rs.getString("transaction_type"));
                    transaction.put("amount", rs.getLong("amount"));
                    transaction.put("date", rs.getString("transaction_date"));

                    history.add(transaction);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Unable to fetch transaction history", e);
        }

        return history;
    }
}
