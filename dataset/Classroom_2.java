import java.util.HashMap;
import java.util.Scanner;

public class Classroom {

    // shared by every Classroom object
    private static int[] classroomID = new int[100];
    private static HashMap<Integer, String> classID = new HashMap<>();
    private static int idNum = 0;
    // genre code like "COMP" -> class numbers in that genre, separated by commas
    private static HashMap<String, String> genreClasses = new HashMap<>();

    private String[] genres = {"Math", "Social Studies", "Sciences", "Literature"};
    private String genre;
    private int slot;

    public Classroom() {
        slot = idNum;
        idNum++;
    }

    // reads an ID like "COMP-2057": COMP is the genre, 2057 is the ID
    public void classData(Scanner input) {
        System.out.print("Enter class ID (e.g. COMP-2057): ");
        String[] parts = input.nextLine().trim().split("-");
        genre = parts[0];
        classroomID[slot] = Integer.parseInt(parts[1]);
        classID.put(classroomID[slot], "");
        System.out.println("Stored " + genre + " " + classroomID[slot] + " in slot " + slot);
    }

    // defines a whole classroom at once, e.g. defineClassroom("COMP-2140", "David_Connery,Jacob_Winslow")
    public void defineClassroom(String fullId, String students) {
        String[] parts = fullId.trim().split("-");
        String genreCode = parts[0].toUpperCase();
        int number = Integer.parseInt(parts[1]);

        String numbers = genreClasses.getOrDefault(genreCode, "");
        if (numbers.isEmpty()) {
            genreClasses.put(genreCode, String.valueOf(number));
        } else if (!("," + numbers + ",").contains("," + number + ",")) {
            genreClasses.put(genreCode, numbers + "," + number);
        }

        String members = classID.getOrDefault(number, "");
        classID.put(number, members.isEmpty() ? students : members + "," + students);
    }

    public static String getClassesInGenre(String genreCode) {
        return genreClasses.getOrDefault(genreCode.toUpperCase(), "none");
    }

    public static String getMembersOf(int classNumber) {
        return classID.getOrDefault(classNumber, "none");
    }

    public void addMember(String name) {
        int id = classroomID[slot];
        if (classID.get(id).isEmpty()) {
            classID.put(id, name);
        } else {
            classID.put(id, classID.get(id) + "," + name);
        }
    }

    public String getMembers() {
        return classID.get(classroomID[slot]);
    }

    public String getGenre() {
        return genre;
    }

    public void printGenres() {
        for (String g : genres) {
            System.out.println(g);
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Classroom comp = new Classroom();
        comp.classData(input);
        comp.addMember("Alice");
        comp.addMember("Bob");
        System.out.println(comp.getGenre() + ": " + comp.getMembers());
        comp.printGenres();

        comp.defineClassroom("COMP-2140", "David_Connery,Jacob_Winslow");
        comp.defineClassroom("COMP-2540", "Ava_Reid");
        comp.defineClassroom("ECON-2000", "Liam_Park,Noor_Haddad");
        comp.defineClassroom("COMP-2140", "Mia_Chen");
        System.out.println("COMP classes: " + getClassesInGenre("COMP"));
        System.out.println("ECON classes: " + getClassesInGenre("ECON"));
        System.out.println("COMP-2140 students: " + getMembersOf(2140));
    }
}
