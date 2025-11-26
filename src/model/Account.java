package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    protected String accountNumber;
    protected double balance;
    protected String branch;
    protected Customer owner;
    protected List<Transaction> transactions;

    public Account(String accountNumber, double balance, String branch, Customer owner) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.branch = branch;
        this.owner = owner;
        this.transactions = new ArrayList<Transaction>(); // Fixed: Added ArrayList import
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getBranch() { return branch; }
    public Customer getOwner() { return owner; }
    public List<Transaction> getTransactions() { return transactions; }

    public void setBalance(double balance) { this.balance = balance; }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            // Fixed: Use proper Transaction constructor
            Transaction transaction = new Transaction("DEP", "Deposit", amount, this, balance);
            transactions.add(transaction);
        }
    }

    public abstract boolean withdraw(double amount);
    public abstract void calculateInterest();

    protected boolean validateWithdrawal(double amount) {
        return amount > 0 && amount <= balance;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
}