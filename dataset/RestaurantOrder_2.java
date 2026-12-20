import java.util.HashMap;
import java.util.Map;

public class RestaurantOrder {

    private static final double TAX_RATE = 0.13;

    private HashMap<String, Double> prices;
    private HashMap<String, Integer> quantities;
    private int tableNumber;
    private String server;

    public RestaurantOrder(int tableNumber, String server) {
        this.tableNumber = tableNumber;
        this.server = server;
        this.prices = new HashMap<>();
        this.quantities = new HashMap<>();
    }

    public void addItem(String item, double price) {
        prices.put(item, price);
        quantities.put(item, quantities.getOrDefault(item, 0) + 1);
        System.out.println("Added " + item + " to table " + tableNumber + " (server: " + server + ")");
    }

    public void removeItem(String item) {
        if (quantities.containsKey(item)) {
            int count = quantities.get(item) - 1;
            if (count == 0) {
                quantities.remove(item);
                prices.remove(item);
            } else {
                quantities.put(item, count);
            }
        }
    }

    public void printReceipt(double tipPercent) {
        System.out.println("Table " + tableNumber + " - Server: " + server);
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String item = entry.getKey();
            int count = entry.getValue();
            System.out.println(count + " x " + item
                    + " - $" + (prices.get(item) * count));
        }
        System.out.println("Total: $" + getTotal(tipPercent));
    }

    public double getSubtotal() {
        double total = 0;
        for (String item : quantities.keySet()) {
            total += prices.get(item) * quantities.get(item);
        }
        return total;
    }

    public double getTotal(double tipPercent) {
        double tax = getSubtotal() * TAX_RATE;
        double tip = getSubtotal() * tipPercent;
        return getSubtotal() + tax + tip;
    }

    public static void main(String[] args) {
        RestaurantOrder order = new RestaurantOrder(4, "Maria");
        order.addItem("Burger", 12.99);
        order.addItem("Fries", 4.50);
        order.addItem("Fries", 4.50);
        order.removeItem("Burger");
        order.printReceipt(0.15);
    }
}
