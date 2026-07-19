import java.util.HashMap;
import java.util.Map;

// ---------- Product ----------
class Product {
    private String code;
    private String name;
    private double price;

    public Product(String code, String name, double price) {
        this.code = code;
        this.name = name;
        this.price = price;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}

// ---------- ProductStock ----------
class ProductStock {
    private Product product;
    private int quantity;

    public ProductStock(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void reduceQuantity(int qty) { this.quantity -= qty; }
    public void addQuantity(int qty) { this.quantity += qty; }
}

// ---------- Inventory ----------
class Inventory {
    private HashMap<String, ProductStock> stockMap;

    public Inventory() {
        stockMap = new HashMap<>();
    }

    public void addStock(String code, String name, double price, int qty) {
        if (stockMap.containsKey(code)) {
            stockMap.get(code).addQuantity(qty);
        } else {
            Product product = new Product(code, name, price);
            stockMap.put(code, new ProductStock(product, qty));
        }
    }

    public boolean checkAvailability(String code, int qty) {
        ProductStock stock = stockMap.get(code);
        if (stock == null) return false;
        return stock.getQuantity() >= qty;
    }

    public void reduceStock(String code, int qty) {
        ProductStock stock = stockMap.get(code);
        if (stock != null) stock.reduceQuantity(qty);
    }

    public double getPrice(String code) {
        ProductStock stock = stockMap.get(code);
        return (stock == null) ? -1 : stock.getProduct().getPrice();
    }

    public Product getProduct(String code) {
        ProductStock stock = stockMap.get(code);
        return (stock == null) ? null : stock.getProduct();
    }

    public void printStock() {
        for (String code : stockMap.keySet()) {
            ProductStock stock = stockMap.get(code);
            System.out.println(code + " - " + stock.getProduct().getName()
                    + " : " + stock.getQuantity() + " left");
        }
    }
}

// ---------- Cart ----------
class Cart {
    private HashMap<String, Integer> items;

    public Cart() {
        items = new HashMap<>();
    }

    public void addItem(String code, int qty) {
        items.put(code, items.getOrDefault(code, 0) + qty);
    }

    public void removeItem(String code) {
        items.remove(code);
    }

    public Map<String, Integer> getItems() { return items; }

    public double getTotalPrice(Inventory inventory) {
        double total = 0;
        for (String code : items.keySet()) {
            int qty = items.get(code);
            double price = inventory.getPrice(code);
            total += qty * price;
        }
        return total;
    }

    public void clearCart() {
        items.clear();
    }
}

// ---------- State interface ----------
interface State {
    void selectProduct(VendingMachine vm, String code, int qty);
    void makePayment(VendingMachine vm, double amount);
    void dispenseProduct(VendingMachine vm);
}

// ---------- IdleState ----------
class IdleState implements State {
    public void selectProduct(VendingMachine vm, String code, int qty) {
        boolean available = vm.getInventory().checkAvailability(code, qty);
        if (!available) {
            System.out.println("Sorry, that product is out of stock.");
            vm.setState(new OutOfStockState());
            return;
        }
        vm.getCart().addItem(code, qty);
        System.out.println("Added " + qty + " x " + vm.getInventory().getProduct(code).getName() + " to cart.");
        vm.setState(new SelectingState());
    }

    public void makePayment(VendingMachine vm, double amount) {
        System.out.println("Please select a product first.");
    }

    public void dispenseProduct(VendingMachine vm) {
        System.out.println("Nothing to dispense yet.");
    }
}

// ---------- SelectingState ----------
class SelectingState implements State {
    public void selectProduct(VendingMachine vm, String code, int qty) {
        boolean available = vm.getInventory().checkAvailability(code, qty);
        if (!available) {
            System.out.println("Sorry, that product is out of stock.");
            vm.setState(new OutOfStockState());
            return;
        }
        vm.getCart().addItem(code, qty);
        System.out.println("Added " + qty + " x " + vm.getInventory().getProduct(code).getName() + " to cart.");
    }

    public void makePayment(VendingMachine vm, double amount) {
        double total = vm.getCart().getTotalPrice(vm.getInventory());
        System.out.println("Cart total: Rs." + total);
        if (amount == total) {
            System.out.println("Payment of Rs." + amount + " received via UPI.");
            vm.setState(new PaymentPendingState());
        } else {
            System.out.println("Payment failed. Amount entered does not match total.");
        }
    }

    public void dispenseProduct(VendingMachine vm) {
        System.out.println("Please complete payment before dispensing.");
    }
}

// ---------- PaymentPendingState ----------
class PaymentPendingState implements State {
    public void selectProduct(VendingMachine vm, String code, int qty) {
        System.out.println("Already paid, cannot select more items now.");
    }

    public void makePayment(VendingMachine vm, double amount) {
        System.out.println("Payment already received. Please wait for dispensing.");
    }

    public void dispenseProduct(VendingMachine vm) {
        vm.setState(new DispensingState());
        System.out.println("Dispensing your items...");
        for (String code : vm.getCart().getItems().keySet()) {
            int qty = vm.getCart().getItems().get(code);
            vm.getInventory().reduceStock(code, qty);
            System.out.println("Dispensed " + qty + " x " + vm.getInventory().getProduct(code).getName());
        }
        vm.getCart().clearCart();
        System.out.println("Thank you! Come again.");
        vm.setState(new IdleState());
    }
}

// ---------- DispensingState ----------
class DispensingState implements State {
    public void selectProduct(VendingMachine vm, String code, int qty) {
        System.out.println("Machine is busy dispensing, please wait.");
    }

    public void makePayment(VendingMachine vm, double amount) {
        System.out.println("Machine is busy dispensing, please wait.");
    }

    public void dispenseProduct(VendingMachine vm) {
        System.out.println("Already dispensing.");
    }
}

// ---------- OutOfStockState ----------
class OutOfStockState implements State {
    public void selectProduct(VendingMachine vm, String code, int qty) {
        boolean available = vm.getInventory().checkAvailability(code, qty);
        if (!available) {
            System.out.println("Still out of stock. Try another product.");
            return;
        }
        vm.getCart().addItem(code, qty);
        System.out.println("Added " + qty + " x " + vm.getInventory().getProduct(code).getName() + " to cart.");
        vm.setState(new SelectingState());
    }

    public void makePayment(VendingMachine vm, double amount) {
        System.out.println("Cannot pay, please select an available product first.");
    }

    public void dispenseProduct(VendingMachine vm) {
        System.out.println("Nothing to dispense.");
    }
}

// ---------- VendingMachine ----------
class VendingMachine {
    private State currentState;
    private Inventory inventory;
    private Cart cart;

    public VendingMachine() {
        this.inventory = new Inventory();
        this.cart = new Cart();
        this.currentState = new IdleState();
    }

    public void setState(State state) { this.currentState = state; }
    public State getCurrentState() { return currentState; }
    public Inventory getInventory() { return inventory; }
    public Cart getCart() { return cart; }

    public void selectProduct(String code, int qty) {
        currentState.selectProduct(this, code, qty);
    }

    public void makePayment(double amount) {
        currentState.makePayment(this, amount);
    }

    public void dispenseProduct() {
        currentState.dispenseProduct(this);
    }
}

// ---------- Main (test) ----------
public class Main {
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine();

        vm.getInventory().addStock("A1", "Coke", 20.0, 5);
        vm.getInventory().addStock("A2", "Chips", 15.0, 0); // out of stock
        vm.getInventory().addStock("A3", "Water", 10.0, 3);

        System.out.println("---- Starting stock ----");
        vm.getInventory().printStock();

        System.out.println("\n---- User selects Coke ----");
        vm.selectProduct("A1", 1);

        System.out.println("\n---- User tries Chips (out of stock) ----");
        vm.selectProduct("A2", 1);

        System.out.println("\n---- User also adds Water ----");
        vm.selectProduct("A3", 2);

        System.out.println("\n---- User tries wrong payment ----");
        vm.makePayment(999);

        System.out.println("\n---- User pays correct amount ----");
        vm.makePayment(40); // 1x20 (Coke) + 2x10 (Water) = 40

        System.out.println("\n---- Dispensing ----");
        vm.dispenseProduct();

        System.out.println("\n---- Final stock ----");
        vm.getInventory().printStock();
    }
}
