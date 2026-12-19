package com.saad.libratech.model;

import com.saad.libratech.util.ValidationUtils;

import java.time.LocalDate;
import java.time.ZoneId;

public class Member {
    private final String id;
    private String fullName;
    private String email;
    private String phone;
    private final LocalDate registrationDate;
    private boolean active;

    public Member(
            String id,
            String fullName,
            String email,
            String phone,
            LocalDate registrationDate,
            boolean active
    ) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty");
        }

        if (registrationDate == null) {
            throw new IllegalArgumentException("Registration date cannot be null");
        }

        if (registrationDate.isAfter(LocalDate.now(ZoneId.systemDefault()))) {
            throw new IllegalArgumentException("Registration date cannot be in the future");
        }

        validateInformation(fullName, email, phone);

        this.id = id.strip();
        this.fullName = fullName.strip();
        this.email = email.strip();
        this.phone = phone.strip();
        this.registrationDate = registrationDate;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public void updateInformation(String fullName, String email, String phone) {
        // Validate information
        validateInformation(fullName, email, phone);

        // Update fields
        this.fullName = fullName.strip();
        this.email = email.strip();
        this.phone = phone.strip();
    }

    private void validateInformation(String fullName, String email, String phone) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name cannot be empty");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be empty");
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("Phone number cannot be empty");

        if (!ValidationUtils.isValidEmail(email)) throw new IllegalArgumentException("Invalid email format");
        if (!ValidationUtils.isValidPhone(phone)) throw new IllegalArgumentException("Invalid phone number format");

    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Member other)) {
            return false;
        }

        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "========================\n" +
                "ID: " + id + "\n" +
                "Full Name: " + fullName + "\n" +
                "Email: " + email + "\n" +
                "Phone: " + phone + "\n" +
                "Registration Date: " + registrationDate + "\n" +
                "Active: " + active + "\n" +
                "========================";
    }

}
