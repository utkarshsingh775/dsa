import java.util.*;

// 1. Coin + Product
enum Coin {
    ONE(1), TWO(2), FIVE(5), TEN(10);
    int value;
    Coin(int value) {
        this.value = value;
    }
}

class Product {
    String code;
    String name;
    int price;

    Product(String code, String name, int price) {
        this.code = code;
        this.name = name;
        this.price = price;
    }
}

// 2. Inventory: code -> product, code -> count
class Inventory {
    Map<String, Product> products = new HashMap<>();
    Map<String, Integer> stock = new HashMap<>();

    void add(Product p, int count) {
        products.put(p.code, p);
        stock.put(p.code, stock.getOrDefault(p.code, 0) + count);
    }

    boolean inStock(String code) {
        return stock.getOrDefault(code, 0) > 0;
    }

    void reduce(String code) {
        stock.put(code, stock.get(code) - 1);
    }

    boolean isEmpty() {
        for (int c : stock.values()) {
            if (c > 0) {
                return false;
            }
        }
        return true;
    }
}

// 3. State interface: same buttons, different behaviour per state
interface State {
    void insertCoin(VendingMachine vm, Coin coin);
    void selectProduct(VendingMachine vm, String code);
    void cancel(VendingMachine vm);
}

// 4. States
class IdleState implements State {
    public void insertCoin(VendingMachine vm, Coin coin) {
        vm.balance += coin.value;
        System.out.println("  Inserted " + coin.value + ", balance " + vm.balance);
        vm.setState(new HasMoneyState());
    }

    public void selectProduct(VendingMachine vm, String code) {
        System.out.println("  Insert money first");
    }

    public void cancel(VendingMachine vm) {
        System.out.println("  Nothing to cancel");
    }
}

class HasMoneyState implements State {
    public void insertCoin(VendingMachine vm, Coin coin) {
        vm.balance += coin.value;
        System.out.println("  Inserted " + coin.value + ", balance " + vm.balance);
    }

    public void selectProduct(VendingMachine vm, String code) {
        Product p = vm.inventory.products.get(code);
        if (p == null || !vm.inventory.inStock(code)) {
            System.out.println("  " + code + " not available, pick another or cancel");
            return;
        }
        if (vm.balance < p.price) {
            System.out.println("  " + p.name + " costs " + p.price + ", insert " + (p.price - vm.balance) + " more");
            return;
        }
        vm.inventory.reduce(code);
        int change = vm.balance - p.price;
        vm.balance = 0;
        System.out.println("  Dispensed " + p.name + ", change " + change);
        if (vm.inventory.isEmpty()) {
            vm.setState(new SoldOutState());
        } else {
            vm.setState(new IdleState());
        }
    }

    public void cancel(VendingMachine vm) {
        System.out.println("  Refunded " + vm.balance);
        vm.balance = 0;
        vm.setState(new IdleState());
    }
}

class SoldOutState implements State {
    public void insertCoin(VendingMachine vm, Coin coin) {
        System.out.println("  Sold out, coin " + coin.value + " returned");
    }

    public void selectProduct(VendingMachine vm, String code) {
        System.out.println("  Sold out");
    }

    public void cancel(VendingMachine vm) {
        System.out.println("  Nothing to cancel");
    }
}

// 5. VendingMachine: holds data, delegates every button to the current state
class VendingMachine {
    Inventory inventory = new Inventory();
    int balance = 0;
    State state = new IdleState();

    void setState(State s) {
        state = s;
        System.out.println("  [state -> " + s.getClass().getSimpleName() + "]");
    }

    synchronized void insertCoin(Coin c) { state.insertCoin(this, c); }
    synchronized void selectProduct(String code) { state.selectProduct(this, code); }
    synchronized void cancel() { state.cancel(this); }

    // admin refill: SoldOut -> Idle
    synchronized void refill(Product p, int count) {
        inventory.add(p, count);
        if (state instanceof SoldOutState) {
            setState(new IdleState());
        }
    }
}

// Demo: input + output
public class VendingMachineDemo {
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine();
        Product coke = new Product("A1", "Coke", 25);
        Product chips = new Product("B1", "Chips", 10);
        vm.refill(coke, 1);
        vm.refill(chips, 1);

        System.out.println("1) Select without money");
        vm.selectProduct("A1");

        System.out.println("2) Insert 10 + 10, buy Coke (25)");
        vm.insertCoin(Coin.TEN);
        vm.insertCoin(Coin.TEN);
        vm.selectProduct("A1");
        vm.insertCoin(Coin.TEN);
        vm.selectProduct("A1");

        System.out.println("3) Insert 5, cancel");
        vm.insertCoin(Coin.FIVE);
        vm.cancel();

        System.out.println("4) Coke is gone; buy Chips with 10");
        vm.insertCoin(Coin.TEN);
        vm.selectProduct("A1");
        vm.selectProduct("B1");

        System.out.println("5) Machine is empty");
        vm.insertCoin(Coin.TWO);

        System.out.println("6) Admin refills Chips");
        vm.refill(chips, 5);
    }
}
