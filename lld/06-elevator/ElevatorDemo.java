import java.util.*;

// 1. Enums
enum Direction { UP, DOWN, IDLE }

// 2. Elevator: knows where it is, where it's going, and its stops
class Elevator {
    int id;
    int currentFloor;
    Direction direction = Direction.IDLE;
    TreeSet<Integer> upStops = new TreeSet<>();   // floors above, served going up (lowest first)
    TreeSet<Integer> downStops = new TreeSet<>(); // floors below, served going down (highest first)

    Elevator(int id, int startFloor) {
        this.id = id;
        this.currentFloor = startFloor;
    }

    void addStop(int floor) {
        if (floor > currentFloor) {
            upStops.add(floor);
        } else if (floor < currentFloor) {
            downStops.add(floor);
        } else {
            System.out.println("  E" + id + " already at floor " + floor + ", doors open");
            return;
        }
        if (direction == Direction.IDLE) {
            if (floor > currentFloor) {
                direction = Direction.UP;
            } else {
                direction = Direction.DOWN;
            }
        }
    }

    // move one floor (one tick)
    void step() {
        if (direction == Direction.UP) {
            currentFloor++;
            if (upStops.remove(currentFloor)) {
                System.out.println("  E" + id + " stops at floor " + currentFloor + ", doors open");
            }
            if (upStops.isEmpty()) {
                if (downStops.isEmpty()) {
                    direction = Direction.IDLE;
                } else {
                    direction = Direction.DOWN;
                }
            }
        } else if (direction == Direction.DOWN) {
            currentFloor--;
            if (downStops.remove(currentFloor)) {
                System.out.println("  E" + id + " stops at floor " + currentFloor + ", doors open");
            }
            if (downStops.isEmpty()) {
                if (upStops.isEmpty()) {
                    direction = Direction.IDLE;
                } else {
                    direction = Direction.UP;
                }
            }
        }
    }

    boolean isOnTheWay(int floor, Direction dir) {
        if (direction == Direction.UP && dir == Direction.UP && floor >= currentFloor) {
            return true;
        }
        if (direction == Direction.DOWN && dir == Direction.DOWN && floor <= currentFloor) {
            return true;
        }
        return false;
    }

    public String toString() {
        return "E" + id + "@" + currentFloor + " " + direction;
    }
}

// 3. Strategy: which elevator answers a hall call
interface DispatchStrategy {
    Elevator choose(List<Elevator> elevators, int floor, Direction dir);
}

class NearestElevatorStrategy implements DispatchStrategy {
    int totalFloors;

    NearestElevatorStrategy(int totalFloors) {
        this.totalFloors = totalFloors;
    }

    public Elevator choose(List<Elevator> elevators, int floor, Direction dir) {
        Elevator best = null;
        int bestCost = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            int distance = Math.abs(e.currentFloor - floor);
            int cost;
            if (e.direction == Direction.IDLE || e.isOnTheWay(floor, dir)) {
                cost = distance;                       // can come straight here
            } else {
                cost = distance + 2 * totalFloors;     // must finish its trip first
            }
            if (cost < bestCost) {
                bestCost = cost;
                best = e;
            }
        }
        return best;
    }
}

// 4. ElevatorController: the boss
class ElevatorController {
    List<Elevator> elevators = new ArrayList<>();
    DispatchStrategy strategy;

    ElevatorController(List<Elevator> elevators, DispatchStrategy strategy) {
        this.elevators = elevators;
        this.strategy = strategy;
    }

    // 5. hall call: person on a floor presses UP/DOWN
    synchronized Elevator callElevator(int floor, Direction dir) {
        Elevator e = strategy.choose(elevators, floor, dir);
        e.addStop(floor);
        return e;
    }

    // 6. car call: person inside presses a floor number
    synchronized void selectFloor(int elevatorId, int floor) {
        elevators.get(elevatorId - 1).addStop(floor);
    }

    // 7. one tick: every elevator moves one floor
    synchronized void step() {
        for (Elevator e : elevators) {
            e.step();
        }
    }
}

// Demo: input + output
public class ElevatorDemo {
    static void tick(ElevatorController c, int t) {
        c.step();
        System.out.println("t=" + t + "  " + c.elevators);
    }

    public static void main(String[] args) {
        // Input: building with floors 0..9, E1 at floor 0, E2 at floor 8
        List<Elevator> elevators = new ArrayList<>();
        elevators.add(new Elevator(1, 0));
        elevators.add(new Elevator(2, 8));
        ElevatorController c = new ElevatorController(elevators, new NearestElevatorStrategy(10));
        int t = 0;

        System.out.println("t=0  " + c.elevators);
        System.out.println("Hall call: floor 3, UP -> " + c.callElevator(3, Direction.UP));
        tick(c, ++t);
        tick(c, ++t);
        tick(c, ++t);

        System.out.println("Inside E1: press 7");
        c.selectFloor(1, 7);
        System.out.println("Hall call: floor 6, DOWN -> " + c.callElevator(6, Direction.DOWN));
        System.out.println("Inside E1: press 1 (below, served after going up)");
        c.selectFloor(1, 1);

        for (int i = 0; i < 10; i++) {
            tick(c, ++t);
        }
    }
}
