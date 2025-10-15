package assign2;

//Plan.java
public class Plan {
 private final String planId;
 private String name;
 private double pricePerCycle;
 private int cycleDays; // e.g., 30 for monthly, 365 for yearly
 private double penaltyPercent; // e.g. 10.0 for 10%

 public Plan(String planId, String name, double pricePerCycle, int cycleDays, double penaltyPercent) {
     if (planId == null || planId.trim().isEmpty()) throw new IllegalArgumentException("PlanId required.");
     if (pricePerCycle < 0) throw new IllegalArgumentException("Price >= 0");
     if (cycleDays <= 0) throw new IllegalArgumentException("Cycle days > 0");
     this.planId = planId;
     this.name = name;
     this.pricePerCycle = pricePerCycle;
     this.cycleDays = cycleDays;
     this.penaltyPercent = Math.max(0, penaltyPercent);
 }

 public String getPlanId() { return planId; }
 public String getName() { return name; }
 public double getPricePerCycle() { return pricePerCycle; }
 public int getCycleDays() { return cycleDays; }
 public double getPenaltyPercent() { return penaltyPercent; }

 @Override
 public String toString() {
     return String.format("Plan[%s] %s Price:%.2f CycleDays:%d Penalty:%.2f%%", planId, name, pricePerCycle, cycleDays, penaltyPercent);
 }
}

