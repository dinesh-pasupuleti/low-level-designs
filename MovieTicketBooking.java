/*

Movie Ticketing System Design

*/

import java.time.LocalDateTime;
import java.util.*;

/* ===== Enums ===== */
enum MovieFormat { TWO_D, THREE_D, IMAX } // identifiers can't start with digits in Java
enum SeatType    { NORMAL, RECLINER }
enum SeatStatus  { AVAILABLE, BOOKED }

/* ===== Core Models ===== */

class User {
    private String id, name, email;
    public User(String id, String name, String email) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}

class Movie {
    private String id, name, genre;
    private double durationHours;
    private MovieFormat format;

    public Movie(String id, String name, double durationHours, String genre, MovieFormat format) {
        this.id = id; this.name = name; this.durationHours = durationHours;
        this.genre = genre; this.format = format;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public double getDurationHours() { return durationHours; }
    public String getGenre() { return genre; }
    public MovieFormat getFormat() { return format; }
}

/** Physical seat definition (row/col/type). No status here. */
class Seat {
    private int row, col;
    private SeatType type;

    public Seat(int row, int col, SeatType type) {
        if (row < 0 || col < 0) throw new IllegalArgumentException("row/col must be >= 0");
        this.row = row; this.col = col; this.type = Objects.requireNonNull(type);
    }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public SeatType getType() { return type; }
}

class Auditorium {
    private String number;
    private int rows, cols;
    private Seat[][] layout; // immutable seat layout

    public Auditorium(String number, int rows, int cols, SeatType defaultType) {
        if (rows <= 0 || cols <= 0) throw new IllegalArgumentException("invalid size");
        this.number = Objects.requireNonNull(number);
        this.rows = rows; this.cols = cols;
        this.layout = new Seat[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                layout[r][c] = new Seat(r, c, defaultType);
            }
        }
    }
    public String getNumber() { return number; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Seat getSeat(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) throw new IndexOutOfBoundsException();
        return layout[r][c];
    }
}

/** A specific showtime in a specific auditorium. */
class MovieShow {
    private final String id;
    private final Movie movie;
    private final Auditorium auditorium;
    private final LocalDateTime startTime;

    // Seat statuses are per-show:
    private final SeatStatus[][] status;

    public MovieShow(String id, Movie movie, Auditorium auditorium, LocalDateTime startTime) {
        this.id = Objects.requireNonNull(id);
        this.movie = Objects.requireNonNull(movie);
        this.auditorium = Objects.requireNonNull(auditorium);
        this.startTime = Objects.requireNonNull(startTime);
        status = new SeatStatus[auditorium.getRows()][auditorium.getCols()];
        for (int r = 0; r < status.length; r++) Arrays.fill(status[r], SeatStatus.AVAILABLE);
    }

    public String getId() { return id; }
    public Movie getMovie() { return movie; }
    public Auditorium getAuditorium() { return auditorium; }
    public LocalDateTime getStartTime() { return startTime; }

    public SeatStatus getSeatStatus(Seat s) { return status[s.getRow()][s.getCol()]; }
    public void setSeatStatus(Seat s, SeatStatus st) { status[s.getRow()][s.getCol()] = st; }
}

final class Booking {
    private final String id;
    private final User user;
    private final MovieShow show;
    private final List<Seat> seats; // snapshot of seats at booking time

    public Booking(String id, User user, MovieShow show, List<Seat> seats) {
        this.id = id; this.user = user; this.show = show; this.seats = List.copyOf(seats);
    }
    public String getId() { return id; }
    public User getUser() { return user; }
    public MovieShow getShow() { return show; }
    public List<Seat> getSeats() { return seats; }
}

/* ===== Simple Booking Service (no locking, single-threaded assumption) ===== */

class BookingService {
    private final Map<String, Booking> bookings = new HashMap<>();

    /** Book seats if all requested are AVAILABLE; otherwise throw. */
    public Booking book(User user, MovieShow show, List<Seat> requested) {
        if (requested == null || requested.isEmpty()) throw new IllegalArgumentException("no seats requested");

        // Validate all requested seats are available
        for (Seat s : requested) {
            if (show.getSeatStatus(s) != SeatStatus.AVAILABLE) {
                throw new IllegalStateException("Seat not available: " + s);
            }
        }
        // Mark BOOKED
        for (Seat s : requested) {
            show.setSeatStatus(s, SeatStatus.BOOKED);
        }
        Booking b = new Booking(UUID.randomUUID().toString(), user, show, requested);
        bookings.put(b.getId(), b);
        return b;
    }

    /** Cancel a booking and release the seats (back to AVAILABLE). */
    public void cancel(String bookingId) {
        Booking b = bookings.remove(bookingId);
        if (b == null) throw new NoSuchElementException("booking not found: " + bookingId);
        for (Seat s : b.getSeats()) {
            b.getShow().setSeatStatus(s, SeatStatus.AVAILABLE);
        }
    }
}
