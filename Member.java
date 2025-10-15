package assign2;

//Member.java
import java.util.*;

public class Member extends Person {
 private final String membershipId;
 private Subscription subscription; // aggregation
 private final List<AttendanceRecord> attendanceRecords = new ArrayList<>();
 private final List<Invoice> invoices = new ArrayList<>();
 private final List<Payment> payments = new ArrayList<>();

 public Member(int id, String membershipId, String name, int age, String phone) {
     super(id, name, age, phone);
     if (membershipId == null || membershipId.trim().isEmpty()) throw new IllegalArgumentException("membershipId required.");
     this.membershipId = membershipId.trim();
 }

 public String getMembershipId() 
 { return membershipId; }

 public Subscription getSubscription()
 {
	 return subscription;
	 }
 public void setSubscription(Subscription subscription) {
     this.subscription = subscription;
 }

 public List<AttendanceRecord> getAttendanceRecords() { return Collections.unmodifiableList(attendanceRecords); }
 public void addAttendance(AttendanceRecord a) { attendanceRecords.add(a); }

 public List<Invoice> getInvoices() { return Collections.unmodifiableList(invoices); }
 public void addInvoice(Invoice inv) { invoices.add(inv); }

 public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
 public void addPayment(Payment p) { payments.add(p); }

 public boolean hasActiveSubscription() {
     if (subscription == null) return false;
     return subscription.isActive();
 }

 @Override
 public String toString() {
     String sub = (subscription == null) ? "No subscription" : subscription.toShortString();
     return String.format("Member[%s] %s | %s", membershipId, super.toString(), sub);
 }
}
