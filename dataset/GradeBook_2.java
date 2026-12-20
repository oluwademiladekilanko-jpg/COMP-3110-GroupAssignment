import java.util.HashMap;

public class GradeBook {

    private String courseName;
    // student name -> all of their grades, separated by commas
    private HashMap<String, String> grades;

    public GradeBook(String courseName) {
        this.courseName = courseName;
        grades = new HashMap<>();
    }

    public static String getLetter(double grade) {
        if (grade >= 90) {
            return "A+";
        } else if (grade >= 80) {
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

    public void addGrade(String student, int grade) {
        String current = grades.getOrDefault(student, "");
        grades.put(student, current.isEmpty() ? String.valueOf(grade) : current + "," + grade);
    }

    public double getStudentAverage(String student) {
        String[] marks = grades.get(student).split(",");
        int sum = 0;
        for (String mark : marks) {
            sum += Integer.parseInt(mark);
        }
        return (double) sum / marks.length;
    }

    public double getAverage() {
        double total = 0;
        for (String student : grades.keySet()) {
            total += getStudentAverage(student);
        }
        return total / grades.size();
    }

    public void printReport() {
        System.out.println("Report for " + courseName);
        for (String student : grades.keySet()) {
            double average = getStudentAverage(student);
            System.out.printf("%s: %s -> %.1f (%s)%n",
                    student, grades.get(student), average, getLetter(average));
        }
        System.out.printf("Class average: %.1f%n", getAverage());
    }

    public static void main(String[] args) {
        GradeBook book = new GradeBook("COMP-3110");
        book.addGrade("Dana", 85);
        book.addGrade("Dana", 92);
        book.addGrade("Eli", 62);
        book.addGrade("Fatima", 74);
        book.printReport();
    }
}
