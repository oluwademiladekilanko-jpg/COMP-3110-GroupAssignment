public class VendingMachine {

    private String[] snacks = {"Chips", "Candy", "Soda", "Cookies"};
    private double[] prices = {1.50, 1.25, 2.00, 1.75};
    private int[] stock = {5, 5, 5, 5};
    private double balance;

    public void insertMoney(double amount) {
        balance += amount;
        System.out.println("Balance: $" + balance);
    }

    public void buy(int slot) {
        if (stock[slot] == 0) {
            System.out.println(snacks[slot] + " is sold out");
        } else if (balance < prices[slot]) {
            System.out.println("Not enough money for " + snacks[slot]);
        } else {
            balance -= prices[slot];
            stock[slot]--;
            System.out.println("Enjoy your " + snacks[slot] + "!");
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
        machine.buy(0);
        machine.buy(2);
        System.out.println("Change: $" + machine.returnChange());
    }
}
