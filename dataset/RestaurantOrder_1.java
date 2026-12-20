import java.util.ArrayList;

public class RestaurantOrder {

    private ArrayList<String> items;
    private ArrayList<Double> prices;
    private int tableNumber;
    private double tip;

    public RestaurantOrder(int tableNumber) {
        this.tableNumber = tableNumber;
        this.items = new ArrayList<>();
        this.prices = new ArrayList<>();
        this.tip = 0.0;
    }

    public void addItem(String item, double price) {
        items.add(item);
        prices.add(price);
        System.out.println("Added " + item + " to table " + tableNumber);
    }

    public void removeItem(String item) {
        int index = items.indexOf(item);
        if (index != -1) {
            items.remove(index);
            prices.remove(index);
        }
    }

    public double getSubtotal() {
        double total = 0;
        for (int i = 0; i < prices.size(); i++) {
            total += prices.get(i);
        }
        return total;
    }

    public void setTip(double tip) {
        this.tip = tip;
    }

    public double getTotal() {
        double tax = getSubtotal() * 0.13;
        return getSubtotal() + tax + tip;
    }

    public void printReceipt() {
        System.out.println("Table " + tableNumber);
        for (int i = 0; i < items.size(); i++) {
            System.out.println(items.get(i) + " - $" + prices.get(i));
        }
        System.out.println("Total: $" + getTotal());
    }

    public static void main(String[] args) {
        RestaurantOrder order = new RestaurantOrder(4);
        order.addItem("Burger", 12.99);
        order.addItem("Fries", 4.50);
        order.setTip(3.00);
        order.printReceipt();
    }
}
