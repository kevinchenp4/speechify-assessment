package com.speechify.service;

import java.time.LocalDate;
import java.time.Period;

public class ValidationService {
    public boolean isValidAge(LocalDate dateOfBirth) {
        if(dateOfBirth == null) return false;
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        return age >= 21;
    }
    public boolean isValidUserData(String firstname, String surname, String email) {
        return firstname !=null && !firstname.trim().isEmpty() && 
                surname !=null && !surname.trim().isEmpty() &&
                email != null && !email.trim().isEmpty();
    }
}