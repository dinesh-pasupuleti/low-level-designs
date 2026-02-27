import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

/* ===================== Domain ===================== */

final class Book {
    private final String isbn;
    private final String title;
    private final String author;

    public Book(String isbn, String title, String author) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("isbn required");
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }
    public String getIsbn()   { return isbn; }
    public String getTitle()  { return title; }
    public String getAuthor() { return author; }

    @Override public String toString() { return "%s (%s) by %s".formatted(title, isbn, author); }
}

enum CopyStatus { AVAILABLE, BORROWED }

final class BookCopy {
    private final String copyId;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;

    public BookCopy(String copyId, Book book) {
        this.copyId = Objects.requireNonNull(copyId);
        this.book = Objects.requireNonNull(book);
    }
    public String getCopyId()     { return copyId; }
    public Book getBook()         { return book; }
    public CopyStatus getStatus() { return status; }
    public void setStatus(CopyStatus s) { this.status = s; }
}

final class User {
    private final String userId;
    private final String name;
    private final Set<String> activeLoanIds = new HashSet<>();

    public User(String userId, String name) {
        this.userId = Objects.requireNonNull(userId);
        this.name   = Objects.requireNonNull(name);
    }
    public String getUserId() { return userId; }
    public String getName()   { return name; }

    /* package-private hooks so Library controls invariants */
    void addLoan(String loanId)    { activeLoanIds.add(loanId); }
    void removeLoan(String loanId) { activeLoanIds.remove(loanId); }

    public Set<String> getActiveLoanIds() {
        return Collections.unmodifiableSet(activeLoanIds);
    }
}

final class Loan {
    private final String loanId;
    private final String userId;
    private final String copyId;
    private final String isbn;
    private final Instant checkoutAt;
    private final LocalDate dueDate;

    private boolean returned = false;
    private Instant returnedAt;

    public Loan(String loanId, String userId, String copyId, String isbn, Instant checkoutAt, LocalDate dueDate) {
        this.loanId = loanId; this.userId = userId; this.copyId = copyId; this.isbn = isbn;
        this.checkoutAt = checkoutAt; this.dueDate = dueDate;
    }

    public String getLoanId()     { return loanId; }
    public String getUserId()     { return userId; }
    public String getCopyId()     { return copyId; }
    public String getIsbn()       { return isbn; }
    public Instant getCheckoutAt(){ return checkoutAt; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isReturned()   { return returned; }
    public Instant getReturnedAt(){ return returnedAt; }

    public void markReturned() {
        this.returned = true;
        this.returnedAt = Instant.now();
    }
}

/* ===================== Search ===================== */

interface SearchStrategy {
    List<Book> search(String query, Collection<Book> catalog);
}

final class SearchByTitle implements SearchStrategy {
    @Override public List<Book> search(String q, Collection<Book> catalog) {
        if (q == null) return List.of();
        String s = q.toLowerCase();
        List<Book> out = new ArrayList<>();
        for (Book b : catalog) if (b.getTitle() != null && b.getTitle().toLowerCase().contains(s)) out.add(b);
        return out;
    }
}

final class SearchByAuthor implements SearchStrategy {
    @Override public List<Book> search(String q, Collection<Book> catalog) {
        if (q == null) return List.of();
        String s = q.toLowerCase();
        List<Book> out = new ArrayList<>();
        for (Book b : catalog) if (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(s)) out.add(b);
        return out;
    }
}

final class SearchByIsbn implements SearchStrategy {
    @Override public List<Book> search(String q, Collection<Book> catalog) {
        if (q == null) return List.of();
        for (Book b : catalog) if (b.getIsbn().equals(q)) return List.of(b);
        return List.of();
    }
}

/* ============== Borrow outcomes (interview-friendly) ============== */

enum BorrowStatus { OK, UNKNOWN_ISBN, NO_COPIES, USER_LIMIT_REACHED }

final class BorrowResult {
    private final BorrowStatus status;
    private final Loan loan; // present only when status == OK

    private BorrowResult(BorrowStatus status, Loan loan) {
        this.status = status; this.loan = loan;
    }
    public static BorrowResult ok(Loan loan)                 { return new BorrowResult(BorrowStatus.OK, loan); }
    public static BorrowResult unknownIsbn()                 { return new BorrowResult(BorrowStatus.UNKNOWN_ISBN, null); }
    public static BorrowResult noCopies()                    { return new BorrowResult(BorrowStatus.NO_COPIES, null); }
    public static BorrowResult userLimitReached()            { return new BorrowResult(BorrowStatus.USER_LIMIT_REACHED, null); }

    public BorrowStatus status() { return status; }
    public Optional<Loan> loan() { return Optional.ofNullable(loan); }
    public boolean isOk()        { return status == BorrowStatus.OK; }
}

/* ===================== Library (aggregate root) ===================== */

final class Library {
    // Policy knobs (easy talking points in interview)
    private final int loanPeriodDays;
    private final int maxActiveLoansPerUser;

    // Title-level catalog and copies
    private final Map<String, Book> catalogByIsbn = new HashMap<>();
    private final Map<String, List<BookCopy>> copiesByIsbn = new HashMap<>();

    // Circulation
    private final Map<String, Loan> loansById = new HashMap<>();

    // Simple concurrency: one lock per ISBN
    private final ConcurrentMap<String, ReentrantLock> locksByIsbn = new ConcurrentHashMap<>();

    public Library() {
        this(14, 5); // default: 14-day loan, 5 active loans/user
    }
    public Library(int loanPeriodDays, int maxActiveLoansPerUser) {
        this.loanPeriodDays = loanPeriodDays;
        this.maxActiveLoansPerUser = maxActiveLoansPerUser;
    }

    /* ---------- Catalog ---------- */

    public void addTitle(Book book) {
        catalogByIsbn.putIfAbsent(book.getIsbn(), book);
        copiesByIsbn.putIfAbsent(book.getIsbn(), new ArrayList<>());
    }

    /** Add N physical copies for an ISBN. */
    public void addCopies(String isbn, int count) {
        Book book = catalogByIsbn.get(isbn);
        if (book == null) throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        var list = copiesByIsbn.get(isbn);
        for (int i = 0; i < count; i++) {
            String copyId = isbn + "-" + UUID.randomUUID();
            list.add(new BookCopy(copyId, book));
        }
    }

    public List<Book> search(String query, SearchStrategy strategy) {
        return strategy.search(query, catalogByIsbn.values());
    }

    public int availableCount(String isbn) {
        var list = copiesByIsbn.getOrDefault(isbn, List.of());
        int c = 0;
        for (BookCopy bc : list) if (bc.getStatus() == CopyStatus.AVAILABLE) c++;
        return c;
    }

    /* ---------- Borrow / Return (with per-ISBN lock) ---------- */

    /** Interview-friendly: explicit BorrowResult explains failures. */
    public BorrowResult borrow(String isbn, User user) {
        Objects.requireNonNull(user, "user required");
        if (!catalogByIsbn.containsKey(isbn)) return BorrowResult.unknownIsbn();
        if (user.getActiveLoanIds().size() >= maxActiveLoansPerUser) return BorrowResult.userLimitReached();

        return withIsbnLock(isbn, () -> {
            BookCopy available = findAvailableCopy(isbn);
            if (available == null) return BorrowResult.noCopies();

            available.setStatus(CopyStatus.BORROWED);
            String loanId = UUID.randomUUID().toString();
            Loan loan = new Loan(
                loanId, user.getUserId(), available.getCopyId(), isbn,
                Instant.now(), LocalDate.now().plusDays(loanPeriodDays)
            );
            loansById.put(loanId, loan);
            user.addLoan(loanId);
            return BorrowResult.ok(loan);
        });
    }

    /** Return a loan; verifies user (optional), flips copy to AVAILABLE. */
    public boolean returnLoan(String loanId, User user) {
        Loan loan = loansById.get(loanId);
        if (loan == null || loan.isReturned()) return false;
        if (user != null && !loan.getUserId().equals(user.getUserId())) return false;

        String isbn = loan.getIsbn();
        return withIsbnLock(isbn, () -> {
            BookCopy copy = findCopy(loan.getCopyId());
            if (copy == null) return false;
            loan.markReturned();
            copy.setStatus(CopyStatus.AVAILABLE);
            if (user != null) user.removeLoan(loanId);
            return true;
        });
    }

    /* ---------- Helpers ---------- */

    private BookCopy findAvailableCopy(String isbn) {
        var list = copiesByIsbn.getOrDefault(isbn, List.of());
        for (BookCopy c : list) if (c.getStatus() == CopyStatus.AVAILABLE) return c;
        return null;
    }

    private BookCopy findCopy(String copyId) {
        for (var list : copiesByIsbn.values())
            for (BookCopy c : list)
                if (c.getCopyId().equals(copyId)) return c;
        return null;
    }

    private <T> T withIsbnLock(String isbn, Supplier<T> action) {
        ReentrantLock lock = locksByIsbn.computeIfAbsent(isbn, k -> new ReentrantLock());
        lock.lock();
        try { return action.get(); }
        finally { lock.unlock(); }
    }

    /* ---------- Read-only views for tests/debug ---------- */
    public Collection<Book> getCatalog() { return Collections.unmodifiableCollection(catalogByIsbn.values()); }
    public List<BookCopy> getCopiesFor(String isbn) { return List.copyOf(copiesByIsbn.getOrDefault(isbn, List.of())); }
    public Optional<Loan> getLoan(String loanId) { return Optional.ofNullable(loansById.get(loanId)); }
}
