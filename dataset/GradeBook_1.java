public class GradeBook {

    private String courseName;
    private String[] students;
    private int[] grades;
    private int count;

    public GradeBook(String courseName, int maxStudents) {
        this.courseName = courseName;
        students = new String[maxStudents];
        grades = new int[maxStudents];
        count = 0;
    }

    public void addGrade(String student, int grade) {
        students[count] = student;
        grades[count] = grade;
        count++;
    }

    public double getAverage() {
        int sum = 0;
        for (int i = 0; i < count; i++) {
            sum += grades[i];
        }
        return (double) sum / count;
    }

    public String getLetter(int grade) {
        if (grade >= 80) {
            return "A";
        } else if (grade >= 70) {
            return "B";
        } else if (grade >= 60) {
            return "C";
        } else if (grade >= 50) {
            return "D";
        }
        return "F";
    }

    public void printReport() {
        System.out.println("Report for " + courseName);
        for (int i = 0; i < count; i++) {
            System.out.println(students[i] + ": " + grades[i] + " (" + getLetter(grades[i]) + ")");
        }
        System.out.println("Class average: " + getAverage());
    }

    public static void main(String[] args) {
        GradeBook book = new GradeBook("COMP-3110", 30);
        book.addGrade("Dana", 85);
        book.addGrade("Eli", 62);
        book.addGrade("Fatima", 74);
        book.printReport();
    }
}
