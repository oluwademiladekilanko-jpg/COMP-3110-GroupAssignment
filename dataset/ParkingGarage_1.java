public class ParkingGarage {

    private boolean[] spots;
    private String[] plates;
    private int carsParked;
    private double hourlyRate;

    public ParkingGarage(int numberOfSpots) {
        spots = new boolean[numberOfSpots];
        plates = new String[numberOfSpots];
        carsParked = 0;
        hourlyRate = 3.00;
    }

    public int park(String plate) {
        for (int i = 0; i < spots.length; i++) {
            if (!spots[i]) {
                spots[i] = true;
                plates[i] = plate;
                carsParked++;
                return i;
            }
        }
        System.out.println("Garage is full!");
        return -1;
    }

    public double leave(int spot, int hours) {
        spots[spot] = false;
        plates[spot] = null;
        carsParked--;
        return hours * hourlyRate;
    }

    public int getFreeSpots() {
        return spots.length - carsParked;
    }

    public void printGarage() {
        for (int i = 0; i < spots.length; i++) {
            if (spots[i]) {
                System.out.println("Spot " + i + ": " + plates[i]);
            } else {
                System.out.println("Spot " + i + ": empty");
            }
        }
    }

    public static void main(String[] args) {
        ParkingGarage garage = new ParkingGarage(5);
        int spot = garage.park("ABC123");
        garage.park("XYZ789");
        garage.printGarage();
        System.out.println("Fee: $" + garage.leave(spot, 3));
        System.out.println("Free spots: " + garage.getFreeSpots());
    }
}
