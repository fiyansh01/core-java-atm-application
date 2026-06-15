import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

// Custom Exceptions
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) { super(message); }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) { super(message); }
}

// INTERFACE
interface ATMOperations {
    void deposit(double amount) throws InvalidAmountException;
    void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException;
    void checkBalance();
}

// ABSTRACT CLASS
abstract class RBI {
    abstract void rateOfInterest();
}

// TRANSACTION CLASS (Thread-Safe & File I/O Integrated)
class Transaction {
    private final ArrayList<String> history = new ArrayList<>();
    private static final String FILE_NAME = "transaction_history.txt";

    // Synchronized to ensure thread-safety during concurrent updates
    public synchronized void addTransaction(String msg) {
        history.add(msg);
        logToFile(msg);
    }

    // File I/O implementation for data persistence
    private void logToFile(String msg) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(msg);
        } catch (IOException e) {
            System.err.println("System Log Error: " + e.getMessage());
        }
    }

    public synchronized void showTransactions() {
        if (history.isEmpty()) {
            System.out.println("No Transactions Yet!");
        } else {
            for (String t : history) {
                System.out.println(t);
            }
        }
    }
}

// ACCOUNT CLASS
class Account extends RBI implements ATMOperations {
    // ENCAPSULATION
    private double balance;
    private final int pin;

    // COMPOSITION
    Transaction t = new Transaction();

    public Account(double balance, int pin) {
        this.balance = balance;
        this.pin = pin;
    }

    public boolean verifyPin(int enteredPin) {
        return pin == enteredPin;
    }

    // DEPOSIT (Thread-safe)
    @Override
    public synchronized void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        t.addTransaction("Deposited: Rs." + amount + " | Balance: Rs." + balance);
        System.out.println("Deposit Successful!");
    }

    // WITHDRAW (Thread-safe)
    @Override
    public synchronized void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (amount > balance) {
            throw new InsufficientFundsException("Error: Insufficient balance for this transaction.");
        }
        balance -= amount;
        t.addTransaction("Withdrawn: Rs." + amount + " | Balance: Rs." + balance);
        System.out.println("Withdrawal Successful!");
    }

    @Override
    public void checkBalance() {
        System.out.println("Current Balance = Rs." + balance);
    }

    @Override
    void rateOfInterest() {
        System.out.println("Interest Rate = 7%");
    }

    // MULTITHREADING TASK: Async Mini-Statement Generation
    class MiniStatement implements Runnable {
        @Override
        public void run() {
            System.out.println("\n[System Notice] Processing Mini Statement asynchronously on thread: " + Thread.currentThread().getName());
            try {
                Thread.sleep(1000); // Simulating network latency
                System.out.println("\n===== MINI STATEMENT =====");
                t.showTransactions();
                System.out.println("==========================");
            } catch (InterruptedException e) {
                System.out.println("Statement printing interrupted.");
            }
        }
    }
}

// INHERITANCE & POLYMORPHISM
class SavingsAccount extends Account {
    public SavingsAccount(double balance, int pin) {
        super(balance, pin);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        System.out.println("Processing Savings Account Withdrawal Rules...");
        super.withdraw(amount);
    }
}

// AGGREGATION & USER INTERACTION
class ATM {
    private final Account user;

    ATM(Account user) {
        this.user = user;
    }

    void startATM() {
        // Use try-with-resources to automatically close the scanner
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("==================================");
            System.out.println("     WELCOME TO CANARA ATM");
            System.out.println("==================================");

            System.out.print("Enter PIN: ");
            int enteredPin = sc.nextInt();

            if (!user.verifyPin(enteredPin)) {
                System.out.println("Wrong PIN! Exiting application.");
                return;
            }

            System.out.println("Login Successful!");

            while (true) {
                System.out.println("\n1. Deposit\n2. Withdraw\n3. Check Balance\n4. Mini Statement\n5. Interest Rate\n6. Exit");
                System.out.print("Enter Choice: ");

                int choice = sc.nextInt();

                // Exception Handling wrapper inside loop to keep ATM active on error
                try {
                    switch (choice) {
                        case 1:
                            System.out.print("Enter Amount: ");
                            double dep = sc.nextDouble();
                            user.deposit(dep);
                            break;

                        case 2:
                            System.out.print("Enter Amount: ");
                            double wd = sc.nextDouble();
                            user.withdraw(wd);
                            break;

                        case 3:
                            user.checkBalance();
                            break;

                        case 4:
                            // Multithreading execution
                            Account.MiniStatement msTask = user.new MiniStatement();
                            Thread printThread = new Thread(msTask, "ReceiptThread");
                            printThread.start();
                            printThread.join(); // Ensures print wraps up nicely before menu loop resets
                            break;

                        case 5:
                            user.rateOfInterest();
                            break;

                        case 6:
                            System.out.println("Thank you for using Canara ATM. Goodbye!");
                            return;

                        default:
                            System.out.println("Invalid Choice! Please enter 1-6.");
                    }
                } catch (InvalidAmountException | InsufficientFundsException e) {
                    System.out.println("\n[TRANSACTION FAILED] " + e.getMessage());
                } catch (InterruptedException e) {
                    System.out.println("System Thread execution broken.");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Fatal Error: Invalid character input entered. Session terminated.");
        }
    }
}

// MAIN CLASS
public class BankATM {
    public static void main(String[] args) {
        SavingsAccount s1 = new SavingsAccount(5000, 1234);
        ATM atm = new ATM(s1);
        atm.startATM();
    }
}