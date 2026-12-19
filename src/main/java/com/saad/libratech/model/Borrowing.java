package com.saad.libratech.model;

import java.time.LocalDate;
import java.time.ZoneId;

public class Borrowing {
    private final String id;
    private final String memberId;
    private final String bookId;
    private final LocalDate borrowingDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Borrowing(
            String id,
            String memberId,
            String bookId,
            LocalDate borrowingDate,
            LocalDate dueDate,
            LocalDate returnDate
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Borrowing ID cannot be empty");
        }
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty");
        }
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("Book ID cannot be empty");
        }
        if (borrowingDate == null) {
            throw new IllegalArgumentException("Borrowing date cannot be empty");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date cannot be empty");
        }
        if (dueDate.isBefore(borrowingDate)) {
            throw new IllegalArgumentException("Due date cannot be before borrowing date");
        }
        if (returnDate != null && returnDate.isBefore(borrowingDate)) {
            throw new IllegalArgumentException("Return date cannot be before borrowing date");
        }

        this.id = id.strip();
        this.memberId = memberId.strip();
        this.bookId = bookId.strip();
        this.borrowingDate = borrowingDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getBookId() {
        return bookId;
    }

    public LocalDate getBorrowingDate() {
        return borrowingDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public Status getStatus() {
        return returnDate == null ? Status.BORROWED : Status.RETURNED;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue() {
        return returnDate == null && dueDate.isAfter(LocalDate.now(ZoneId.systemDefault()));
    }

    public void markAsReturned(LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }
        if (returnDate.isBefore(borrowingDate)) {
            throw new IllegalArgumentException("Return date cannot be before borrowing date");
        }
        if (this.returnDate != null) {
            throw new IllegalStateException("Book has already been returned");
        }

        this.returnDate = returnDate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Borrowing other)) {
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
                "Member ID: " + memberId + "\n" +
                "Book ID: " + bookId + "\n" +
                "Borrowing Date: " + borrowingDate + "\n" +
                "Due Date: " + dueDate + "\n" +
                "Return Date: " + (returnDate != null ? returnDate : "Not returned") + "\n" +
                "Status: " + getStatus() + "\n" +
                "========================";
    }
}
