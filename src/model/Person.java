package model;

public class Person {
    private String personId; // Now strictly 9 digits
    private String firstname;
    private String surname;
    private String contact;
    private String email;
    private String password;

    public Person() {}

    public Person(String personId, String firstname, String surname, String contact, String email, String password) {
        setPersonId(personId); // Use setter for validation
        this.firstname = firstname;
        this.surname = surname;
        this.contact = contact;
        this.email = email;
        this.password = password;
    }

    // Getters and setters with validation
    public String getPersonId() { return personId; }

    public void setPersonId(String personId) {
        if (personId != null && personId.matches("^[0-9]{9}$")) {
            this.personId = personId;
        } else {
            throw new IllegalArgumentException("Person ID must be exactly 9 digits");
        }
    }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() {
        return firstname + " " + surname;
    }

    // Login validation
    public boolean validateLogin(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }

    // Static method to validate person_id format
    public static boolean isValidPersonId(String personId) {
        return personId != null && personId.matches("^[0-9]{9}$");
    }
}