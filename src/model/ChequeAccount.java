package model;

public class ChequeAccount extends Account {
    private String employerName;
    private String companyAddress;

    public ChequeAccount(String accountNumber, double balance, String branch,
                         Customer owner, String employerName, String companyAddress) {
        super(accountNumber, balance, branch, owner);
        this.employerName = employerName;
        this.companyAddress = companyAddress;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    @Override
    public boolean withdraw(double amount) {
        // Cheque account allows withdrawals of any amount
        if (validateWithdrawal(amount)) {
            balance -= amount;
            Transaction transaction = new Transaction("WITHDRAWAL", "Cheque withdrawal", amount, this, balance);
            transactions.add(transaction);
            return true;
        }
        return false;
    }

    @Override
    public void calculateInterest() {
        // Cheque accounts typically don't earn interest
        // No interest calculation for cheque accounts as per requirements
    }

    // Process cheque deposit - similar to deposit but with cheque-specific logic
    public boolean processCheque(double amount) {
        if (amount <= 0) {
            return false;
        }

        // Cheque processing logic (could include clearance period, etc.)
        balance += amount;

        // Create cheque-specific transaction
        Transaction transaction = new Transaction("CHEQUE", "Cheque deposit processing", amount, this, balance);
        transactions.add(transaction);

        return true;
    }

    // Override deposit to handle regular deposits differently from cheques
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            Transaction transaction = new Transaction("DEPOSIT", "Cash deposit", amount, this, balance);
            transactions.add(transaction);
        }
    }

    // Validate that employment information is provided
    public boolean validateEmploymentInfo() {
        return employerName != null && !employerName.trim().isEmpty() &&
                companyAddress != null && !companyAddress.trim().isEmpty();
    }
}