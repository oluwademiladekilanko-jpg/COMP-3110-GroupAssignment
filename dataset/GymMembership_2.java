import java.util.HashMap;

public class GymMembership {

    private String memberName;
    private String plan;
    private String status;
    private int guestPasses;
    // day of the week -> number of visits on that day
    private HashMap<String, Integer> visitsByDay;

    public GymMembership(String memberName, String plan) {
        this.memberName = memberName;
        this.plan = plan.toLowerCase();
        this.status = "active";
        this.guestPasses = this.plan.equals("premium") ? 4 : 0;
        this.visitsByDay = new HashMap<>();
    }

    public void checkIn(String day) {
        if (!status.equals("active")) {
            System.out.println(memberName + "'s membership is " + status);
            return;
        }
        visitsByDay.put(day, visitsByDay.getOrDefault(day, 0) + 1);
        System.out.println(memberName + " checked in on " + day + ". Visit #" + getTotalVisits());
    }

    public boolean useGuestPass(String guestName) {
        if (guestPasses == 0) {
            return false;
        }
        guestPasses--;
        System.out.println(guestName + " entered as " + memberName + "'s guest");
        return true;
    }

    public int getTotalVisits() {
        int total = 0;
        for (int count : visitsByDay.values()) {
            total += count;
        }
        return total;
    }

    public double getMonthlyFee() {
        switch (plan) {
            case "basic":
                return 29.99;
            case "premium":
                return 49.99;
            case "student":
                return 19.99;
            default:
                return 0;
        }
    }

    public void freeze() {
        status = "frozen";
    }

    public static void main(String[] args) {
        GymMembership member = new GymMembership("Chris", "Premium");
        member.checkIn("Mon");
        member.checkIn("Wed");
        member.useGuestPass("Taylor");
        System.out.println("Monthly fee: $" + member.getMonthlyFee());
        member.freeze();
        member.checkIn("Fri");
    }
}
