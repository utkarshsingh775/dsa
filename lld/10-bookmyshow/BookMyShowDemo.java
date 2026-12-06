import java.util.*;

// 1. Enums
enum SeatStatus { AVAILABLE, LOCKED, BOOKED }
enum BookingStatus { PENDING, CONFIRMED, EXPIRED }

// 2. Movie, Seat, Show
class Movie {
    String id;
    String title;

    Movie(String id, String title) {
        this.id = id;
        this.title = title;
    }
}

class Seat {
    String id;
    int price;
    SeatStatus status = SeatStatus.AVAILABLE;
    String lockedBy;
    long lockedUntil;

    Seat(String id, int price) {
        this.id = id;
        this.price = price;
    }
}

class Show {
    String id;
    Movie movie;
    String screen;
    String time;
    Map<String, Seat> seats = new LinkedHashMap<>();

    Show(String id, Movie movie, String screen, String time) {
        this.id = id;
        this.movie = movie;
        this.screen = screen;
        this.time = time;
    }
}

// 3. Booking
class Booking {
    String id;
    String userId;
    Show show;
    List<Seat> seats;
    int amount;
    BookingStatus status = BookingStatus.PENDING;

    Booking(String id, String userId, Show show, List<Seat> seats) {
        this.id = id;
        this.userId = userId;
        this.show = show;
        this.seats = seats;
        for (Seat s : seats) {
            amount += s.price;
        }
    }
}

// 4. Interfaces
interface SeatLockProvider {
    boolean lock(Show show, List<String> seatIds, String userId, long now);
    boolean isLockedBy(Seat seat, String userId, long now);
}

interface PaymentService {
    boolean pay(String userId, int amount);
}

// 5. In-memory lock with timeout (Redis SETNX + TTL in production)
class InMemorySeatLock implements SeatLockProvider {
    long ttlMs;

    InMemorySeatLock(long ttlMs) {
        this.ttlMs = ttlMs;
    }

    public synchronized boolean lock(Show show, List<String> seatIds, String userId, long now) {
        // check ALL first, then lock ALL (no half-locked bookings)
        for (String id : seatIds) {
            Seat s = show.seats.get(id);
            if (s == null || s.status == SeatStatus.BOOKED) {
                return false;
            }
            if (s.status == SeatStatus.LOCKED && now < s.lockedUntil && !s.lockedBy.equals(userId)) {
                return false; // someone else holds a live lock
            }
        }
        for (String id : seatIds) {
            Seat s = show.seats.get(id);
            s.status = SeatStatus.LOCKED;
            s.lockedBy = userId;
            s.lockedUntil = now + ttlMs;
        }
        return true;
    }

    public synchronized boolean isLockedBy(Seat s, String userId, long now) {
        return s.status == SeatStatus.LOCKED && userId.equals(s.lockedBy) && now < s.lockedUntil;
    }
}

class UpiPayment implements PaymentService {
    public boolean pay(String userId, int amount) {
        System.out.println("  " + userId + " paid Rs " + amount);
        return true;
    }
}

// 6. BookingService: the boss
class BookingService {
    SeatLockProvider lockProvider;
    PaymentService payment;
    Map<String, Booking> bookings = new HashMap<>();
    int counter = 0;

    BookingService(SeatLockProvider lockProvider, PaymentService payment) {
        this.lockProvider = lockProvider;
        this.payment = payment;
    }

    // 7. step 1: choose seats -> lock them for 5 min
    Booking createBooking(String userId, Show show, List<String> seatIds, long now) {
        if (!lockProvider.lock(show, seatIds, userId, now)) {
            throw new RuntimeException(userId + ": seats " + seatIds + " not available");
        }
        List<Seat> seats = new ArrayList<>();
        for (String id : seatIds) {
            seats.add(show.seats.get(id));
        }
        counter++;
        Booking b = new Booking("BK" + counter, userId, show, seats);
        bookings.put(b.id, b);
        return b;
    }

    // 8. step 2: pay -> confirm only if the lock is still ours
    synchronized Booking confirmBooking(String bookingId, long now) {
        Booking b = bookings.get(bookingId);
        for (Seat s : b.seats) {
            if (!lockProvider.isLockedBy(s, b.userId, now)) {
                b.status = BookingStatus.EXPIRED;
                throw new RuntimeException(b.id + ": lock expired, please choose seats again");
            }
        }
        if (!payment.pay(b.userId, b.amount)) {
            throw new RuntimeException("Payment failed");
        }
        for (Seat s : b.seats) {
            s.status = SeatStatus.BOOKED;
        }
        b.status = BookingStatus.CONFIRMED;
        return b;
    }
}

// Demo: input + output (time in minutes, lock = 5 min)
public class BookMyShowDemo {
    static void print(Show show, long now) {
        StringBuilder sb = new StringBuilder("  Seats: ");
        for (Seat s : show.seats.values()) {
            if (s.status == SeatStatus.LOCKED && now >= s.lockedUntil) {
                sb.append(s.id).append("=AVAILABLE(lock expired)");
            } else {
                sb.append(s.id).append("=").append(s.status);
                if (s.status == SeatStatus.LOCKED) {
                    sb.append("(").append(s.lockedBy).append(")");
                }
            }
            sb.append("  ");
        }
        System.out.println(sb);
    }

    public static void main(String[] args) {
        long MIN = 60_000;
        Show show = new Show("S1", new Movie("M1", "Dune 3"), "Screen 2", "7 PM");
        for (String id : new String[]{"A1", "A2", "A3", "A4"}) {
            show.seats.put(id, new Seat(id, 200));
        }
        BookingService service = new BookingService(new InMemorySeatLock(5 * MIN), new UpiPayment());

        System.out.println("t=0  Utkarsh picks A1, A2");
        Booking b1 = service.createBooking("Utkarsh", show, Arrays.asList("A1", "A2"), 0);
        print(show, 0);

        System.out.println("t=1  Riya picks A2, A3 (A2 is locked)");
        try {
            service.createBooking("Riya", show, Arrays.asList("A2", "A3"), 1 * MIN);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("t=1  Riya picks A3, A4 and pays at t=2");
        Booking b2 = service.createBooking("Riya", show, Arrays.asList("A3", "A4"), 1 * MIN);
        service.confirmBooking(b2.id, 2 * MIN);
        print(show, 2 * MIN);

        System.out.println("t=6  Utkarsh tries to pay (lock ended at t=5)");
        try {
            service.confirmBooking(b1.id, 6 * MIN);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("t=7  Aman picks A1 (old lock expired, so it's free)");
        Booking b3 = service.createBooking("Aman", show, Arrays.asList("A1"), 7 * MIN);
        service.confirmBooking(b3.id, 8 * MIN);
        print(show, 8 * MIN);
        System.out.println("  " + b1.id + "=" + b1.status + ", " + b2.id + "=" + b2.status + ", " + b3.id + "=" + b3.status);
    }
}
