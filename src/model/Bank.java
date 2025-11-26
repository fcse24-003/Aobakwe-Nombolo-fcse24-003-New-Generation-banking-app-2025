package model;


public class Bank {
    private String bankId;
    private String bankName;
    private String username;
    private String password;

    public Bank() {}

    public Bank(String bankId, String bankName, String username, String password) {
        this.bankId = bankId;
        this.bankName = bankName;
        this.username = username;
        this.password = password;
    }

    // Getters and setters
    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Bank login validation
    public boolean validateBankLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}