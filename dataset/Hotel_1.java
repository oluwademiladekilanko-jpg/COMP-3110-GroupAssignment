public class Hotel {

    private String hotelName;
    private boolean[] roomBooked;
    private String[] guestNames;
    private double nightlyRate;

    public Hotel(String hotelName, int rooms) {
        this.hotelName = hotelName;
        this.roomBooked = new boolean[rooms];
        this.guestNames = new String[rooms];
        this.nightlyRate = 120.0;
    }

    public int checkIn(String guest) {
        for (int i = 0; i < roomBooked.length; i++) {
            if (!roomBooked[i]) {
                roomBooked[i] = true;
                guestNames[i] = guest;
                System.out.println(guest + " checked into room " + (i + 101));
                return i + 101;
            }
        }
        System.out.println("No rooms available");
        return -1;
    }

    public double checkOut(int roomNumber, int nights) {
        int index = roomNumber - 101;
        roomBooked[index] = false;
        guestNames[index] = null;
        return nights * nightlyRate;
    }

    public static void main(String[] args) {
        Hotel hotel = new Hotel("Seaside Inn", 3);
        int room = hotel.checkIn("Alex");
        hotel.checkIn("Jamie");
        System.out.println("Bill: $" + hotel.checkOut(room, 2));
    }
}
