package com.saad.libratech.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BorrowingTest {

    @Test
    void trimsIdentifiersAndStartsAsBorrowed() {
        Borrowing borrowing = new Borrowing(" L-1 ", " M-1 ", " B-1 ",
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(7), null);

        assertAll(
                () -> assertEquals("L-1", borrowing.getId()),
                () -> assertEquals("M-1", borrowing.getMemberId()),
                () -> assertEquals("B-1", borrowing.getBookId()),
                () -> assertNull(borrowing.getReturnDate()),
                () -> assertFalse(borrowing.isReturned()),
                () -> assertEquals(Status.BORROWED, borrowing.getStatus())
        );
    }

    @Test
    void rejectsMissingIdentifiersAndInvalidDates() {
        LocalDate start = LocalDate.now().minusDays(2);
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing(" ", "M-1", "B-1", start, start, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", null, "B-1", start, start, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", "M-1", " ", start, start, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", "M-1", "B-1", null, start, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", "M-1", "B-1", start, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", "M-1", "B-1", start, start.minusDays(1), null));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrowing("L-1", "M-1", "B-1", start, start, start.minusDays(1)));
    }

    @Test
    void canBeMarkedReturnedAndCannotBeReturnedTwice() {
        LocalDate borrowingDate = LocalDate.now().minusDays(5);
        LocalDate returnDate = LocalDate.now().minusDays(1);
        Borrowing borrowing = new Borrowing("L-1", "M-1", "B-1", borrowingDate,
                LocalDate.now().plusDays(2), null);

        borrowing.markAsReturned(returnDate);

        assertAll(
                () -> assertEquals(returnDate, borrowing.getReturnDate()),
                () -> assertTrue(borrowing.isReturned()),
                () -> assertEquals(Status.RETURNED, borrowing.getStatus())
        );
        assertThrows(IllegalStateException.class, () -> borrowing.markAsReturned(LocalDate.now()));
    }

    @Test
    void rejectsInvalidReturnDatesWithoutChangingBorrowing() {
        LocalDate borrowingDate = LocalDate.now().minusDays(3);
        Borrowing borrowing = new Borrowing("L-1", "M-1", "B-1", borrowingDate,
                LocalDate.now().plusDays(7), null);

        assertThrows(IllegalArgumentException.class, () -> borrowing.markAsReturned(null));
        assertThrows(IllegalArgumentException.class,
                () -> borrowing.markAsReturned(borrowingDate.minusDays(1)));
        assertNull(borrowing.getReturnDate());
        assertFalse(borrowing.isReturned());
    }

    @Test
    void equalityAndHashCodeUseBorrowingId() {
        LocalDate today = LocalDate.now();
        Borrowing first = new Borrowing("L-1", "M-1", "B-1", today, today.plusDays(7), null);
        Borrowing sameId = new Borrowing("L-1", "M-2", "B-2", today, today.plusDays(3), today);

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, new Borrowing("L-2", "M-1", "B-1", today, today.plusDays(7), null));
    }
}


