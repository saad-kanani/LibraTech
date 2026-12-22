package com.saad.libratech.model;

import java.time.LocalDate;
import java.time.ZoneId;

public class Book {

    private final String id;
    private String isbn;
    private String title;
    private String author;
    private Category category;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;

    public Book(
            String id,
            String isbn,
            String title,
            String author,
            Category category,
            int publicationYear,
            int totalCopies,
            int availableCopies
    ) {

        // Validate required text fields
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Book ID cannot be empty");
        }
        // Validate copies
        if (totalCopies < 0) {
            throw new IllegalArgumentException("Total copies cannot be negative");
        }
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies out of range");
        }

        validateInformation(isbn, title, author, category, publicationYear);

        // Initialize fields
        this.id = id.strip();
        this.isbn = isbn.strip();
        this.title = title.strip();
        this.author = author.strip();
        this.category = category;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Category getCategory() {
        return category;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void changeTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        this.title = title.trim();
    }

    public void changeCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }

        this.category = category;
    }

    public void changeAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        this.author = author.trim();
    }

    public void changePublicationYear(int publicationYear) {
        if (publicationYear <= 0) {
            throw new IllegalArgumentException("Invalid publication year");
        }

        this.publicationYear = publicationYear;
    }

    public void borrowCopies() {
        if (availableCopies == 0) {
            throw new IllegalArgumentException("No copies available");
        }
        availableCopies--;
    }

    public void returnCopies() {
        if (availableCopies >= totalCopies) {
            throw new IllegalArgumentException("No borrowed copies to return");
        }
        availableCopies++;
    }

    public void addCopies(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        int updatedTotalCopies = Math.addExact(totalCopies, quantity);
        int updatedAvailableCopies = Math.addExact(availableCopies, quantity);
        totalCopies = updatedTotalCopies;
        availableCopies = updatedAvailableCopies;
    }

    public void updateInformation(String isbn, String title, String author, Category category, int publicationYear) {
        validateInformation(isbn, title, author, category, publicationYear);

        this.isbn = isbn.strip();
        this.title = title.strip();
        this.author = author.strip();
        this.category = category;
        this.publicationYear = publicationYear;

    }

    private void validateInformation(String isbn, String title, String author, Category category, int publicationYear) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN cannot be empty");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }

        if (publicationYear < 1 || publicationYear > LocalDate.now(ZoneId.systemDefault()).getYear()) {
            throw new IllegalArgumentException("Publication year out of range");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Book other)) {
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
                "ISBN: " + isbn + "\n" +
                "Title: " + title + "\n" +
                "Author: " + author + "\n" +
                "Category: " + category + "\n" +
                "Publication Year: " + publicationYear + "\n" +
                "Total Copies: " + totalCopies + "\n" +
                "Available Copies: " + availableCopies + "\n" +
                "========================";
    }
}