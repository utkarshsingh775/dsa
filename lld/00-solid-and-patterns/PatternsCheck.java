import java.util.*;

// BAD: one class, three reasons to change (maths, printing, database)
class Invoice {
    double amount;
    double total() { return amount * 1.18; }          // tax rule changes -> edit here
    void print() { System.out.println(total()); }     // print format changes -> edit here
    void saveToDb() { /* SQL */ }                     // DB changes -> edit here
}

// GOOD: each class has ONE job
class Bill {
    double amount;
    double total() { return amount * 1.18; }
}
class BillPrinter {
    void print(Bill b) { System.out.println(b.total()); }
}
class BillRepository {
    void save(Bill b) { /* SQL */ }
}

// BAD: every new vehicle type = edit this method (and maybe break old ones)
class FeeCalculator {
    double fee(String type, int hours) {
        if (type.equals("BIKE")) return hours * 20;
        else if (type.equals("CAR")) return hours * 50;
        else return hours * 100;                       // TRUCK... next: EV? bus?
    }
}

// GOOD: open for extension (new class), closed for modification (old code untouched)
interface FeeRule { double fee(int hours); }
class BikeFee implements FeeRule  { public double fee(int hours) { return hours * 20; } }
class CarFee implements FeeRule   { public double fee(int hours) { return hours * 50; } }
class EvCarFee implements FeeRule { public double fee(int hours) { return hours * 50 + 30; } }   // new rule = new class

// BAD: Penguin IS-A Bird, but breaks the promise "every bird can fly"
class Bird {
    void fly() { System.out.println("flying"); }
}
class Penguin extends Bird {
    void fly() { throw new UnsupportedOperationException(); }   // caller using Bird crashes
}

// GOOD: only promise what every subclass can actually do
interface Animal { void eat(); }
interface Flyer extends Animal { void fly(); }
class Sparrow implements Flyer {
    public void eat() { }
    public void fly() { System.out.println("flying"); }
}
class Emperor implements Animal {                       // penguin: eats, never asked to fly
    public void eat() { }
}

// BAD: fat interface, Robot is forced to implement eat()
interface Worker {
    void work();
    void eat();
}
class Robot implements Worker {
    public void work() { }
    public void eat() { throw new UnsupportedOperationException(); }
}

// GOOD: small interfaces, each class picks what it needs
interface Workable { void work(); }
interface Eatable  { void eat(); }
class Human implements Workable, Eatable {
    public void work() { }
    public void eat() { }
}
class Bot implements Workable {
    public void work() { }
}

// BAD: high-level class creates a concrete low-level class -> stuck with email forever
class EmailSender {
    void send(String msg) { }
}
class OrderAlerts {
    EmailSender sender = new EmailSender();           // hard-wired
    void orderPlaced() { sender.send("Order placed"); }
}

// GOOD: both depend on an interface; the concrete one is injected
interface MessageSender { void send(String msg); }
class SmsSender implements MessageSender { public void send(String msg) { } }
class MailSender implements MessageSender { public void send(String msg) { } }

class OrderNotifier {
    MessageSender sender;
    OrderNotifier(MessageSender sender) { this.sender = sender; }   // constructor injection
    void orderPlaced() { sender.send("Order placed"); }
}
// new OrderNotifier(new SmsSender())  or  new OrderNotifier(mockSender) in tests

// Swap an algorithm at runtime: one interface, many implementations
interface DiscountStrategy { double apply(double price); }

class NoDiscount implements DiscountStrategy {
    public double apply(double price) { return price; }
}
class FestiveDiscount implements DiscountStrategy {
    public double apply(double price) { return price * 0.8; }      // 20% off
}

class Checkout {
    DiscountStrategy discount;                                      // injected
    Checkout(DiscountStrategy discount) { this.discount = discount; }
    double pay(double price) { return discount.apply(price); }     // 1000 -> 800 with Festive
}

// Behaviour depends on the current state; each state is a class and decides the next state
interface LightState {
    void next(TrafficLight light);
    String color();
}
class RedState implements LightState {
    public void next(TrafficLight light) { light.state = new GreenState(); }
    public String color() { return "RED"; }
}
class GreenState implements LightState {
    public void next(TrafficLight light) { light.state = new YellowState(); }
    public String color() { return "GREEN"; }
}
class YellowState implements LightState {
    public void next(TrafficLight light) { light.state = new RedState(); }
    public String color() { return "YELLOW"; }
}
class TrafficLight {
    LightState state = new RedState();
    void change() { state.next(this); }                // no if-else on colour anywhere
}

// One object changes -> everyone subscribed gets told automatically
interface Subscriber { void update(String product); }

class EmailAlert implements Subscriber {
    public void update(String product) { System.out.println("Email: " + product + " is back"); }
}
class PushAlert implements Subscriber {
    public void update(String product) { System.out.println("Push: " + product + " is back"); }
}

class BackInStock {
    List<Subscriber> subscribers = new ArrayList<>();
    void subscribe(Subscriber s)   { subscribers.add(s); }
    void unsubscribe(Subscriber s) { subscribers.remove(s); }
    void restocked(String product) {
        for (Subscriber s : subscribers) {
            s.update(product);                         // publisher doesn't know who they are
        }
    }
}

// Creation logic in ONE place; callers ask by name, get an interface back
interface Payment { void pay(int amount); }
class UpiPay implements Payment  { public void pay(int amount) { } }
class CardPay implements Payment { public void pay(int amount) { } }
class CashPay implements Payment { public void pay(int amount) { } }

class PaymentFactory {
    static Payment create(String type) {
        if (type.equals("UPI")) return new UpiPay();
        if (type.equals("CARD")) return new CardPay();
        if (type.equals("CASH")) return new CashPay();
        throw new IllegalArgumentException("Unknown payment " + type);
    }
}
// Payment p = PaymentFactory.create("UPI");   caller never writes "new UpiPay()"

// Exactly one instance for the whole app (config, logger, connection pool)
class AppConfig {
    private static volatile AppConfig instance;        // volatile: other threads see it fully built
    private AppConfig() { }                            // private: nobody else can "new" it

    static AppConfig getInstance() {
        if (instance == null) {                        // 1st check: skip lock once created (fast)
            synchronized (AppConfig.class) {
                if (instance == null) {                // 2nd check: two threads waited on the lock
                    instance = new AppConfig();
                }
            }
        }
        return instance;
    }
}

// Many optional fields -> readable step-by-step construction, object stays immutable
class Pizza {
    private final String size;
    private final boolean cheese;
    private final List<String> toppings;

    private Pizza(PizzaBuilder b) {
        this.size = b.size;
        this.cheese = b.cheese;
        this.toppings = b.toppings;
    }

    static class PizzaBuilder {
        private String size = "MEDIUM";
        private boolean cheese = false;
        private List<String> toppings = new ArrayList<>();

        PizzaBuilder size(String s)    { this.size = s; return this; }
        PizzaBuilder cheese()          { this.cheese = true; return this; }
        PizzaBuilder topping(String t) { this.toppings.add(t); return this; }
        Pizza build()                  { return new Pizza(this); }
    }
}
// Pizza p = new Pizza.PizzaBuilder().size("LARGE").cheese().topping("olive").build();

// Add features by WRAPPING an object, instead of a subclass for every combination
interface Coffee {
    int cost();
    String desc();
}
class PlainCoffee implements Coffee {
    public int cost() { return 100; }
    public String desc() { return "Coffee"; }
}
class WithMilk implements Coffee {
    Coffee inner;
    WithMilk(Coffee inner) { this.inner = inner; }
    public int cost() { return inner.cost() + 20; }
    public String desc() { return inner.desc() + " + milk"; }
}
class WithSugar implements Coffee {
    Coffee inner;
    WithSugar(Coffee inner) { this.inner = inner; }
    public int cost() { return inner.cost() + 10; }
    public String desc() { return inner.desc() + " + sugar"; }
}
// new WithSugar(new WithMilk(new PlainCoffee())) -> 130, "Coffee + milk + sugar"

// Treat one item and a group of items the same way (tree structures)
interface Item { int size(); }

class Doc implements Item {
    int size;
    Doc(int size) { this.size = size; }
    public int size() { return size; }
}
class Dir implements Item {
    List<Item> children = new ArrayList<>();           // can hold Docs AND Dirs
    public int size() {
        int total = 0;
        for (Item child : children) {
            total += child.size();                     // same call, file or folder
        }
        return total;
    }
}

// Make a class with the wrong interface fit the one your code expects
interface PaymentGateway { boolean charge(int rupees); }      // what OUR code uses

class ThirdPartySdk {                                         // can't change this (external)
    boolean makePayment(long paise, String currency) { return true; }
}

class SdkAdapter implements PaymentGateway {
    ThirdPartySdk sdk = new ThirdPartySdk();
    public boolean charge(int rupees) {
        return sdk.makePayment(rupees * 100L, "INR");         // translate the call
    }
}

// Pass a request along a chain; each handler does its part and passes the rest on
abstract class NoteHandler {
    NoteHandler next;
    int note;
    NoteHandler(int note, NoteHandler next) { this.note = note; this.next = next; }

    void dispense(int amount) {
        int count = amount / note;
        if (count > 0) {
            System.out.println(count + " x " + note);
        }
        int left = amount % note;
        if (left > 0 && next != null) {
            next.dispense(left);                       // hand the rest to the next handler
        }
    }
}
class Note500 extends NoteHandler { Note500(NoteHandler n) { super(500, n); } }
class Note200 extends NoteHandler { Note200(NoteHandler n) { super(200, n); } }
class Note100 extends NoteHandler { Note100(NoteHandler n) { super(100, n); } }
// new Note500(new Note200(new Note100(null))).dispense(1800) -> 3x500, 1x200, 1x100

public class PatternsCheck {
    public static void main(String[] args) {
        System.out.println("Strategy: " + new Checkout(new FestiveDiscount()).pay(1000));
        TrafficLight t = new TrafficLight();
        String seq = t.state.color();
        for (int i = 0; i < 3; i++) { t.change(); seq += " -> " + t.state.color(); }
        System.out.println("State: " + seq);
        BackInStock b = new BackInStock();
        b.subscribe(new EmailAlert()); b.subscribe(new PushAlert());
        System.out.print("Observer: "); b.restocked("iPhone");
        System.out.println("Factory: " + PaymentFactory.create("UPI").getClass().getSimpleName());
        System.out.println("Singleton: same object = " + (AppConfig.getInstance() == AppConfig.getInstance()));
        Pizza p = new Pizza.PizzaBuilder().size("LARGE").cheese().topping("olive").build();
        System.out.println("Builder: built " + p.getClass().getSimpleName());
        Coffee c = new WithSugar(new WithMilk(new PlainCoffee()));
        System.out.println("Decorator: " + c.desc() + " = " + c.cost());
        Dir root = new Dir(); Dir sub = new Dir();
        sub.children.add(new Doc(5)); root.children.add(sub); root.children.add(new Doc(3));
        System.out.println("Composite: total size = " + root.size());
        System.out.println("Adapter: charged = " + new SdkAdapter().charge(499));
        System.out.println("Chain: 1800 ->");
        new Note500(new Note200(new Note100(null))).dispense(1800);
    }
}
