package com.saad.libratech.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void trimsInformationAndPreservesRegistrationDetails() {
        LocalDate registrationDate = LocalDate.now().minusDays(2);
        Member member = new Member(" M-1 ", " Ada Lovelace ", " adasdfsfds@example.com ",
                " 0612345678 ", registrationDate, true);

        assertAll(
                () -> assertEquals("M-1", member.getId()),
                () -> assertEquals("Ada Lovelace", member.getFullName()),
                () -> assertEquals("adasdfsfds@example.com", member.getEmail()),
                () -> assertEquals("0612345678", member.getPhone()),
                () -> assertEquals(registrationDate, member.getRegistrationDate()),
                () -> assertTrue(member.isActive())
        );
    }

    @Test
    void rejectsInvalidRequiredFieldsAndRegistrationDates() {
        LocalDate today = LocalDate.now();
        assertThrows(IllegalArgumentException.class,
                () -> new Member("  ", "Name", "name@example.com", "0612345678", today, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M-1", null, "name@example.com", "0612345678", today, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M-1", "Name", "bad-email", "0612345678", today, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M-1", "Name", "name@example.com", "123", today, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M-1", "Name", "name@example.com", "0612345678", null, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M-1", "Name", "name@example.com", "0612345678", today.plusDays(1), true));
    }

    @Test
    void allowsTodayAndPastRegistrationDatesAndSupportsActivation() {
        Member member = newMember(LocalDate.now(), false);
        assertFalse(member.isActive());

        member.activate();
        assertTrue(member.isActive());
        member.deactivate();
        assertFalse(member.isActive());

        assertDoesNotThrow(() -> newMember(LocalDate.now().minusYears(1), true));
    }

    @Test
    void updatesInformationOnlyWhenAllValuesAreValid() {
        Member member = newMember(LocalDate.now().minusDays(1), true);

        member.updateInformation(" Grace Hopper ", " grace@example.org ", " 0712345678 ");

        assertAll(
                () -> assertEquals("Grace Hopper", member.getFullName()),
                () -> assertEquals("grace@example.org", member.getEmail()),
                () -> assertEquals("0712345678", member.getPhone())
        );

        assertThrows(IllegalArgumentException.class,
                () -> member.updateInformation("Changed", "changed@example.org", "invalid"));
        assertAll(
                () -> assertEquals("Grace Hopper", member.getFullName()),
                () -> assertEquals("grace@example.org", member.getEmail()),
                () -> assertEquals("0712345678", member.getPhone())
        );
    }

    @Test
    void equalityAndHashCodeUseMemberId() {
        Member first = newMember(LocalDate.now(), true);
        Member sameId = new Member("M-1", "Another Person", "other@example.com",
                "+212612345678", LocalDate.now().minusDays(3), false);

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, new Member("M-2", "Ada Lovelace", "ada@example.com",
                "0612345678", LocalDate.now(), true));
    }

    private static Member newMember(LocalDate registrationDate, boolean active) {
        return new Member("M-1", "Ada Lovelace", "adadsfssd@example.com", "0612345678",
                registrationDate, active);
    }
}


