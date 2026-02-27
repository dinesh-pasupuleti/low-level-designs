/*
 Book Management System 
*/

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

enum BookStatus {
    FREE,
    ISSUED
}

abstract class Book {
    private final String bookId;
    private BookStatus status;

    public Book(String bookId) {
        this.bookId = Objects.requireNonNull(bookId, "bookId");
        this.status = BookStatus.FREE;
    }

    public String getBookId() { return bookId; }
    public BookStatus getStatus() { return status; }
    public void setStatus(BookStatus status) { this.status = status; }
}

class ComicBook extends Book {
    public ComicBook(String bookId) { super(bookId); }
}

class OthersBook extends Book {
    public OthersBook(String bookId) { super(bookId); }
}

class User {
    private final String userId;
    private Book currentIssuedBook;

    public User(String userId) {
        this.userId = Objects.requireNonNull(userId, "userId");
    }

    public String getUserId() { return userId; }
    public Book getCurrentIssuedBook() { return currentIssuedBook; }
    public void setCurrentIssuedBook(Book book) { this.currentIssuedBook = book; }
}

class BookFactory {
    public static Book createBook(String bookType, String bookId) {
        if (bookType == null) return new OthersBook(bookId);
        switch (bookType) {
            case "Comic":
                return new ComicBook(bookId);
            default:
                return new OthersBook(bookId);
        }
    }
}

class BookManagementSystem {
    private final Map<String, Book> bookDatabase = new HashMap<>();

    /** Register/add a book into the system. Returns false if the id already exists. */
    public boolean addBook(Book book) {
        return bookDatabase.putIfAbsent(book.getBookId(), book) == null;
    }

    /** Convenience: create and add via factory. */
    public boolean addBook(String type, String bookId) {
        return addBook(BookFactory.createBook(type, bookId));
    }

    public Book getBook(String bookId) {
        return bookDatabase.get(bookId);
    }

    /** Issue a specific Book object to a user. */
    public boolean issueBook(Book book, User user) {
        if (book == null || user == null) return false;
        // Ensure this book is tracked by the system
        Book tracked = bookDatabase.get(book.getBookId());
        if (tracked == null) return false;

        // User must not already have a book; the book must be FREE.
        if (user.getCurrentIssuedBook() != null) return false;
        if (tracked.getStatus() != BookStatus.FREE) return false;

        tracked.setStatus(BookStatus.ISSUED);
        user.setCurrentIssuedBook(tracked);
        return true;
    }

    /** Issue by bookId. */
    public boolean issueBook(String bookId, User user) {
        return issueBook(bookDatabase.get(bookId), user);
    }

    /** Return the user's current book. */
    public boolean returnBook(User user) {
        if (user == null) return false;
        Book issued = user.getCurrentIssuedBook();
        if (issued == null) return false; // nothing to return

        Book tracked = bookDatabase.get(issued.getBookId());
        if (tracked == null) return false; // not a system book

        tracked.setStatus(BookStatus.FREE);
        user.setCurrentIssuedBook(null);
        return true;
    }
}

