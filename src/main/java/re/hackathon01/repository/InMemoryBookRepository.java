package re.hackathon01.repository;

import org.springframework.stereotype.Repository;
import re.hackathon01.model.Book;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository implements BookRepository {
    private final Map<Long, Book> storage = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public synchronized List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        for (Book book : storage.values()) {
            books.add(copy(book));
        }
        return books;
    }

    @Override
    public synchronized Optional<Book> findById(Long id) {
        return Optional.ofNullable(storage.get(id)).map(this::copy);
    }

    @Override
    public synchronized Book save(Book book) {
        long id = sequence.incrementAndGet();
        Book stored = copy(book);
        stored.setId(id);
        storage.put(id, stored);
        return copy(stored);
    }

    @Override
    public synchronized Optional<Book> update(Long id, Book book) {
        if (!storage.containsKey(id)) {
            return Optional.empty();
        }
        Book stored = copy(book);
        stored.setId(id);
        storage.put(id, stored);
        return Optional.of(copy(stored));
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    private Book copy(Book source) {
        return new Book(source.getId(), source.getTitle(), source.getAuthor(), source.getQuantity(), source.getCoverImage());
    }
}
