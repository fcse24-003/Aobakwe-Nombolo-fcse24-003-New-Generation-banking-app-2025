package model;

import java.util.ArrayList;
import java.util.List;

public class Customer extends Person {
    private String customerId;
    private List<Account> accounts;

    public Customer() {
        super();
        this.accounts = new ArrayList<>();
    }

    // Minimal constructors to avoid duplicates:

    // For creating new customers without personId
    public Customer(String customerId, String firstname, String surname, String contact, String email, String password) {
        super(null, firstname, surname, contact, email, password);
        this.customerId = customerId;
        this.accounts = new ArrayList<>();
    }

    // For loading existing customers with personId
    public Customer(String customerId, String personId, String firstname, String surname, String contact, String email, String password) {
        super(personId, firstname, surname, contact, email, password);
        this.customerId = customerId;
        this.accounts = new ArrayList<>();
    }

    // Getters and setters
    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    public void addAccount(Account account) {
        if (account != null && !accounts.contains(account)) {
            accounts.add(account);
        }
    }

    public void removeAccount(Account account) {
        accounts.remove(account);
    }

    public boolean validateCustomerLogin(String customerId, String password) {
        return this.customerId.equals(customerId) && getPassword().equals(password);
    }

    public String getFullName() {
        return getFirstname() + " " + getSurname();
    }

    @Override
    public String toString() {
        return String.format("Customer[ID: %s, PersonID: %s, Name: %s %s, Email: %s]",
                customerId, getPersonId(), getFirstname(), getSurname(), getEmail());
    }
}