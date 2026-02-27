// Enum to represent the direction in which the elevator is moving or stationary
enum Direction {
    UP,     // Represents upward movement
    DOWN,   // Represents downward movement
    NONE    // Represents no movement (stationary)
}
// Class representing an elevator in the building
class Elevator {
    private int currentFloor;   // The current floor the elevator is on
    private Direction direction; // The direction in which the elevator is moving

    // Constructor to initialize the elevator's state
    public Elevator() {
        currentFloor = 1;               // Start on the first floor
        direction = Direction.NONE;     // Initially, elevator is stationary
    }

    // Get the current floor of the elevator
    public int getCurrentFloor() {
        return currentFloor;
    }

    // Get the direction in which the elevator is moving
    public Direction getDirection() {
        return direction;
    }

    // Move the elevator to the specified target floor
    public void moveToFloor(int targetFloor) {
        if (targetFloor > currentFloor) {
            direction = Direction.UP;
        } else if (targetFloor < currentFloor) {
            direction = Direction.DOWN;
        } else {
            direction = Direction.NONE;
        }

        System.out.println("Elevator moving " + direction + " from floor " + currentFloor + " to floor " + targetFloor);
        currentFloor = targetFloor;
    }

    // Reset direction to NONE after all requests are processed
    public void resetDirection() {
        direction = Direction.NONE;
    }
}
// Class representing a floor in the building
class Floor {
    private int floorNumber; // The number of the floor

    // Constructor to initialize the floor with a floor number
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    // Get the floor number
    public int getFloorNumber() {
        return floorNumber;
    }
}
// Class representing a passenger with a destination floor
class Passenger {
    private int destinationFloor; // The floor to which the passenger wants to go

    // Constructor to create a passenger with a specific destination floor
    public Passenger(int destinationFloor) {
        this.destinationFloor = destinationFloor;
    }

    // Get the destination floor of the passenger
    public int getDestinationFloor() {
        return destinationFloor;
    }
}
// Class responsible for controlling the elevator system
class ElevatorController {
    private Elevator elevator;             // The elevator instance being controlled
    private List<Floor> floors;            // List of floors in the building
    private Queue<Passenger> passengerQueue; // Queue of passenger requests

    // Constructor to initialize the elevator controller with the number of floors
    public ElevatorController(int numFloors) {
        elevator = new Elevator();                  // Create a new elevator instance
        floors = new ArrayList<>();                // Initialize the list of floors
        passengerQueue = new LinkedList<>();       // Initialize the passenger request queue

        // Create instances of floors and add them to the list
        for (int i = 1; i <= numFloors; i++) {
            floors.add(new Floor(i));
        }
    }

    // Request an elevator from a source floor to a destination floor
    public void requestElevator(int sourceFloor, int destinationFloor) {
        Floor source = floors.get(sourceFloor - 1);           // Get the source floor object
        Floor destination = floors.get(destinationFloor - 1); // Get the destination floor object
        Passenger passenger = new Passenger(destinationFloor); // Create a new passenger with the destination floor
        passengerQueue.offer(passenger);                       // Add the passenger to the request queue

        // Determine elevator direction if it's not moving
        if (elevator.getDirection() == Direction.NONE) {
            if (sourceFloor > elevator.getCurrentFloor()) {
                elevator.direction = Direction.UP;   // Set direction to UP if source is above
            } else {
                elevator.direction = Direction.DOWN; // Set direction to DOWN if source is below
            }
        }
    }

    // Process passenger requests and move the elevator
    public void processRequests() {
    while (!passengerQueue.isEmpty()) {
        Passenger passenger = passengerQueue.poll();
        int destinationFloor = passenger.getDestinationFloor();

        if (destinationFloor != elevator.getCurrentFloor()) {
            elevator.moveToFloor(destinationFloor);
        }
    }
    // Reset elevator direction to NONE after processing all requests
    elevator.resetDirection();
   }
}


// Main class to demonstrate the elevator simulation
public class Main {
    public static void main(String[] args) {
        // Create an ElevatorController instance with 5 floors
        ElevatorController controller = new ElevatorController(5);

        // Simulate passenger requests
        controller.requestElevator(2, 4); // Passenger requests elevator from floor 2 to 4
        controller.requestElevator(1, 5); // Passenger requests elevator from floor 1 to 5
        controller.requestElevator(4, 1); // Passenger requests elevator from floor 4 to 1

        // Process passenger requests and simulate elevator movement
        controller.processRequests();
    }
}