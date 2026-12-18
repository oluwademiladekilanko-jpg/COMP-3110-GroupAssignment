import java.util.HashMap;
import java.util.Scanner;

public class Library {

    private String bookName;
    private String user;
    private String bookGenre;
    private int bookNumber;

    // key = user's name, value = their books separated by commas
    private HashMap<String, String> userBooks;
    private Scanner input;

    public Library() {
        this.bookName = "";
        this.user = "";
        this.bookGenre = "";
        this.bookNumber = 0;
        this.userBooks = new HashMap<>();
        this.input = new Scanner(System.in);
    }

    public void submitBook(String bookName, String bookGenre) {
        this.bookName = bookName;
        this.bookGenre = bookGenre;
        this.bookNumber++;

        System.out.print("Enter your name: ");
        this.user = input.nextLine().trim();

        if (userBooks.containsKey(user)) {
            userBooks.put(user, userBooks.get(user) + ", " + bookName);
        } else {
            userBooks.put(user, bookName);
        }
        System.out.println("Book #" + bookNumber + " (" + bookName + ") submitted for " + user);
    }

    public void showBooks() {
        System.out.print("Enter a name to see their books: ");
        String name = input.nextLine().trim();

        if (!userBooks.containsKey(name)) {
            System.out.println("No books found for " + name);
            return;
        }
        String[] books = userBooks.get(name).split(",");
        System.out.println(name + " has " + books.length + " book(s):");
        for (String book : books) {
            System.out.println(" - " + book.trim());
        }
    }

    public String getBookName() {
        return bookName;
    }

    public String getBookGenre() {
        return bookGenre;
    }

    @Override
    public String toString() {
        return bookName + " (" + bookGenre + ")";
    }

    public static void main(String[] args) {
        Library library = new Library();
        library.submitBook("The Hobbit", "Fantasy");
        library.submitBook("Dune", "Science Fiction");
        library.showBooks();
    }
}
