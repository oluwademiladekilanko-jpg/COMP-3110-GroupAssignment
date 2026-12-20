import java.util.HashMap;

public class ParkingGarage {

    private static final double DAILY_MAX = 20.00;

    private String[] plates;
    // licence plate -> spot number the car is parked in
    private HashMap<String, Integer> plateToSpot;
    private double hourlyRate;

    public ParkingGarage(int numberOfSpots, double hourlyRate) {
        plates = new String[numberOfSpots];
        plateToSpot = new HashMap<>();
        this.hourlyRate = hourlyRate;
    }

    public int getFreeSpots() {
        return plates.length - plateToSpot.size();
    }

    public int park(String plate) {
        if (plateToSpot.containsKey(plate)) {
            System.out.println(plate + " is already parked");
            return plateToSpot.get(plate);
        }
        for (int i = 0; i < plates.length; i++) {
            if (plates[i] == null) {
                plates[i] = plate;
                plateToSpot.put(plate, i);
                return i;
            }
        }
        System.out.println("Garage is full! " + plate + " turned away");
        return -1;
    }

    public double leave(String plate, int hours, boolean motorcycle) {
        Integer spot = plateToSpot.remove(plate);
        if (spot == null) {
            return 0;
        }
        plates[spot] = null;
        double fee = Math.min(hours * hourlyRate, DAILY_MAX);
        return motorcycle ? fee / 2 : fee;
    }

    public void printGarage() {
        for (int i = 0; i < plates.length; i++) {
            String status = plates[i] == null ? "empty" : plates[i];
            System.out.println("Spot " + i + ": " + status);
        }
    }

    public static void main(String[] args) {
        ParkingGarage garage = new ParkingGarage(5, 3.00);
        garage.park("ABC123");
        garage.park("XYZ789");
        garage.park("ABC123");
        garage.printGarage();
        System.out.println("Fee: $" + garage.leave("ABC123", 3, false));
        System.out.println("Free spots: " + garage.getFreeSpots());
    }
}
