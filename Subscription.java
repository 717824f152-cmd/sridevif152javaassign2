package assign2;


//Subscription.java
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Subscription {
 private final Plan plan;
 private LocalDate startDate;
 private LocalDate endDate;
 private boolean active;

 public Subscription(Plan plan, LocalDate startDate) {
     this.plan = plan;
     activateFrom(startDate);
 }

 public Plan getPlan() { return plan; }
 public LocalDate getStartDate() { return startDate; }
 public LocalDate getEndDate() { return endDate; }
 public boolean isActive() { 
     if (!active) return false;
     LocalDate now = LocalDate.now();
     return (now.isEqual(startDate) || now.isAfter(startDate)) && (now.isBefore(endDate) || now.isEqual(endDate));
 }

 // Activation / renewal updates validity dates immediately (business rule)
 public void activateFrom(LocalDate fromDate) {
     this.startDate = fromDate;
     this.endDate = fromDate.plusDays(plan.getCycleDays() - 1);
     this.active = true;
 }

 public void renew() {
     // Extend from current end +1
     LocalDate newStart = endDate.plusDays(1);
     activateFrom(newStart);
 }

 public String toShortString() {
     DateTimeFormatter f = DateTimeFormatter.ISO_DATE;
     return String.format("Subscription(%s) %s -> %s Active:%s", plan.getName(), startDate.format(f), endDate.format(f), active);
 }

 @Override
 public String toString() {
     return toShortString();
 }
}
