public class Library {

    private String bookName;
    private int bookAge;
    private String bookGenre;

    public Library(String bookName, int bookAge, String bookGenre) {
        this.bookName = bookName;
        this.bookAge = bookAge;
        this.bookGenre = bookGenre;
    }

    public String getBookName() {
        return bookName;
    }

    public int getBookAge() {
        return bookAge;
    }

    public String getBookGenre() {
        return bookGenre;
    }

    @Override
    public String toString() {
        return bookName + " (" + bookGenre + ", " + bookAge + " years old)";
    }

    public static void main(String[] args) {
        Library book = new Library("The Hobbit", 87, "Fantasy");
        System.out.println(book);
    }
}
