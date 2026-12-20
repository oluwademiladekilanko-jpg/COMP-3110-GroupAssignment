public class MovieTheater {

    private char[][] seats;
    private String movieTitle;
    private double ticketPrice;

    public MovieTheater(String movieTitle, int rows, int seatsPerRow) {
        this.movieTitle = movieTitle;
        this.ticketPrice = 12.50;
        seats = new char[rows][seatsPerRow];
        for (int r = 0; r < rows; r++) {
            for (int s = 0; s < seatsPerRow; s++) {
                seats[r][s] = 'O';
            }
        }
    }

    public boolean bookSeat(int row, int seat) {
        if (seats[row][seat] == 'X') {
            System.out.println("Seat already taken");
            return false;
        }
        seats[row][seat] = 'X';
        return true;
    }

    public void showSeats() {
        System.out.println("Seating for " + movieTitle);
        for (int r = 0; r < seats.length; r++) {
            for (int s = 0; s < seats[r].length; s++) {
                System.out.print(seats[r][s] + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        MovieTheater theater = new MovieTheater("Dune", 3, 5);
        theater.bookSeat(0, 2);
        theater.bookSeat(0, 2);
        theater.showSeats();
        System.out.println("Ticket price: $" + theater.ticketPrice);
    }
}
