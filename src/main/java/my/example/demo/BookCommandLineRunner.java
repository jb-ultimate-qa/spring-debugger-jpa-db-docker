package my.example.demo;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BookCommandLineRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BookCommandLineRunner.class);

    private final BookRepository bookRepository;

    public BookCommandLineRunner(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(String... args) {
        // breakpoint place
        createBooks();
        editBook();
        deleteAllBooks();
    }

    private void createBooks() {
        List<Book> books = bookRepository.saveAll(List.of(
                new Book("Clean Code", "Robert C. Martin", 2008),
                new Book("Effective Java", "Joshua Bloch", 2001),
                new Book("Refactoring", "Martin Fowler", 1999),
                new Book("Domain-Driven Design", "Eric Evans", 2003),
                new Book("The Pragmatic Programmer", "Andrew Hunt", 1999)
        ));
        log.info("Created {} books:", books.size());
        books.forEach(book -> log.info("  {}", book));
    }

    private void editBook() {
        Book book = bookRepository.findByTitle("Effective Java")
                .orElseThrow(() -> new IllegalStateException("Book 'Effective Java' not found"));
        log.info("Found book: {}", book);

        book.setPublicationYear(2018);
        book.setTitle("Effective Java (3rd Edition)");
        Book updated = bookRepository.save(book);
        log.info("Updated book: {}", updated);
    }

    private void deleteAllBooks() {
        bookRepository.deleteAll();
        log.info("Deleted all books, remaining count: {}", bookRepository.count());
    }
}
