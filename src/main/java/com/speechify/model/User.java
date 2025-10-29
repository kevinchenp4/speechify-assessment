package com.speechify.model;
import java.time.LocalDate;
import java.util.Objects;

public class User {
    private String id;
    private String firstName;
    private String surname;
    private String email;
    private LocalDate dateOfBirth;
    private Client client;
    private boolean hasCreditLimit;
    private double creditLimit;

    public User() {

    }

    public User(String id,String firstName, String surname, String email,LocalDate dateOfBirth, Client client) {
        this.id = id;
        this.firstName = firstName;
        this.surname = surname;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.client = client;
    }
    public String getId() {return id;}
    public void setId(String id) {this.id = id;}

    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName= firstName;}

    public String getSurname() {return surname;}
    public void setSurname(String surname) {this.surname = surname;}
    
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    
    public LocalDate getDateOfBirth() {return dateOfBirth;}
    public void setDateOfBirth(LocalDate dateOfBirth) {this.dateOfBirth = dateOfBirth;}
    
    public Client getClient() {return client;}
    public void setClient(Client client) {this.client = client;}

    public boolean isHasCreditLimit() {return hasCreditLimit;}
    public void setHasCreditLimit(boolean hasCreditLimit) {this.hasCreditLimit = hasCreditLimit;}

    public double getCreditLimit() {return creditLimit;}
    public void setCreditLimit(double creditLimit) {this.creditLimit = creditLimit;}

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}