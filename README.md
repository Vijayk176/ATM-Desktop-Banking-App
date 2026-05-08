# ATM Desktop Banking App

A Java-based desktop ATM simulation application with a Graphical User Interface (GUI), built to demonstrate Object-Oriented Programming principles. The system handles real-world banking operations including account authentication, deposits, withdrawals, and transaction history tracking — all stored using file-based and SQLite database persistence.

## 🚀 Features

* **Account Authentication**: Secure login system using Account ID and PIN verification.
* **Deposit & Withdrawal**: Real-time balance updates with instant transaction processing.
* **Transaction History**: Automatically logs every transaction with timestamps to a personal file.
* **Database Integration**: Uses SQLite (`atm.db`) for persistent account data storage.
* **File-Based Storage**: Account credentials and transaction records stored in `.txt` files for easy access.
* **Desktop GUI**: Clean and interactive graphical interface built with Java Swing.

## 🛠️ Technical Structure

| Class | Responsibility |
|-------|---------------|
| `Account` | Models account data including account ID, PIN, and balance |
| `ATMBackend` | Handles core banking logic — authentication, deposit, withdrawal |
| `ATMGUI` | Builds and manages the graphical user interface |
| `Transaction` | Records and manages individual transaction details |
| `Main` | Entry point that launches the ATM application |

## 💻 How to Run

1. Clone the repository.
2. Open the project in your preferred Java IDE (IntelliJ, Eclipse, or VS Code).
3. Run the `Main.java` file to launch the ATM GUI.

## 🧠 OOP Concepts Used

* **Encapsulation** — All account and transaction data protected within classes
* **Object Relationships** — `ATMBackend` manages `Account` and `Transaction` objects
* **Abstraction** — GUI layer separated from backend banking logic
* **File & Database Persistence** — Data stored across sessions using `.txt` files and SQLite

## 📄 Project Report

A detailed project report is included in the repository — see `Project_Report.pdf`