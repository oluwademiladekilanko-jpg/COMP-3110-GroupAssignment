import java.util.HashMap;

public class VendingMachine {

    // slot code like "A1" -> snack name
    private HashMap<String, String> snacks = new HashMap<>();
    private HashMap<String, Double> prices = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();
    private double balance;
    private int itemsSold;

    public VendingMachine() {
        loadSlot("A1", "Chips", 1.50);
        loadSlot("A2", "Candy", 1.25);
        loadSlot("B1", "Soda", 2.00);
        loadSlot("B2", "Cookies", 1.75);
    }

    private void loadSlot(String code, String snack, double price) {
        snacks.put(code, snack);
        prices.put(code, price);
        stock.put(code, 5);
    }

    public void insertMoney(double amount) {
        if (amount != 0.25 && amount != 1.00 && amount != 2.00) {
            System.out.println("Coin rejected: $" + amount);
            return;
        }
        balance += amount;
        System.out.printf("Balance: $%.2f%n", balance);
    }

    public void buy(String code) {
        if (!snacks.containsKey(code)) {
            System.out.println("Invalid slot " + code);
        } else if (stock.get(code) == 0) {
            System.out.println(snacks.get(code) + " is sold out");
        } else if (balance < prices.get(code)) {
            System.out.println("Not enough money for " + snacks.get(code));
        } else {
            balance -= prices.get(code);
            stock.put(code, stock.get(code) - 1);
            itemsSold++;
            System.out.println("Enjoy your " + snacks.get(code) + "!");
        }
    }

    public double returnChange() {
        double change = balance;
        balance = 0;
        return change;
    }

    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();
        machine.insertMoney(2.00);
        machine.insertMoney(0.10);
        machine.buy("A1");
        machine.buy("B1");
        System.out.println("Change: $" + machine.returnChange());
        System.out.println("Items sold: " + machine.itemsSold);
    }
}
