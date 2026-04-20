package re.hackathon01.repository;

import re.hackathon01.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();

    Optional<Book> findById(Long id);

    Book save(Book book);

    Optional<Book> update(Long id, Book book);

    boolean deleteById(Long id);
}
