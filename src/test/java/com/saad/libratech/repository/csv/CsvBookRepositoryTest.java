package com.saad.libratech.repository.csv;

import com.saad.libratech.model.Book;
import com.saad.libratech.model.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvBookRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void saveCreatesParentDirectoriesAndRoundTripsBook() {
        CsvBookRepository repository = repositoryAt(tempDir.resolve("nested/books.csv"));
        Book book = book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 4, 2);

        assertSame(book, repository.save(book));

        assertAll(
                () -> assertTrue(Files.exists(tempDir.resolve("nested/books.csv"))),
                () -> assertEquals(List.of(book), repository.findAll()),
                () -> assertEquals(book, repository.findById(" B-1 ").orElseThrow()),
                () -> assertEquals(book, repository.findByIsbn(" 978-1 ").orElseThrow())
        );
    }

    @Test
    void savingToAnEmptyFileWritesHeaderBeforeRecords() throws IOException {
        Path file = tempDir.resolve("books.csv");
        Files.createFile(file);
        CsvBookRepository repository = repositoryAt(file);

        repository.save(book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 2, 1));

        assertEquals(1, repository.findAll().size());
        assertTrue(Files.readString(file).startsWith("id,isbn,title,author,category"));
    }

    @Test
    void rejectsDuplicateIdsAndIsbns() {
        CsvBookRepository repository = repositoryAt(tempDir.resolve("books.csv"));
        repository.save(book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 2, 1));

        assertThrows(IllegalArgumentException.class,
                () -> repository.save(book("B-1", "978-2", "Other Title", Category.FICTION, 1, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> repository.save(book("B-2", "978-1", "Other Title", Category.FICTION, 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void searchesByTitleCategoryIsbnAndAvailability() {
        CsvBookRepository repository = repositoryAt(tempDir.resolve("books.csv"));
        Book programming = book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 3, 1);
        Book fiction = book("B-2", "978-2", "The Clean Sea", Category.FICTION, 2, 0);
        repository.save(programming);
        repository.save(fiction);

        assertAll(
                () -> assertEquals(List.of(programming), repository.findByTitle(" CLEAN ")),
                () -> assertTrue(repository.findByTitle(" ").isEmpty()),
                () -> assertEquals(List.of(fiction), repository.findByCategory(Category.FICTION)),
                () -> assertTrue(repository.findByCategory(null).isEmpty()),
                () -> assertEquals(List.of(programming), repository.findAvailableBooks()),
                () -> assertTrue(repository.findById(null).isEmpty()),
                () -> assertTrue(repository.findByIsbn("").isEmpty()),
                () -> assertTrue(repository.findById("missing").isEmpty())
        );
    }

    @Test
    void updateRewritesRecordsAndDeleteRemovesById() {
        CsvBookRepository repository = repositoryAt(tempDir.resolve("books.csv"));
        repository.save(book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 3, 1));
        repository.save(book("B-2", "978-2", "History", Category.HISTORY, 1, 1));
        Book updated = book("B-1", "978-1", "Clean Code, Revised", Category.PROGRAMMING, 4, 2);

        assertTrue(repository.update(updated));
        assertEquals(updated, repository.findById("B-1").orElseThrow());
        assertFalse(repository.update(book("missing", "978-9", "Missing", Category.OTHER, 1, 1)));

        assertTrue(repository.deleteById("B-2"));
        assertFalse(repository.deleteById("missing"));
        assertEquals(List.of(updated), repository.findAll());
    }

    @Test
    void appendsCorrectlyWhenExistingFileHasNoTrailingNewline() throws IOException {
        Path file = tempDir.resolve("books.csv");
        Files.writeString(file, "id,isbn,title,author,category,publicationYear,totalCopies,availableCopies");
        CsvBookRepository repository = repositoryAt(file);

        repository.save(book("B-1", "978-1", "Clean Code", Category.PROGRAMMING, 2, 1));

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void rejectsMalformedCsvRows() throws IOException {
        Path file = tempDir.resolve("malformed.csv");
        Files.writeString(file, "id,isbn,title,author,category,publicationYear,totalCopies,availableCopies\nB-1,978-1,Title\n");
        CsvBookRepository repository = repositoryAt(file);

        assertThrows(IllegalArgumentException.class, repository::findAll);
    }

    private CsvBookRepository repositoryAt(Path file) {
        return new CsvBookRepository(file.toString());
    }

    private static Book book(String id, String isbn, String title, Category category,
                             int totalCopies, int availableCopies) {
        return new Book(id, isbn, title, "Test Author", category,
                LocalDate.now().getYear(), totalCopies, availableCopies);
    }
}


