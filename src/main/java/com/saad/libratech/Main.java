package com.saad.libratech;

import com.saad.libratech.model.Book;
import com.saad.libratech.repository.BookRepository;
import com.saad.libratech.repository.csv.CsvBookRepository;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        BookRepository bookRepository =
                new CsvBookRepository("data/books.csv");

//        List<Book> books = bookRepository.findAll();
//
//        for (Book book : books) {
//            System.out.println(book);
//        }
//
//        System.out.println("Total books: " + books.size());

        List<Book> books = bookRepository.findAvailableBooks();

        for (Book book : books) {
            System.out.println(book);
        }
    }
}
