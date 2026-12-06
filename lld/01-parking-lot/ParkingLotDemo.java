import java.util.*;

// 1. Enums
enum VehicleType { BIKE, CAR, TRUCK }
enum SpotType { SMALL, MEDIUM, LARGE }

// 2. Vehicle
class Vehicle {
    String number;
    VehicleType type;

    Vehicle(String number, VehicleType type) {
        this.number = number;
        this.type = type;
    }
}

// 3. ParkingSpot + ParkingFloor
class ParkingSpot {
    String id;
    SpotType type;
    Vehicle vehicle; // null = free

    ParkingSpot(String id, SpotType type) {
        this.id = id;
        this.type = type;
    }

    boolean isFree() {
        return vehicle == null;
    }

    boolean canFit(Vehicle v) {
        if (v.type == VehicleType.BIKE) {
            return type == SpotType.SMALL;
        }
        if (v.type == VehicleType.CAR) {
            return type == SpotType.MEDIUM;
        }
        return type == SpotType.LARGE;
    }
}

class ParkingFloor {
    int floorNo;
    List<ParkingSpot> spots = new ArrayList<>();

    ParkingFloor(int floorNo) {
        this.floorNo = floorNo;
    }
}

// 4. Ticket
class Ticket {
    String id;
    Vehicle vehicle;
    ParkingSpot spot;
    long entryTime;

    Ticket(String id, Vehicle vehicle, ParkingSpot spot, long entryTime) {
        this.id = id;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
    }
}

// 5. Interfaces + implementations
interface SpotAllocationStrategy {
    ParkingSpot findSpot(List<ParkingFloor> floors, Vehicle v);
}

class NearestFirstStrategy implements SpotAllocationStrategy {
    public ParkingSpot findSpot(List<ParkingFloor> floors, Vehicle v) {
        for (ParkingFloor floor : floors) {
            for (ParkingSpot spot : floor.spots) {
                if (spot.isFree() && spot.canFit(v)) {
                    return spot;
                }
            }
        }
        return null; // lot full
    }
}

interface PricingStrategy {
    double getPrice(Ticket t, long exitTime);
}

class HourlyPricing implements PricingStrategy {
    Map<VehicleType, Double> ratePerHour = new HashMap<>();

    HourlyPricing() {
        ratePerHour.put(VehicleType.BIKE, 20.0);
        ratePerHour.put(VehicleType.CAR, 50.0);
        ratePerHour.put(VehicleType.TRUCK, 100.0);
    }

    public double getPrice(Ticket t, long exitTime) {
        long oneHour = 60 * 60 * 1000;
        long millis = exitTime - t.entryTime;
        long hours = (millis + oneHour - 1) / oneHour; // round up
        if (hours == 0) {
            hours = 1; // minimum 1 hour
        }
        return hours * ratePerHour.get(t.vehicle.type);
    }
}

interface PaymentMethod {
    boolean pay(double amount);
}

class UpiPayment implements PaymentMethod {
    public boolean pay(double amount) {
        System.out.println("Paid Rs " + amount + " via UPI");
        return true;
    }
}

class FailingPayment implements PaymentMethod {
    public boolean pay(double amount) {
        System.out.println("Payment of Rs " + amount + " FAILED");
        return false;
    }
}

// 6. ParkingLot
class ParkingLot {
    List<ParkingFloor> floors;
    Map<String, Ticket> activeTickets = new HashMap<>();
    SpotAllocationStrategy allocation;
    PricingStrategy pricing;
    int ticketCounter = 0;

    ParkingLot(List<ParkingFloor> floors, SpotAllocationStrategy allocation, PricingStrategy pricing) {
        this.floors = floors;
        this.allocation = allocation;
        this.pricing = pricing;
    }

    // 7. park
    synchronized Ticket park(Vehicle v, long entryTime) {
        ParkingSpot spot = allocation.findSpot(floors, v);
        if (spot == null) {
            throw new RuntimeException("Lot full for " + v.type);
        }
        spot.vehicle = v;
        ticketCounter++;
        Ticket t = new Ticket("T" + ticketCounter, v, spot, entryTime);
        activeTickets.put(t.id, t);
        return t;
    }

    // 8. unpark
    synchronized double unpark(String ticketId, long exitTime, PaymentMethod payment) {
        Ticket t = activeTickets.get(ticketId);
        if (t == null) {
            throw new RuntimeException("Invalid ticket " + ticketId);
        }
        double amount = pricing.getPrice(t, exitTime);
        if (!payment.pay(amount)) {
            throw new RuntimeException("Payment failed, spot " + t.spot.id + " stays occupied");
        }
        t.spot.vehicle = null;
        activeTickets.remove(ticketId);
        return amount;
    }
}

// Demo: input + output
public class ParkingLotDemo {
    public static void main(String[] args) {
        // Input: 2 floors, each with 1 SMALL, 1 MEDIUM, 1 LARGE spot
        List<ParkingFloor> floors = new ArrayList<>();
        for (int f = 1; f <= 2; f++) {
            ParkingFloor floor = new ParkingFloor(f);
            floor.spots.add(new ParkingSpot("F" + f + "-S1", SpotType.SMALL));
            floor.spots.add(new ParkingSpot("F" + f + "-S2", SpotType.MEDIUM));
            floor.spots.add(new ParkingSpot("F" + f + "-S3", SpotType.LARGE));
            floors.add(floor);
        }
        ParkingLot lot = new ParkingLot(floors, new NearestFirstStrategy(), new HourlyPricing());

        long hour = 60 * 60 * 1000;
        long min = 60 * 1000;

        // Car 1 and Car 2 enter at time 0
        Ticket t1 = lot.park(new Vehicle("UP16-1111", VehicleType.CAR), 0);
        System.out.println("Car UP16-1111 -> ticket " + t1.id + ", spot " + t1.spot.id);
        Ticket t2 = lot.park(new Vehicle("UP16-2222", VehicleType.CAR), 0);
        System.out.println("Car UP16-2222 -> ticket " + t2.id + ", spot " + t2.spot.id);

        // Car 3: no MEDIUM spot left
        try {
            lot.park(new Vehicle("UP16-3333", VehicleType.CAR), 0);
        } catch (RuntimeException e) {
            System.out.println("Car UP16-3333 -> " + e.getMessage());
        }

        // T2 tries to exit but payment fails
        try {
            lot.unpark(t2.id, 30 * min, new FailingPayment());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        // T1 exits after 2h 10m and pays by UPI
        double fee = lot.unpark(t1.id, 2 * hour + 10 * min, new UpiPayment());
        System.out.println("T1 exited, fee = Rs " + fee + ", spot F1-S2 free = " + floors.get(0).spots.get(1).isFree());

        // Invalid ticket
        try {
            lot.unpark("T99", 0, new UpiPayment());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}
