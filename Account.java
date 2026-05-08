import java.io.Serializable;

public class Account implements Serializable {
    private String accountNumber;
    private String pin;
    private double balance;

    public Account(String accountNumber, String pin) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = 0.0;
    }

    public String getAccountNumber() {

        return accountNumber;
    }

    public String getPin() {
        return pin;
    }

    public double getBalance() {

        return balance;
    }

    public void deposit(double amount) {

        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {

        return accountNumber + "," + pin + "," + balance;
    }
}