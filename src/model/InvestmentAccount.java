package model;

import java.util.ArrayList;
import java.util.List;

public class InvestmentAccount extends Account {
    private static final double REQUIRED_MIN_DEPOSIT = 500.00;
    private List<Transaction> transactions;

    public InvestmentAccount(String accountNumber, double balance, String branch,
                             Customer owner, double minOpeningDeposit) {
        super(accountNumber, balance, branch, owner);
        this.transactions = new ArrayList<>();
        // Validate that the provided minOpeningDeposit meets the requirement
        if (minOpeningDeposit < REQUIRED_MIN_DEPOSIT) {
            throw new IllegalArgumentException("Minimum opening deposit must be at least " + REQUIRED_MIN_DEPOSIT);
        }
        // Validate initial balance meets minimum requirement
        if (balance < REQUIRED_MIN_DEPOSIT) {
            throw new IllegalArgumentException("Initial balance must be at least " + REQUIRED_MIN_DEPOSIT + " for Investment Account");
        }
    }

    // Additional constructor without minOpeningDeposit parameter
    public InvestmentAccount(String accountNumber, double balance, String branch, Customer owner) {
        super(accountNumber, balance, branch, owner);
        this.transactions = new ArrayList<>();
        // Validate initial balance meets minimum requirement
        if (balance < REQUIRED_MIN_DEPOSIT) {
            throw new IllegalArgumentException("Initial balance must be at least " + REQUIRED_MIN_DEPOSIT + " for Investment Account");
        }
    }

    public double getMinOpeningDeposit() {
        return REQUIRED_MIN_DEPOSIT;
    }

    @Override
    public boolean withdraw(double amount) {
        // Investment account allows withdrawals as per requirements
        if (validateWithdrawal(amount)) {
            setBalance(getBalance() - amount);
            Transaction transaction = new Transaction("WITHDRAWAL", "Investment withdrawal", amount, this, getBalance());
            transactions.add(transaction);
            return true;
        }
        return false;
    }

    @Override
    public void calculateInterest() {
        // Calculate higher interest for investment account - 5% monthly
        double interest = getBalance() * 0.05;
        if (interest > 0) {
            setBalance(getBalance() + interest);
            Transaction transaction = new Transaction("INTEREST", "Investment interest", interest, this, getBalance());
            transactions.add(transaction);
        }
    }

    // Validate that initial deposit meets minimum requirement
    public boolean validateInitialDeposit() {
        return getBalance() >= REQUIRED_MIN_DEPOSIT;
    }

    // Add account type method (make sure it's also in the Account class as abstract)
    public String getAccountType() {
        return "INVESTMENT";
    }

    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            setBalance(getBalance() + amount);
            Transaction transaction = new Transaction("DEPOSIT", "Investment deposit", amount, this, getBalance());
            transactions.add(transaction);
        }
    }

    // Helper method to validate withdrawal
    protected boolean validateWithdrawal(double amount) {
        return amount > 0 && amount <= getBalance();
    }

    // Get transactions for this account
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    @Override
    public String toString() {
        return "InvestmentAccount{" +
                "accountNumber='" + getAccountNumber() + '\'' +
                ", balance=" + getBalance() +
                ", branch='" + getBranch() + '\'' +
                ", owner=" + (getOwner() != null ? getOwner().getCustomerId() : "null") +
                ", minOpeningDeposit=" + REQUIRED_MIN_DEPOSIT +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InvestmentAccount that = (InvestmentAccount) o;
        return getAccountNumber().equals(that.getAccountNumber());
    }

    @Override
    public int hashCode() {
        return getAccountNumber().hashCode();
    }
}