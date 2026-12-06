import java.util.*;

// 1. Enums
enum Size { SMALL, MEDIUM, LARGE }
enum BookingStatus { WAITING, PICKED_UP, EXPIRED }

// 2. Package
class Package {
    String id;
    Size size;

    Package(String id, Size size) {
        this.id = id;
        this.size = size;
    }
}

// 3. Locker
class Locker {
    String id;
    Size size;
    Package pkg; // null = free

    Locker(String id, Size size) {
        this.id = id;
        this.size = size;
    }

    boolean isFree() {
        return pkg == null;
    }

    boolean canFit(Package p) {
        return size.ordinal() >= p.size.ordinal(); // same size or bigger
    }
}

// 4. Booking
class Booking {
    String otp;
    Package pkg;
    Locker locker;
    long expiryTime;
    BookingStatus status = BookingStatus.WAITING;

    Booking(String otp, Package pkg, Locker locker, long expiryTime) {
        this.otp = otp;
        this.pkg = pkg;
        this.locker = locker;
        this.expiryTime = expiryTime;
    }
}

// 5. Interfaces + implementations
interface LockerAssignmentStrategy {
    Locker findLocker(List<Locker> lockers, Package p);
}

class SmallestFitFirst implements LockerAssignmentStrategy {
    public Locker findLocker(List<Locker> lockers, Package p) {
        Locker best = null;
        for (Locker l : lockers) {
            if (l.isFree() && l.canFit(p)) {
                if (best == null || l.size.ordinal() < best.size.ordinal()) {
                    best = l;
                }
            }
        }
        return best; // null = no locker
    }
}

interface NotificationService {
    void send(String customer, String message);
}

class SmsNotification implements NotificationService {
    public void send(String customer, String message) {
        System.out.println("  SMS to " + customer + ": " + message);
    }
}

// 6. LockerService
class LockerService {
    List<Locker> lockers;
    Map<String, Booking> bookings = new HashMap<>(); // otp -> booking
    LockerAssignmentStrategy strategy;
    NotificationService notifier;
    Random random = new Random(7);
    static final long EXPIRY_HOURS = 72;

    LockerService(List<Locker> lockers, LockerAssignmentStrategy strategy, NotificationService notifier) {
        this.lockers = lockers;
        this.strategy = strategy;
        this.notifier = notifier;
    }

    // 7. deliver
    synchronized String deliver(Package p, String customer, long now) {
        Locker locker = strategy.findLocker(lockers, p);
        if (locker == null) {
            throw new RuntimeException("No free locker for " + p.id + " (" + p.size + ")");
        }
        locker.pkg = p;
        String otp = generateOtp();
        bookings.put(otp, new Booking(otp, p, locker, now + EXPIRY_HOURS));
        notifier.send(customer, "Package " + p.id + " is in locker " + locker.id + ", OTP " + otp);
        return otp;
    }

    // 8. pickup
    synchronized Package pickup(String otp, long now) {
        Booking b = bookings.get(otp);
        if (b == null) {
            throw new RuntimeException("Invalid OTP " + otp);
        }
        if (now > b.expiryTime) {
            throw new RuntimeException("OTP " + otp + " expired, package " + b.pkg.id + " will be returned");
        }
        b.locker.pkg = null;
        b.status = BookingStatus.PICKED_UP;
        bookings.remove(otp);
        return b.pkg;
    }

    // 9. cleanup: free lockers whose packages were not picked up in time
    synchronized List<String> releaseExpired(long now) {
        List<String> returned = new ArrayList<>();
        Iterator<Map.Entry<String, Booking>> it = bookings.entrySet().iterator();
        while (it.hasNext()) {
            Booking b = it.next().getValue();
            if (now > b.expiryTime) {
                b.locker.pkg = null;
                b.status = BookingStatus.EXPIRED;
                returned.add(b.pkg.id + " from " + b.locker.id);
                it.remove();
            }
        }
        return returned;
    }

    private String generateOtp() {
        String otp;
        do {
            otp = String.valueOf(100000 + random.nextInt(900000));
        } while (bookings.containsKey(otp)); // keep OTPs unique
        return otp;
    }
}

// Demo: input + output
public class AmazonLockerDemo {
    public static void main(String[] args) {
        // Input: 3 lockers, time in hours
        List<Locker> lockers = new ArrayList<>();
        lockers.add(new Locker("L1", Size.SMALL));
        lockers.add(new Locker("L2", Size.MEDIUM));
        lockers.add(new Locker("L3", Size.LARGE));
        LockerService service = new LockerService(lockers, new SmallestFitFirst(), new SmsNotification());

        System.out.println("Hour 0: deliveries");
        String otp1 = service.deliver(new Package("P1", Size.SMALL), "Utkarsh", 0);
        String otp2 = service.deliver(new Package("P2", Size.SMALL), "Riya", 0);   // L1 taken -> next fit L2
        service.deliver(new Package("P3", Size.LARGE), "Aman", 0);
        try {
            service.deliver(new Package("P4", Size.MEDIUM), "Neha", 0);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("Hour 5: pickups");
        try {
            service.pickup("000000", 5);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }
        Package got = service.pickup(otp1, 5);
        System.out.println("  Utkarsh picked up " + got.id + ", L1 free = " + lockers.get(0).isFree());

        System.out.println("Hour 80: late pickup + cleanup");
        try {
            service.pickup(otp2, 80);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }
        System.out.println("  Returned to warehouse: " + service.releaseExpired(80));
        System.out.println("  L2 free = " + lockers.get(1).isFree() + ", L3 free = " + lockers.get(2).isFree());
    }
}
