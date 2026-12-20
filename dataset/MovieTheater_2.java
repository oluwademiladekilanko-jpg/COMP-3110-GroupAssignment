import java.util.Arrays;
import java.util.HashMap;

public class MovieTheater {

    private char[][] seats;
    private String movieTitle;
    private String showtime;
    // seat label like "A3" -> name of the customer who booked it
    private HashMap<String, String> bookings;

    public MovieTheater(String movieTitle, String showtime, int rows, int seatsPerRow) {
        this.movieTitle = movieTitle;
        this.showtime = showtime;
        this.bookings = new HashMap<>();
        seats = new char[rows][seatsPerRow];
        for (char[] row : seats) {
            Arrays.fill(row, 'O');
        }
    }

    public double getTicketPrice() {
        return showtime.compareTo("17:00") < 0 ? 9.00 : 12.50;
    }

    public boolean bookSeat(String label, String customer) {
        int row = label.charAt(0) - 'A';
        int seat = Integer.parseInt(label.substring(1)) - 1;
        if (seats[row][seat] == 'X') {
            System.out.println("Seat " + label + " is already taken by " + bookings.get(label));
            return false;
        }
        seats[row][seat] = 'X';
        bookings.put(label, customer);
        return true;
    }

    public void cancelSeat(String label) {
        if (bookings.remove(label) != null) {
            seats[label.charAt(0) - 'A'][Integer.parseInt(label.substring(1)) - 1] = 'O';
        }
    }

    public void showSeats() {
        System.out.println("Seating for " + movieTitle + " at " + showtime);
        for (int r = 0; r < seats.length; r++) {
            System.out.print((char) ('A' + r) + "  ");
            for (int s = 0; s < seats[r].length; s++) {
                System.out.print(seats[r][s] + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        MovieTheater theater = new MovieTheater("Dune", "14:30", 3, 5);
        theater.bookSeat("A3", "Kim");
        theater.bookSeat("A3", "Lee");
        theater.cancelSeat("A3");
        theater.bookSeat("A3", "Lee");
        theater.showSeats();
        System.out.println("Ticket price: $" + theater.getTicketPrice());
    }
}
