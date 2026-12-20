import java.util.HashMap;

public class Hotel {

    private String hotelName;
    private int totalRooms;
    // room number -> guest staying there
    private HashMap<Integer, String> roomToGuest;
    // room type -> price per night
    private HashMap<String, Double> rates;

    public Hotel(String hotelName, int rooms) {
        this.hotelName = hotelName;
        this.totalRooms = rooms;
        this.roomToGuest = new HashMap<>();
        this.rates = new HashMap<>();
        rates.put("single", 120.0);
        rates.put("suite", 250.0);
    }

    public int checkIn(String guest) {
        for (int room = 101; room < 101 + totalRooms; room++) {
            if (!roomToGuest.containsKey(room)) {
                roomToGuest.put(room, guest);
                System.out.println("Welcome to " + hotelName + ", " + guest + "!");
                System.out.println(guest + " checked into room " + room);
                return room;
            }
        }
        System.out.println("No rooms available for " + guest);
        return -1;
    }

    public double checkOut(int roomNumber, int nights, String roomType, boolean loyaltyMember) {
        String guest = roomToGuest.remove(roomNumber);
        if (guest == null) {
            System.out.println("Room " + roomNumber + " is not occupied");
            return 0;
        }
        double bill = nights * rates.get(roomType);
        if (loyaltyMember) {
            bill = bill * 0.9;
        }
        return bill;
    }

    public static void main(String[] args) {
        Hotel hotel = new Hotel("Seaside Inn", 3);
        int room = hotel.checkIn("Alex");
        hotel.checkIn("Jamie");
        System.out.println("Bill: $" + hotel.checkOut(room, 2, "suite", true));
    }
}
