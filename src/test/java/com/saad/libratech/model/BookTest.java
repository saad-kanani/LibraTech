package com.saad.libratech.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void trimsTextFieldsAfterValidation() {
        Book book = new Book(" B-1 ", " 123 ", " Title ", " Author ",
                Category.FICTION, LocalDate.now().getYear(), 2, 1);

        assertEquals("B-1", book.getId());
        assertEquals("123", book.getIsbn());
        assertEquals("Title", book.getTitle());
        assertEquals("Author", book.getAuthor());
    }

    @Test
    void rejectsInvalidCopyCountsAtConstruction() {
        assertThrows(IllegalArgumentException.class, () -> newBook(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> newBook(2, -1));
        assertThrows(IllegalArgumentException.class, () -> newBook(2, 3));
    }

    @Test
    void borrowingDecreasesAvailableCopiesAndRejectsWhenEmpty() {
        Book book = newBook(2, 1);

        book.borrowCopies();
        assertEquals(0, book.getAvailableCopies());
        assertThrows(IllegalArgumentException.class, book::borrowCopies);
        assertEquals(0, book.getAvailableCopies());
    }

    @Test
    void returningIncreasesAvailableCopiesAndRejectsWhenNoneAreBorrowed() {
        Book book = newBook(2, 1);

        book.returnCopies();
        assertEquals(2, book.getAvailableCopies());
        assertThrows(IllegalArgumentException.class, book::returnCopies);
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void addingCopiesIncreasesTotalAndAvailableCopies() {
        Book book = newBook(4, 2);

        book.addCopies(3);

        assertEquals(7, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void rejectsNegativeCopiesToAddWithoutChangingInventory() {
        Book book = newBook(4, 2);

        assertThrows(IllegalArgumentException.class, () -> book.addCopies(-1));

        assertEquals(4, book.getTotalCopies());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void rejectsCopyCountOverflowWithoutChangingInventory() {
        Book book = newBook(Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> book.addCopies(1));

        assertEquals(Integer.MAX_VALUE, book.getTotalCopies());
        assertEquals(Integer.MAX_VALUE, book.getAvailableCopies());
    }

    @Test
    void changesTitleSuccessfully() {
        Book book = newBook(4, 2);

        book.changeTitle("Effective Java");

        assertEquals("Effective Java", book.getTitle());
    }

    @Test
    void rejectsNullOrEmptyOrWhitespaceTitle() {
        Book book = newBook(4, 2);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> book.changeTitle("")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> book.changeTitle(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> book.changeTitle("   "))
        );
    }

    private static Book newBook(int totalCopies, int availableCopies) {
        return new Book("B-1", "123", "Title", "Author", Category.FICTION,
                LocalDate.now().getYear(), totalCopies, availableCopies);
    }
}

