import java.util.*;

enum LockerSize { 
    SMALL(1), MEDIUM(2), LARGE(3);
    private final int capacity;
    LockerSize(int capacity){
        this.capacity = capacity;
    }
    public int capacity(){
        return capacity;
    } 
    
}
enum PackageSize { 
    SMALL(1), MEDIUM(2), LARGE(3);
    private final int required;
    PackageSize(int required){
        this.required = required;
    }
    public int required(){
        return required;
    }
}

class User {
    private final String userId;
    private final String userName;

    public User(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }

    public String getUserId()   { return userId; }
    public String getUserName() { return userName; }
}

class Package {
    private final String packageId;
    private final PackageSize size;
    private final User user;

    public Package(String packageId, PackageSize size, User user) {
        this.packageId = Objects.requireNonNull(packageId);
        this.size = Objects.requireNonNull(size);
        this.user = Objects.requireNonNull(user);
    }

    public String getPackageId()  { return packageId; }
    public PackageSize getSize()  { return size; }
    public User getUser()         { return user; }
}

class Locker {
    private final String lockerId;
    private final LockerSize size;

    private Package currentPackage;
    private boolean available = true;

    public Locker(String lockerId, LockerSize size) {
        this.lockerId = lockerId;
        this.size = size;
    }

    public String getLockerId()   { return lockerId; }
    public LockerSize getSize()   { return size; }
    public Package getPackage()   { return currentPackage; }
    public boolean isAvailable()  { return available; }

    public boolean fits(Package p) {
        if (p == null) return false;
        return size.capacity() >= p.getSize().required();
    }

    public void putPackage(Package p) {
        if (!available) throw new IllegalStateException("Locker not available");
        if (!fits(p))   throw new IllegalStateException("Package doesn't fit");
        currentPackage = p;
        available = false;
    }

    public Package removePackage() {
        Package out = currentPackage;
        currentPackage = null;
        available = true;
        return out;
    }
}

class LockerManager {
    private final List<Locker> lockers = new ArrayList<>();
    private final Map<String, Package> packages = new HashMap<>();
    private final Map<String, Locker> packageToLocker = new HashMap<>();

    public void addPackage(Package p) {
        packages.put(p.getPackageId(), p);
    }

    public void addLocker(Locker l) {
        lockers.add(l);
    }

    public String assignPackage(String packageId) {
        Package p = packages.get(packageId);
        if (p == null) throw new NoSuchElementException("Unknown package: " + packageId);

        Locker l = allocateLocker(p);
        if (l == null) throw new IllegalStateException("No suitable locker available");

        packageToLocker.put(packageId, l);
        return l.getLockerId();
    }

    public boolean releasePackage(String packageId) {
        Locker l = packageToLocker.get(packageId);
        if (l == null) return false;

        Package removed = l.removePackage();
        packageToLocker.remove(packageId);
        packages.remove(packageId);

        return removed != null;
    }

    private Locker allocateLocker(Package p) {
        for (Locker l : lockers) {
            if (l.isAvailable() && l.fits(p)) {
                l.putPackage(p);
                return l;
            }
        }
        return null;
    }
}

public class AmazonLocker {
    public static void main(String[] args) {
        LockerManager manager = new LockerManager();

        // --- Create some lockers ---
        manager.addLocker(new Locker("L-S-01", LockerSize.SMALL));
        manager.addLocker(new Locker("L-S-02", LockerSize.SMALL));
        manager.addLocker(new Locker("L-M-01", LockerSize.MEDIUM));
        manager.addLocker(new Locker("L-L-01", LockerSize.LARGE));

        // --- Create users ---
        User uA = new User("U001", "Alice");
        User uB = new User("U002", "Bob");
        User uC = new User("U003", "Charlie");

        // --- Create packages and register them (keep your design using the map) ---
        Package p1 = new Package("P-S-001", PackageSize.SMALL,  uA);
        Package p2 = new Package("P-M-001", PackageSize.MEDIUM, uB);
        Package p3 = new Package("P-L-001", PackageSize.LARGE,  uC);
        Package p4 = new Package("P-L-002", PackageSize.LARGE,  uA); // extra large package to test capacity

        manager.addPackage(p1);
        manager.addPackage(p2);
        manager.addPackage(p3);
        manager.addPackage(p4);

        // --- Assign packages to lockers ---
        tryAssign(manager, "P-S-001"); // should fit in SMALL/MEDIUM/LARGE; likely takes a SMALL
        tryAssign(manager, "P-M-001"); // should take MEDIUM (or LARGE if MEDIUM unavailable)
        tryAssign(manager, "P-L-001"); // should take LARGE

        // Trying to assign another LARGE when only LARGE locker is already occupied -> should fail
        tryAssign(manager, "P-L-002"); // expect "No suitable locker available"

        // --- Release one and re-assign ---
        System.out.println("\nReleasing P-L-001...");
        boolean released = manager.releasePackage("P-L-001");
        System.out.println("Released P-L-001? " + released);

        // Now LARGE is free; try assigning the pending large package again
        tryAssign(manager, "P-L-002"); // should now succeed

        // --- Edge case: unknown package ---
        tryAssign(manager, "P-UNKNOWN"); // expect "Unknown package"
    }

    private static void tryAssign(LockerManager manager, String packageId) {
        try {
            String lockerId = manager.assignPackage(packageId);
            System.out.println("Assigned " + packageId + " -> Locker " + lockerId);
        } catch (NoSuchElementException e) {
            System.out.println("Assign " + packageId + " failed: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Assign " + packageId + " failed: " + e.getMessage());
        }
    }
}
