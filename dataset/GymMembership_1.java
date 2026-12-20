public class GymMembership {

    private String memberName;
    private String plan;
    private int visits;
    private boolean active;

    public GymMembership(String memberName, String plan) {
        this.memberName = memberName;
        this.plan = plan;
        this.visits = 0;
        this.active = true;
    }

    public double getMonthlyFee() {
        if (plan.equals("basic")) {
            return 29.99;
        } else if (plan.equals("premium")) {
            return 49.99;
        } else {
            return 0;
        }
    }

    public void checkIn() {
        if (active) {
            visits++;
            System.out.println(memberName + " checked in. Visit #" + visits);
        } else {
            System.out.println(memberName + "'s membership is cancelled");
        }
    }

    public void cancel() {
        active = false;
    }

    public static void main(String[] args) {
        GymMembership member = new GymMembership("Chris", "premium");
        member.checkIn();
        member.checkIn();
        System.out.println("Monthly fee: $" + member.getMonthlyFee());
        member.cancel();
        member.checkIn();
    }
}
