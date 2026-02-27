
enum RideStatus{
    CANCELLED,
    OFFERED,
    ONGOING,
    COMPLETED
}

class User{
    private String id;
    private String name;
    
    public User(String id, String name){
        this.id = id;
        this.name = name;
    }
    
    public String getName(){
        return name;
    }
}

class Rider extends User{
    public Rider(String id, String name){
        super(id, name);
    }
}

class Driver extends User{
    private Vehicle vehicle;
    private double revenue = 0.0;
    
    public Dreriv(String id, String name, Vehicle vehicle){
        super(id, name);
        this.vehicle = vehicle;
    }
    
    public Vehicle getVehicle(){
        return vehicle;
    }
    
}

class Vehicle{
    private String license;
    private int seatCapacity;
    
    public Vehicle(String license, int seatCapacity){
        this.license = license;
        this.seatCapacity = seatCapacity;
    }
    
    public String getLicense(){
        return license;
    }
    
    public int getSeatCapacity(){
        return seatCapacity;
    }
}

class Trip{
    private String id;
    private Driver driver;
    private String origin;
    private String destination;
    private double pricePerKm;
    private int totalOfferSeats;
    private double distanceKm;
    private RideStatus status = RideStatusOFFERED;
    private int seatsBooked = 0;
    private final Map<String, Integer> seatsByRider = new HashMap<>();
    
    
     public RideOffer(String id, Driver driver, Location origin, Location destination,
                     double pricePerKm, int totalOfferSeats, double distanceKm) {
        this.id = id;
        this.driver = driver;
        this.origin = origin;
        this.destination = destination;
        if (pricePerKm <= 0 || totalOfferSeats <= 0 || distanceKm <= 0)
            throw new IllegalArgumentException("invalid pricing/seat/distance");
        if (totalOfferSeats > driver.getVehicle().getSeatCapacity())
            throw new IllegalArgumentException("exceeds vehicle capacity");
        this.pricePerKm = pricePerKm;
        this.totalOfferSeats = totalOfferSeats;
        this.distanceKm = distanceKm;
    }

    public String getId() { return id; }
    public Driver getDriver() { return driver; }
    public RideStatus getStatus() { return status; }
    public double getDistanceKm() { return distanceKm; }
    public double getPricePerKm() { return pricePerKm; }
    public int getAvailableSeats() { return totalOfferSeats - seatsBooked; }
    public boolean hasRider(Rider rider) { return seatsByRider.containsKey(rider.getId()); }
    
    public void start() {
        if (status != RideStatus.OFFERED) throw new IllegalStateException("cannot start");
        status = RideStatus.ONGOING;
    }
    public void complete() {
        if (status != RideStatus.ONGOING) throw new IllegalStateException("cannot complete");
        status = RideStatus.COMPLETED;
    }
    public void cancel() { 
        status = RideStatus.CANCELLED; 
    }
    
    public void book(Rider rider, int seats) {
        if (status == RideStatus.CANCELLED || status == RideStatus.COMPLETED)
            throw new IllegalStateException("ride is closed");
            
        if (seats <= 0) 
             throw new IllegalArgumentException("seats>0");
             
        if (seats > getAvailableSeats()) 
             throw new IllegalStateException("not enough seats");
             
        String rid = rider.getId();
        if (seatsByRider.containsKey(rid)) {
           seatsByRider.put(rid, seatsByRider.get(rid) + seats);
        } else {
           seatsByRider.put(rid, seats);
        }
        seatsBooked += seats;
    }
    
    
    
    
}

interface PricingStrategy {
    double amount(double km, int seats, double pricePerKm);
}


class SingleSeatPricing implements PricingStrategy {
    @Override public double amount(double km, int seats, double pricePerKm) {
        return km * pricePerKm;
    }
}

class GroupSeatPricing implements PricingStrategy {
    @Override public double amount(double km, int seats, double pricePerKm) {
        return km * seats * 0.75 * pricePerKm;
    }
}

final class PricingStrategyFactory {
    private static final PricingStrategy SINGLE = new SingleSeatPricing();
    private static final PricingStrategy GROUP  = new GroupSeatPricing();
    public static PricingStrategy forSeats(int seats) {
        return (seats >= 2) ? GROUP : SINGLE;
    }
}

class RegistryService {
    private final Map<String, Driver> drivers = new HashMap<>();
    private final Map<String, Rider>  riders  = new HashMap<>();

    public Driver registerDriver(String id, String name, String plate, int seatCapacity) {
        if (drivers.containsKey(id)) throw new IllegalArgumentException("driver exists");
        Driver d = new Driver(id, name, new Vehicle(plate, seatCapacity));
        drivers.put(id, d);
        return d;
    }
    public Rider registerRider(String id, String name) {
        if (riders.containsKey(id)) throw new IllegalArgumentException("rider exists");
        Rider r = new Rider(id, name);
        riders.put(id, r);
        return r;
    }
}


class Uber{
    private final Map<String, Trip> rides = new HashMap<>();
    
    public Trip createRide(Driver driver, String rideId, Location from, Location to,
                                double pricePerKm, int seats, double distanceKm) {
        if (rides.containsKey(rideId)) 
            throw new IllegalArgumentException("ride exists");
            
        Trip offer = new RideOffer(rideId, driver, from, to, pricePerKm, seats, distanceKm);
        rides.put(rideId, offer);
        return offer;
    }
    
    public void bookRide(String rideId, Rider rider, int seats) {
        Trip r = rides.get(id);
        if (r == null) 
             throw new NoSuchElementException("ride not found");
        r.book(rider, seats);               
    }
    
    public void updateStatus(String rideId, RideStatus status) {
        RideOffer r = requireRide(rideId);
        switch (status) {
            case ONGOING -> r.start();
            case COMPLETED -> r.complete();
            case CANCELLED -> r.cancel();
            default -> throw new IllegalArgumentException("unsupported transition");
        }
    }
    
    public double generateBillForRider(String rideId, Rider rider) {
        Trip r = requireRide(rideId);
        int seats = r.seatsFor(rider);
        if (seats == 0) 
            throw new IllegalArgumentException("rider not in ride");
        PricingStrategy ps = PricingStrategyFactory.forSeats(seats);
        double amount = ps.amount(r.getDistanceKm(), seats, r.getPricePerKm());
        if (r.getStatus() == RideStatus.COMPLETED) {
            r.getDriver().addRevenue(amount);   
        }
        return amount;
    }

    public double driverRevenue(String driverId) {
        for (RideOffer r : rides.values()) {
           Driver d = r.getDriver();
           if (d.getId().equals(driverId)) {
              return d.getTotalRevenue();
        }
        return 0.0;
    }
    
}