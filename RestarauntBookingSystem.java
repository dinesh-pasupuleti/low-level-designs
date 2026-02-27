

/*

Playlist 

Design and implement a playlist of a user’s most recently played songs on Amazon music. It should support the following operations: getSong and addSong.

getSong – user should be able to search and get the song from the playlist if the song exists.

addSong – add the song into the playlist if the song is not already present.



*/

import java.time.LocalDate;
import java.util.*;

enum Slot { FIRST, SECOND, THIRD }

// One Table; keeps booking flags per SLOT (for that single day)
// Because we create a new Restaurant per DAY, these flags are per-day naturally.
final class Table {
    private final int size; // 2,3,4
    private final EnumMap<Slot, Boolean> booked = new EnumMap<>(Slot.class);

    Table(int size) {
        this.size = size;
        for (Slot s : Slot.values()) booked.put(s, false);
    }

    int getSize() { return size; }

    boolean isFree(Slot s) {
        return !booked.get(s);
    }

    void book(Slot s) {
        booked.put(s, true);
    }

    boolean cancel(Slot s) {
        if (!booked.get(s)) return false;
        booked.put(s, false);
        return true;
    }
}

final class Restaurant {
    private final List<Table> tables = new ArrayList<>();

    Restaurant(int x2, int y3, int z4) {
        for (int i = 0; i < x2; i++) tables.add(new Table(2));
        for (int i = 0; i < y3; i++) tables.add(new Table(3));
        for (int i = 0; i < z4; i++) tables.add(new Table(4));
      
    }

   public List<Table> getTables() { return tables; }
}

public class BookingSystem {
    // day → restaurant state for that day (String keeps it simple, e.g., "2025-10-01")
    private final Map<String, Restaurant> days = new HashMap<>();

    /** Initialize inventory for a day (call per day you want to open). */
    public void addDay(String day, int x2, int y3, int z4) {
        Objects.requireNonNull(day, "day");
        days.put(day, new Restaurant(x2, y3, z4));
    }

    /**
     * Reserve a table for party capacity 'cap' at (day, slot).
     * Returns true if booked, false if no table fits / day not open.
     * Synchronize to avoid double-booking when multiple tablets hit at once.
     */
    public boolean reserveTable(int cap, Slot slot, String day) {
        if (cap <= 0 || slot == null || day == null) return false;
        Restaurant rest = days.get(day);
        if (rest == null) return false;

        for (Table t : rest.getTables()) {
            if (t.getSize() >= cap && t.isFree(slot)) {
                t.book(slot);
                return true;
            }
        }
        return false; // treat as waitlist in a fuller solution
    }

    /** Optional: cancel booking for any table that matches size >= cap (simple demo). */
    public boolean cancelAny(int cap, Slot slot, String day) {
        Restaurant rest = days.get(day);
        if (rest == null) return false;
        for (Table t : rest.getTables()) {
            if (t.getSize() >= cap && !t.isFree(slot)) {
                return t.cancel(slot);
            }
        }
        return false;
    }

    /** Simple availability: remaining free tables by size for (day, slot). */
    public Map<Integer, Integer> availability(String day, Slot slot) {
        Restaurant rest = days.get(day);
        Map<Integer, Integer> res = new HashMap<>();
        res.put(2, 0); res.put(3, 0); res.put(4, 0);
        if (rest == null) return res;

        for (Table t : rest.getTables()) {
            if (t.isFree(slot)) res.put(t.getSize(), res.get(t.getSize()) + 1);
        }
        return res;
    }
}
