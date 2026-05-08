import java.sql.*;
import java.util.*;

public class ATMBackend {
    private static final String DB_URL = "jdbc:sqlite:atm.db";
    private Map<String, Account> accounts = new HashMap<>();

    public ATMBackend() {
        initializeDatabase();
        loadAccounts();
    }

    private void initializeDatabase() {
        String createAccountsTable = "CREATE TABLE IF NOT EXISTS accounts (accountNumber TEXT PRIMARY KEY, pin TEXT, balance REAL)";
        String createTransactionsTable = "CREATE TABLE IF NOT EXISTS transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, accountNumber TEXT, type TEXT, amount REAL, date TEXT)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createAccountsTable);
            stmt.execute(createTransactionsTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean register(String accNo, String pin) {
        if (accounts.containsKey(accNo)) return false;

        String sql = "INSERT INTO accounts (accountNumber, pin, balance) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNo);
            pstmt.setString(2, pin);
            pstmt.setDouble(3, 0.0);
            pstmt.executeUpdate();
            Account acc = new Account(accNo, pin);
            accounts.put(accNo, acc);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Account login(String accNo, String pin) {
        String sql = "SELECT * FROM accounts WHERE accountNumber = ? AND pin = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNo);
            pstmt.setString(2, pin);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Account acc = new Account(accNo, pin);
                acc.deposit(rs.getDouble("balance"));
                accounts.put(accNo, acc);
                return acc;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deposit(Account acc, double amount) {
        acc.deposit(amount);
        String sql = "UPDATE accounts SET balance = ? WHERE accountNumber = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, acc.getBalance());
            pstmt.setString(2, acc.getAccountNumber());
            pstmt.executeUpdate();
            saveTransaction(acc.getAccountNumber(), "Deposit", amount);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean withdraw(Account acc, double amount) {
        if (!acc.withdraw(amount)) return false;

        String sql = "UPDATE accounts SET balance = ? WHERE accountNumber = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, acc.getBalance());
            pstmt.setString(2, acc.getAccountNumber());
            pstmt.executeUpdate();
            saveTransaction(acc.getAccountNumber(), "Withdraw", amount);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getTransactions(String accNo) {
        List<String> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE accountNumber = ? ORDER BY date DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNo);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(rs.getString("date") + " - " + rs.getString("type") + ": " + rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public void saveTransaction(String accNo, String type, double amount) {
        String sql = "INSERT INTO transactions (accountNumber, type, amount, date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accNo);
            pstmt.setString(2, type);
            pstmt.setDouble(3, amount);
            pstmt.setString(4, new java.util.Date().toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean deleteAccount(String accNo) {
        String deleteAcc = "DELETE FROM accounts WHERE accountNumber = ?";
        String deleteTrans = "DELETE FROM transactions WHERE accountNumber = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmtAcc = conn.prepareStatement(deleteAcc);
             PreparedStatement pstmtTrans = conn.prepareStatement(deleteTrans)) {
            pstmtAcc.setString(1, accNo);
            pstmtTrans.setString(1, accNo);
            boolean deleted = pstmtAcc.executeUpdate() > 0;
            pstmtTrans.executeUpdate();
            if (deleted) accounts.remove(accNo);
            return deleted;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void loadAccounts() {
        String sql = "SELECT * FROM accounts";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Account acc = new Account(rs.getString("accountNumber"), rs.getString("pin"));
                acc.deposit(rs.getDouble("balance"));
                accounts.put(rs.getString("accountNumber"), acc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}