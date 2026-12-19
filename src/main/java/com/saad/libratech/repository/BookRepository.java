package com.saad.libratech.repository;

import com.saad.libratech.model.Book;
import com.saad.libratech.model.Category;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends CrudRepository<Book, String> {
    Optional<Book> findByIsbn(String isbn);

    List<Book> findByTitle(String title);

    List<Book> findByCategory(Category category);

    List<Book> findAvailableBooks();
}
