/*

Design a Parking Lot:

Which takes assigns a ticket number a when car arrives and a vacant parking slot is available and rejects if not, Empty the parking slot when car departs. There were different types of cars and parking spots(small,medium and large).


Give the design of an automated valet parking system with the following specifications:

There are 3 parking areas (each of different sizes) for 3 different vehicle sizes - small, medium and large.
Small one can accommodate only small vehicles, medium can accommodate small and medium vehicles and similarly for the large one.
Design a system which issues a parking ticket to a vehicle entering the lot with the optimal parking space allotted to it. For eg., if a medium vehicle arrives and both medium and large parking areas have vacant spaces, the vehicle should be allotted the medium slot.
Also design a syntax for the token ID which is generated when each vehicle enters the lot. The ID should be uniquely able to determine the details of the slot where the vehicle is parked for smooth parking and un-parking.
Provide the class design of the same.


*/


import java.util.*;

// ---------------- Enums ----------------
enum ParkingSpotType { SMALL, MEDIUM, LARGE }
enum VehicleType      { SMALL, MEDIUM, LARGE }

// ---------------- Vehicle ----------------
class Vehicle {
    private final String licenseNumber;
    private final VehicleType type;

    public Vehicle(String licenseNumber, VehicleType type) {
        this.licenseNumber = licenseNumber;
        this.type = type;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public VehicleType getType()     { return type; }
}

// ---------------- Parking Spots ----------------
abstract class ParkingSpot {
    private final int spotId;
    private final ParkingSpotType type;
    private boolean available = true;
    private Vehicle vehicle;

    protected ParkingSpot(int spotId, ParkingSpotType type) {
        this.spotId = spotId;
        this.type = type;
    }

    public int getSpotId()               { return spotId; }
    public ParkingSpotType getType()     { return type; }
    public boolean isAvailable()         { return available; }
    public Vehicle getVehicle()          { return vehicle; }

    public void park(Vehicle v) {
        this.vehicle = v;
        this.available = false;
    }
    public void free() {
        this.vehicle = null;
        this.available = true;
    }
}

class SmallParkingSpot  extends ParkingSpot { 
    public SmallParkingSpot (int spotId){ 
        super(spotId, ParkingSpotType.SMALL ); 
    } 
}
class MediumParkingSpot extends ParkingSpot { 
    public MediumParkingSpot(int spotId){ 
        super(spotId, ParkingSpotType.MEDIUM); 
    } 
}
class LargeParkingSpot  extends ParkingSpot { 
    public LargeParkingSpot (int spotId){
        super(spotId, ParkingSpotType.LARGE );
    }
}

// ---------------- Ticket ----------------
class Ticket {
    private final String id;                 // LOT-<lotCode>-<S|M|L>-<spotId>-<epoch>
    private final String lotCode;
    private final String license;
    private final ParkingSpotType spotType;
    private final int spotId;

    private Ticket(String id, String lotCode, String license,
                   ParkingSpotType spotType, int spotId) {
        this.id = id;
        this.lotCode = lotCode;
        this.license = license;
        this.spotType = spotType;
        this.spotId = spotId;
    }

    public static Ticket createTicket(String lotCode, Vehicle vehicle, ParkingSpot spot) {
    // Simple ID: "<lotCode>-<spotId>"
        String id = lotCode + "-" + spot.getSpotId();
        long ts = System.currentTimeMillis(); // keep if you store issuedAt
        return new Ticket(id, lotCode, vehicle.getLicenseNumber(),
                      spot.getType(), spot.getSpotId());
    }


    public String getId()                 { return id; }
    public String getLotCode()            { return lotCode; }
    public String getLicense()            { return license; }
    public ParkingSpotType getSpotType()  { return spotType; }
    public int getSpotId()                { return spotId; }

    @Override public String toString() {
        return id + " [" + license + " -> " + spotType + ":" + spotId + "]";
    }
}

// ---------------- Parking Lot ----------------
class ParkingLot {
    private final String lotCode;

    private final Deque<ParkingSpot> freeSmall  = new ArrayDeque<>();
    private final Deque<ParkingSpot> freeMedium = new ArrayDeque<>();
    private final Deque<ParkingSpot> freeLarge  = new ArrayDeque<>();

    private final Map<String, ParkingSpot> ticketToSpot = new HashMap<>();

    public ParkingLot(String lotCode) {
        this.lotCode = lotCode;
    }

    public void addSpot(ParkingSpot spot) {
        switch (spot.getType()) {
            case SMALL  -> freeSmall.addLast(spot);
            case MEDIUM -> freeMedium.addLast(spot);
            case LARGE  -> freeLarge.addLast(spot);
        }
    }

    // Returns a Ticket if parked, or null if no suitable space.
    public Ticket parkVehicle(Vehicle vehicle) {
        ParkingSpot spot = allocateSpot(vehicle.getType());
        if (spot == null) return null;          // reject if not available

        spot.park(vehicle);
        Ticket t = Ticket.createTicket(lotCode, vehicle, spot);
        ticketToSpot.put(t.getId(), spot);
        return t;
    }

    // Returns true if successfully unparked.
    public boolean unpark(String ticketId) {
        ParkingSpot spot = ticketToSpot.remove(ticketId);
        if (spot == null) return false;         // invalid ticket

        spot.free();
        switch (spot.getType()) {
            case SMALL  -> freeSmall.addLast(spot);
            case MEDIUM -> freeMedium.addLast(spot);
            case LARGE  -> freeLarge.addLast(spot);
        }
        return true;
    }

    private ParkingSpot allocateSpot(VehicleType size) {
        // Smallest suitable area first
        switch (size) {
            case SMALL -> {
                if (!freeSmall.isEmpty())  return freeSmall.pollFirst();
                if (!freeMedium.isEmpty()) return freeMedium.pollFirst();
                if (!freeLarge.isEmpty())  return freeLarge.pollFirst();
                return null;
            }
            case MEDIUM -> {
                if (!freeMedium.isEmpty()) return freeMedium.pollFirst();
                if (!freeLarge.isEmpty())  return freeLarge.pollFirst();
                return null;
            }
            case LARGE -> {
                if (!freeLarge.isEmpty())  return freeLarge.pollFirst();
                return null;
            }
        }
        return null;
    }
}

// ---------------- Simple Test Harness ----------------
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        ParkingLot lot = new ParkingLot("P1");

        // Add spots (ids are unique within their area)
        lot.addSpot(new SmallParkingSpot(1));
        lot.addSpot(new SmallParkingSpot(2));
        lot.addSpot(new MediumParkingSpot(1));
        lot.addSpot(new LargeParkingSpot(1));

        // Vehicles
        Vehicle vS1 = new Vehicle("SM-111", VehicleType.SMALL);
        Vehicle vS2 = new Vehicle("SM-222", VehicleType.SMALL);
        Vehicle vM1 = new Vehicle("MD-333", VehicleType.MEDIUM);
        Vehicle vM2 = new Vehicle("MD-444", VehicleType.MEDIUM);
        Vehicle vL1 = new Vehicle("LG-555", VehicleType.LARGE);

        // Park medium: should get MEDIUM (optimal) while medium free.
        Ticket tM1 = lot.parkVehicle(vM1);
        System.out.println("Parked: " + tM1); // expect MEDIUM:1

        // Park smalls: should use SMALL first.
        Ticket tS1 = lot.parkVehicle(vS1);
        System.out.println("Parked: " + tS1); // expect SMALL:1
        Ticket tS2 = lot.parkVehicle(vS2);
        System.out.println("Parked: " + tS2); // expect SMALL:2

        // Now SMALL area is full; another SMALL would spill to LARGE (since MEDIUM is used).
        Vehicle vS3 = new Vehicle("SM-333", VehicleType.SMALL);
        Ticket tS3 = lot.parkVehicle(vS3);
        System.out.println("Parked: " + tS3); // expect LARGE:1

        // Another MEDIUM now? No large left → should be rejected (null).
        Ticket tM2 = lot.parkVehicle(vM2);
        System.out.println("Parked MED-2: " + (tM2 == null ? "NO SPACE" : tM2));

        // Unpark one SMALL (free SMALL spot)
        boolean ok = lot.unpark(tS1.getId());
        System.out.println("Unpark " + tS1.getId() + ": " + ok);

        // Now a LARGE vehicle cannot use SMALL, so still NO SPACE.
        Ticket tL1 = lot.parkVehicle(vL1);
        System.out.println("Park large: " + (tL1 == null ? "NO SPACE" : tL1));

        // But a SMALL can take the newly freed SMALL spot.
        Vehicle vS4 = new Vehicle("SM-444", VehicleType.SMALL);
        Ticket tS4 = lot.parkVehicle(vS4);
        System.out.println("Parked: " + tS4); // expect SMALL:1 (reused)
    }
}















