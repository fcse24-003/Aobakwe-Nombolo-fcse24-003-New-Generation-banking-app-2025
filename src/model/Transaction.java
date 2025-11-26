package model;

import java.util.Date;

public class Transaction {
    private String transactionId;
    private Date date;
    private String type;
    private String description;
    private double amount;
    private Account account;
    private double resultingBalance;

    public Transaction(String type, String description, double amount, Account account, double resultingBalance) {
        this.transactionId = generateTransactionId(); // Use the method instead of direct assignment
        this.date = new Date();
        this.type = type;
        this.description = description;
        this.amount = amount;
        this.account = account;
        this.resultingBalance = resultingBalance;
    }

    // Alternative constructor if you need all parameters
    public Transaction(String transactionId, Date date, String type, String description,
                       double amount, Account account, double resultingBalance) {
        this.transactionId = transactionId;
        this.date = date;
        this.type = type;
        this.description = description;
        this.amount = amount;
        this.account = account;
        this.resultingBalance = resultingBalance;
    }

    public String getTransactionId() { return transactionId; }
    public Date getDate() { return date; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public Account getAccount() { return account; }
    public double getResultingBalance() { return resultingBalance; }

    // Make this method private since it's only used internally
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    @Override
    public String toString() {
        return String.format("Transaction[ID: %s, Type: %s, Amount: $%.2f, Balance: $%.2f, Date: %s]",
                transactionId, type, amount, resultingBalance, date);
    }
}