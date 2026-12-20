import java.util.HashMap;

public class Inventory {

    private static final int REORDER_LEVEL = 10;

    // product name -> quantity in stock
    private HashMap<String, Integer> stock;
    // aisle code like "A1" -> products stored there, separated by commas
    private HashMap<String, String> aisles;

    public Inventory() {
        stock = new HashMap<>();
        aisles = new HashMap<>();
    }

    public void addProduct(String name, int quantity, String aisle) {
        stock.put(name, stock.getOrDefault(name, 0) + quantity);
        String products = aisles.getOrDefault(aisle, "");
        aisles.put(aisle, products.isEmpty() ? name : products + "," + name);
    }

    public void ship(String name, int amount) {
        if (!stock.containsKey(name)) {
            System.out.println("No such product: " + name);
            return;
        }
        int available = stock.get(name);
        if (available < amount) {
            System.out.println("Not enough " + name + " in stock (only " + available + ")");
            return;
        }
        stock.put(name, available - amount);
        System.out.println("Shipped " + amount + " " + name);
        if (available - amount < REORDER_LEVEL) {
            System.out.println("Warning: reorder " + name);
        }
    }

    public void restock(String name, int amount) {
        stock.put(name, stock.getOrDefault(name, 0) + amount);
    }

    public void printStock() {
        for (String aisle : aisles.keySet()) {
            System.out.println("Aisle " + aisle + ":");
            for (String name : aisles.get(aisle).split(",")) {
                System.out.println("  " + name + ": " + stock.get(name));
            }
        }
    }

    public static void main(String[] args) {
        Inventory warehouse = new Inventory();
        warehouse.addProduct("Chairs", 40, "A1");
        warehouse.addProduct("Desks", 12, "A1");
        warehouse.addProduct("Lamps", 8, "B2");
        warehouse.ship("Chairs", 15);
        warehouse.ship("Desks", 5);
        warehouse.restock("Desks", 20);
        warehouse.printStock();
    }
}
