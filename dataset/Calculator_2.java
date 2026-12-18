public class Calculator {

    // adds two numbers
    public int add(int x, int y) {
        return x + y;
    }

    // subtracts the second number from the first
    public int subtract(int x, int y) {
        return x - y;
    }

    public double divide(int x, int y) {
        if (y == 0) {
            System.out.println("Error: cannot divide by zero");
            return 0;
        }
        return (double) x / y;
    }

    public int multiply(int x, int y) {
        return x * y;
    }

    public int modulo(int x, int y) {
        return x % y;
    }

    public static void main(String[] args) {
        Calculator calc = new Calculator();
        System.out.println("Add: " + calc.add(5, 3));
        System.out.println("Subtract: " + calc.subtract(5, 3));
        System.out.println("Multiply: " + calc.multiply(5, 3));
        System.out.println("Divide: " + calc.divide(5, 3));
        System.out.println("Modulo: " + calc.modulo(5, 3));
    }
}
