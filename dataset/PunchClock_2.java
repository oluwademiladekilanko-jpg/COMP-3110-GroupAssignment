import java.util.HashMap;

public class PunchClock {

    private static final int OVERTIME_LIMIT = 40;

    // employee number -> worker name
    private HashMap<Integer, String> workers;
    // employee number -> finished shifts, appended as "start-end,start-end"
    private HashMap<Integer, String> shifts;
    // employee number -> hour they punched in (only while on shift)
    private HashMap<Integer, Integer> openShifts;
    private double hourlyWage;

    public PunchClock(double hourlyWage) {
        this.hourlyWage = hourlyWage;
        workers = new HashMap<>();
        shifts = new HashMap<>();
        openShifts = new HashMap<>();
    }

    public void addWorker(int employeeNumber, String workerName) {
        workers.put(employeeNumber, workerName);
        shifts.put(employeeNumber, "");
    }

    public void punchIn(int employeeNumber, int hour) {
        openShifts.put(employeeNumber, hour);
        System.out.println(workers.get(employeeNumber) + " punched in at " + hour + ":00");
    }

    public void punchOut(int employeeNumber, int hour) {
        if (!openShifts.containsKey(employeeNumber)) {
            System.out.println("Error: " + workers.get(employeeNumber) + " never punched in");
            return;
        }
        int start = openShifts.remove(employeeNumber);
        String shift = start + "-" + hour;
        String old = shifts.get(employeeNumber);
        shifts.put(employeeNumber, old.isEmpty() ? shift : old + "," + shift);
        System.out.println(workers.get(employeeNumber) + " punched out at " + hour + ":00");
    }

    public int getTotalHours(int employeeNumber) {
        int total = 0;
        for (String shift : shifts.get(employeeNumber).split(",")) {
            String[] times = shift.split("-");
            total += Integer.parseInt(times[1]) - Integer.parseInt(times[0]);
        }
        return total;
    }

    public double getPay(int employeeNumber) {
        int hours = getTotalHours(employeeNumber);
        if (hours <= OVERTIME_LIMIT) {
            return hours * hourlyWage;
        }
        int overtime = hours - OVERTIME_LIMIT;
        return OVERTIME_LIMIT * hourlyWage + overtime * hourlyWage * 1.5;
    }

    public void printTimesheet(int employeeNumber) {
        System.out.println("Timesheet for " + workers.get(employeeNumber) + " (#" + employeeNumber + ")");
        String[] allShifts = shifts.get(employeeNumber).split(",");
        for (int i = 0; i < allShifts.length; i++) {
            System.out.println("Shift " + (i + 1) + ": " + allShifts[i]);
        }
        System.out.println("Total hours: " + getTotalHours(employeeNumber));
        System.out.println("Pay: $" + getPay(employeeNumber));
    }

    public static void main(String[] args) {
        PunchClock clock = new PunchClock(16.50);
        clock.addWorker(1042, "Sam");
        clock.addWorker(1043, "Priya");
        clock.punchIn(1042, 9);
        clock.punchOut(1042, 17);
        clock.punchIn(1042, 10);
        clock.punchOut(1042, 14);
        clock.punchOut(1043, 12);
        clock.printTimesheet(1042);
    }
}
