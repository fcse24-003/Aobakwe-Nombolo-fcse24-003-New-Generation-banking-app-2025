package model;

public class SavingsAccount extends Account {

    public SavingsAccount(String accountNumber, double balance, String branch, Customer owner) {
        super(accountNumber, balance, branch, owner);
    }

    @Override
    public boolean withdraw(double amount) {

        return false;
    }

    @Override
    public void calculateInterest() {
        // Calculate monthly interest - 0.05% monthly as previously defined
        double interest = balance * 0.0005;
        if (interest > 0) {
            balance += interest;
            // Create interest transaction
            Transaction transaction = new Transaction("INTEREST", "Monthly interest", interest, this, balance);
            transactions.add(transaction);
        }
    }

    // Override deposit to ensure only deposits are allowed
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            Transaction transaction = new Transaction("DEPOSIT", "Savings deposit", amount, this, balance);
            transactions.add(transaction);
        }
    }
}