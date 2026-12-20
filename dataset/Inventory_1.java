public class Inventory {

    private String[] productNames;
    private int[] quantities;
    private int productCount;

    public Inventory(int capacity) {
        productNames = new String[capacity];
        quantities = new int[capacity];
        productCount = 0;
    }

    public void addProduct(String name, int quantity) {
        productNames[productCount] = name;
        quantities[productCount] = quantity;
        productCount++;
    }

    public int findProduct(String name) {
        for (int i = 0; i < productCount; i++) {
            if (productNames[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    public void ship(String name, int amount) {
        int index = findProduct(name);
        if (index == -1) {
            System.out.println("No such product: " + name);
        } else if (quantities[index] < amount) {
            System.out.println("Not enough " + name + " in stock");
        } else {
            quantities[index] -= amount;
            System.out.println("Shipped " + amount + " " + name);
        }
    }

    public void printStock() {
        for (int i = 0; i < productCount; i++) {
            System.out.println(productNames[i] + ": " + quantities[i]);
        }
    }

    public static void main(String[] args) {
        Inventory warehouse = new Inventory(10);
        warehouse.addProduct("Chairs", 40);
        warehouse.addProduct("Desks", 12);
        warehouse.ship("Chairs", 15);
        warehouse.ship("Lamps", 2);
        warehouse.printStock();
    }
}
