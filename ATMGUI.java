import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ATMGUI {
    private JFrame frame;
    private ATMBackend backend;
    private Account currentAccount;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ATMGUI().createUI());
    }

    private void createUI() {
        backend = new ATMBackend();
        frame = new JFrame("ATM Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(frame);
        showWelcomeScreen();
        frame.setBackground(Color.lightGray);
        frame.setResizable(false);
        frame.setVisible(true);
    }

    private void showWelcomeScreen() {
        // Main panel with horizontal layout
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.X_AXIS));
        mainPanel.setBackground(Color.lightGray);

        // Image Panel
        ImageIcon icon = new ImageIcon("Atm.png");
        Image scaled = icon.getImage().getScaledInstance(250, 400, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaled));
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(Color.lightGray);
        imagePanel.add(imageLabel);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(Color.lightGray);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 10, 50, 10));

        // Buttons
        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        JButton exit = new JButton("Exit");

        // Button size and alignment
        Dimension buttonSize = new Dimension(180, 30);
        for (JButton btn : new JButton[]{login, register, exit}) {
            btn.setMaximumSize(buttonSize);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            buttonPanel.add(btn);
            buttonPanel.add(Box.createVerticalStrut(15)); // spacing
        }

        // Action Listeners
        login.addActionListener(e -> showLoginScreen());
        register.addActionListener(e -> showRegisterScreen());
        exit.addActionListener(e -> System.exit(0));

        // Add panels to main panel
        mainPanel.add(imagePanel);
        mainPanel.add(Box.createHorizontalStrut(10)); // spacing between image and buttons
        mainPanel.add(buttonPanel);

        // Display
        frame.setContentPane(mainPanel);
        frame.revalidate();
    }




    private void showRegisterScreen() {
        JTextField accNo = new JTextField();
        JTextField pin = new JTextField();
        Object[] message = {
            "Account No:", accNo,
            "PIN:", pin
        };
        int option = JOptionPane.showConfirmDialog(frame, message, "Register", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            boolean success = backend.register(accNo.getText(), pin.getText());
            JOptionPane.showMessageDialog(frame, success ? "Registered!" : "Account exists!");
            showWelcomeScreen();
        }
    }

    private void showLoginScreen() {
        JTextField accNo = new JTextField();
        JTextField pin = new JTextField();
        Object[] message = {
            "Account No:", accNo,
            "PIN:", pin
        };
        int option = JOptionPane.showConfirmDialog(frame, message, "Login", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            currentAccount = backend.login(accNo.getText(), pin.getText());
            if (currentAccount != null) {
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid credentials!");
            }
        }
    }

    private void showDashboard() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.X_AXIS));
        mainPanel.setBackground(Color.lightGray);

        // Image panel
        ImageIcon icon = new ImageIcon("Atm.png"); // Replace with your image path
        Image scaled = icon.getImage().getScaledInstance(250, 400, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaled));
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(Color.lightGray);
        imagePanel.add(imageLabel);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(Color.lightGray);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 10, 50, 10));

        // Create buttons
        JButton deposit = new JButton("Deposit");
        JButton withdraw = new JButton("Withdraw");
        JButton balance = new JButton("Check Balance");
        JButton history = new JButton("View Transactions");
        JButton delete = new JButton("Delete Account");
        JButton logout = new JButton("Logout");

        // Set uniform size
        Dimension buttonSize = new Dimension(180, 30);
        for (JButton btn : new JButton[]{deposit, withdraw, balance, history, delete, logout}) {
            btn.setMaximumSize(buttonSize);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            buttonPanel.add(btn);
            buttonPanel.add(Box.createVerticalStrut(15)); // spacing
        }

        // Add actions
        deposit.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(frame, "Enter amount:");
            try {
                double amount = Double.parseDouble(input);
                backend.deposit(currentAccount, amount);
                JOptionPane.showMessageDialog(frame, "Deposited successfully!");
            } catch (NumberFormatException ignored) {}
        });

        withdraw.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(frame, "Enter amount:");
            try {
                double amount = Double.parseDouble(input);
                if (backend.withdraw(currentAccount, amount)) {
                    JOptionPane.showMessageDialog(frame, "Withdrawn successfully!");
                } else {
                    JOptionPane.showMessageDialog(frame, "Insufficient balance!");
                }
            } catch (NumberFormatException ignored) {}
        });

        balance.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Balance: " + currentAccount.getBalance()));

        history.addActionListener(e -> {
            List<String> transactions = backend.getTransactions(currentAccount.getAccountNumber());
            JTextArea area = new JTextArea();
            transactions.forEach(line -> area.append(line + "\n"));
            JScrollPane scrollPane = new JScrollPane(area);
            scrollPane.setPreferredSize(new Dimension(300, 200));
            JOptionPane.showMessageDialog(frame, scrollPane, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
        });

        delete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure?", "Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                backend.deleteAccount(currentAccount.getAccountNumber());
                JOptionPane.showMessageDialog(frame, "Deleted successfully!");
                currentAccount = null;
                showWelcomeScreen();
            }
        });

        logout.addActionListener(e -> {
            currentAccount = null;
            showWelcomeScreen();
        });

        // Add to main panel
        mainPanel.add(imagePanel);
        mainPanel.add(Box.createHorizontalStrut(10));
        mainPanel.add(buttonPanel);

        frame.setContentPane(mainPanel);
        frame.revalidate();
    }

}