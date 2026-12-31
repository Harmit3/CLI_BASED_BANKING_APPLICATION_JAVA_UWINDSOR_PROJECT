package Bank;

import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Account<T> implements BankOperations<T> {
    private final String accountNumber;
    private final Customer customer;
    private final List<Transaction> transactions = new ArrayList<>();
    private double balance;

    protected Account(String accountNumber, Customer customer, double initialBalance) {
        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Invalid initial balance");
        }
        this.accountNumber = Objects.requireNonNull(accountNumber);
        this.customer = Objects.requireNonNull(customer);
        balance = initialBalance;
        transactions.add(new Transaction("Opening balance", balance));
    }

    public String getAccountNumber() { return accountNumber; }
    public Customer getCustomer() { return customer; }
    public synchronized double getBalance() { return balance; }

    public synchronized List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    private static void validate(double amount) throws InvalidAmountException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Amount must be positive and finite");
        }
    }

    private void checkFunds(double amount) throws InsufficientFundsException {
        if (amount > balance) throw new InsufficientFundsException("Insufficient funds");
    }

    @Override
    public synchronized void deposit(double amount) throws InvalidAmountException {
        validate(amount);
        if (!Double.isFinite(balance + amount)) {
            throw new InvalidAmountException("Balance would overflow");
        }
        balance += amount;
        transactions.add(new Transaction("Deposit", amount));
    }

    @Override
    public synchronized void withdraw(double amount)
            throws InsufficientFundsException, InvalidAmountException {
        validate(amount);
        checkFunds(amount);
        balance -= amount;
        transactions.add(new Transaction("Withdrawal", amount));
    }

    @Override
    public void transfer(Account<?> target, double amount)
            throws InsufficientFundsException, InvalidAmountException {
        validate(amount);
        if (target == null || accountNumber.equals(target.accountNumber)) {
            throw new InvalidAmountException("Choose a different destination account");
        }
        // Always lock both accounts in account-number order, even for reverse transfers.
        boolean first = accountNumber.compareTo(target.accountNumber) < 0;
        synchronized (first ? this : target) {
            synchronized (first ? target : this) {
                checkFunds(amount);
                if (!Double.isFinite(target.balance + amount)) {
                    throw new InvalidAmountException("Destination balance would overflow");
                }
                balance -= amount;
                target.balance += amount;
                transactions.add(new Transaction("Transfer to " + target.accountNumber, amount));
                target.transactions.add(new Transaction("Transfer from " + accountNumber, amount));
            }
        }
    }

    private synchronized String details() {
        return "Account Number: " + accountNumber + ", Balance: " + balance;
    }

    @Override
    public void printAccountDetails() {
        System.out.println(details());
    }

    @Override
    public void writeToFile(String filename) {
        try (FileWriter writer = new FileWriter(filename, true)) {
            writer.write(details() + System.lineSeparator());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
