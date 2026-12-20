import java.util.HashMap;

public class Classroom {

    private int[] classroomID;
    private HashMap<Integer, String> classID;
    private String[] genres;
    private int idNum;

    public Classroom(int size) {
        classroomID = new int[size];
        classID = new HashMap<>();
        genres = new String[] {"Math", "Social Studies", "Sciences", "Literature"};
        idNum = 0;
    }

    public void addClassroom(int id, String members) {
        classroomID[idNum] = id;
        classID.put(classroomID[idNum], members);
        idNum++;
    }

    public void addMember(int id, String name) {
        if (classID.containsKey(id)) {
            classID.put(id, classID.get(id) + "," + name);
        } else {
            classID.put(id, name);
        }
    }

    public String getMembers(int id) {
        return classID.get(id);
    }

    public void printGenres() {
        for (int i = 0; i < genres.length; i++) {
            System.out.println(genres[i]);
        }
    }

    public static void main(String[] args) {
        Classroom school = new Classroom(10);
        school.addClassroom(2057, "Alice");
        school.addMember(2057, "Bob");
        System.out.println(school.getMembers(2057));
        school.printGenres();
    }
}
