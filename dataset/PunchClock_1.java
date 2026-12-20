import java.util.ArrayList;

public class PunchClock {

    private String workerName;
    private int employeeNumber;
    private ArrayList<Integer> punchInTimes;
    private ArrayList<Integer> punchOutTimes;
    private double hourlyWage;

    public PunchClock(String workerName, int employeeNumber, double hourlyWage) {
        this.workerName = workerName;
        this.employeeNumber = employeeNumber;
        this.hourlyWage = hourlyWage;
        punchInTimes = new ArrayList<>();
        punchOutTimes = new ArrayList<>();
    }

    public void punchIn(int hour) {
        punchInTimes.add(hour);
        System.out.println(workerName + " punched in at " + hour + ":00");
    }

    public void punchOut(int hour) {
        punchOutTimes.add(hour);
        System.out.println(workerName + " punched out at " + hour + ":00");
    }

    public int getTotalHours() {
        int total = 0;
        for (int i = 0; i < punchOutTimes.size(); i++) {
            total += punchOutTimes.get(i) - punchInTimes.get(i);
        }
        return total;
    }

    public double getPay() {
        return getTotalHours() * hourlyWage;
    }

    public void printTimesheet() {
        System.out.println("Timesheet for " + workerName + " (#" + employeeNumber + ")");
        for (int i = 0; i < punchOutTimes.size(); i++) {
            System.out.println("Shift " + (i + 1) + ": " + punchInTimes.get(i) + " to " + punchOutTimes.get(i));
        }
        System.out.println("Total hours: " + getTotalHours());
        System.out.println("Pay: $" + getPay());
    }

    public static void main(String[] args) {
        PunchClock clock = new PunchClock("Sam", 1042, 16.50);
        clock.punchIn(9);
        clock.punchOut(17);
        clock.punchIn(10);
        clock.punchOut(14);
        clock.printTimesheet();
    }
}
