package com.saad.libratech.repository.csv;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.saad.libratech.model.Book;
import com.saad.libratech.model.Category;
import com.saad.libratech.repository.BookRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvBookRepository implements BookRepository {

    private final Path filePath;
    private static final String[] CSV_HEADER = {
            "id", "isbn", "title", "author",
            "category", "publicationYear",
            "totalCopies", "availableCopies"
    };

    public CsvBookRepository(String filePath) {
        this.filePath = Path.of(filePath);
    }

    @Override
    public Book save(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }

        try {
            ensureFileExists();

            List<Book> books = findAll();

            // Check duplicate ID
            if (books.stream().anyMatch(b -> b.getId().equals(book.getId()))) {
                throw new IllegalArgumentException(
                        "Book with the same ID already exists"
                );
            }

            // Check duplicate ISBN
            if (books.stream().anyMatch(b -> b.getIsbn().equals(book.getIsbn()))) {
                throw new IllegalArgumentException(
                        "Book with the same ISBN already exists"
                );
            }

            String[] row = {
                    book.getId(),
                    book.getIsbn(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory().name(),
                    String.valueOf(book.getPublicationYear()),
                    String.valueOf(book.getTotalCopies()),
                    String.valueOf(book.getAvailableCopies())
            };

            // 1. Check whether the file needs a newline
            if (Files.size(filePath) > 0) {
                String content = Files.readString(filePath, StandardCharsets.UTF_8);

                if (!content.endsWith("\n") && !content.endsWith("\r")) {
                    Files.writeString(
                            filePath,
                            System.lineSeparator(),
                            StandardCharsets.UTF_8,
                            StandardOpenOption.APPEND
                    );
                }
            }

            // 2. Open the CSV writer and append the new record
            try (CSVWriter writer = new CSVWriter(
                    Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.APPEND),
                    ICSVWriter.DEFAULT_SEPARATOR,
                    ICSVWriter.NO_QUOTE_CHARACTER,
                    ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                    ICSVWriter.DEFAULT_LINE_END
            )) {

                writer.writeNext(row);
            }

            return book;

        } catch (IOException e) {
            throw new RuntimeException("Error saving book to CSV file", e);
        }
    }

    @Override
    public Optional<Book> findById(String id) {
        if (id == null || id.isEmpty()) {
            return Optional.empty();
        }

        return findAll()
                .stream()
                .filter(book -> book.getId().equals(id.strip()))
                .findFirst();
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        if (isbn == null || isbn.isEmpty()) {
            return Optional.empty();
        }

        return findAll()
                .stream()
                .filter(book -> book.getIsbn().equals(isbn.strip()))
                .findFirst();
    }

    @Override
    public List<Book> findByTitle(String title) {
        if (title == null || title.isBlank()) {
            return List.of();
        }

        String normalizedTitle = title.strip().toLowerCase();

        return findAll().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(normalizedTitle))
                .toList();
    }

    @Override
    public List<Book> findByCategory(Category category) {
        if (category == null) {
            return List.of();
        }


        return findAll().stream()
                .filter(book -> book.getCategory() == category)
                .toList();
    }

    @Override
    public List<Book> findAvailableBooks() {
        return findAll().stream()
                .filter(book -> book.getAvailableCopies() > 0)
                .toList();
    }

    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(
                Files.newBufferedReader(filePath, StandardCharsets.UTF_8))
                .withSkipLines(1)
                .build()) {

            String[] row;

            while ((row = reader.readNext()) != null) {
                Book book = mapRowToBook(row);
                books.add(book);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Error reading books CSV file", e);
        }

        return books;
    }

    @Override
    public boolean update(Book book) {
        List<Book> books = findAll();

        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(book.getId())) {
                books.set(i, book);
                modifyCsvFile(books);
                return true;
            }
        }
        return false;
    }

    private void modifyCsvFile(List<Book> books) {
        try (CSVWriter writer = new CSVWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING),
                ICSVWriter.DEFAULT_SEPARATOR,
                ICSVWriter.DEFAULT_QUOTE_CHARACTER,
                ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                ICSVWriter.DEFAULT_LINE_END)) {

            writer.writeNext(CSV_HEADER, false);

            // Write all books
            books.forEach(book -> writer.writeNext(mapBookToRow(book), false));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        List<Book> books = findAll();

        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(id)) {
                books.remove(i);
                modifyCsvFile(books);
                return true;
            }
        }

        return false;
    }

    private Book mapRowToBook(String[] row) {

        if (row.length != 8) {
            throw new IllegalArgumentException("Invalid book CSV record");
        }

        String id = row[0];
        String isbn = row[1];
        String title = row[2];
        String author = row[3];

        Category category = Category.valueOf(row[4].strip().toUpperCase().replace(" ", "_"));

        int publicationYear = Integer.parseInt(row[5]);
        int totalCopies = Integer.parseInt(row[6]);
        int availableCopies = Integer.parseInt(row[7]);

        return new Book(
                id,
                isbn,
                title,
                author,
                category,
                publicationYear,
                totalCopies,
                availableCopies
        );
    }

    private String[] mapBookToRow(Book book) {
        return new String[]{
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory().name(),
                String.valueOf(book.getPublicationYear()),
                String.valueOf(book.getTotalCopies()),
                String.valueOf(book.getAvailableCopies())
        };
    }

    private void ensureFileExists() throws IOException {
        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {
            try (CSVWriter writer = new CSVWriter(
                    Files.newBufferedWriter(
                            filePath,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING
                    ))) {

                writer.writeNext(new String[]{
                        "id",
                        "isbn",
                        "title",
                        "author",
                        "category",
                        "publicationYear",
                        "totalCopies",
                        "availableCopies"
                });
            }
        }
    }
}
