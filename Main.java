package assign2;

//Main.java
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
 private static final Scanner scanner = new Scanner(System.in);
 private static final Map<String, Member> members = new LinkedHashMap<>();
 private static final Map<String, Plan> plans = new LinkedHashMap<>();

 private static final AtomicInteger personIdSeq = new AtomicInteger(1000);
 private static final AtomicInteger memberSeq = new AtomicInteger(1);
 private static final AtomicInteger planSeq = new AtomicInteger(1);
 private static final AtomicInteger invoiceSeq = new AtomicInteger(1);
 private static final AtomicInteger paymentSeq = new AtomicInteger(1);
 private static final AtomicInteger attendanceSeq = new AtomicInteger(1);

 public static void main(String[] args) {
     seedDefaultPlans();
     while (true) {
         showMenu();
         String choice = scanner.nextLine().trim();
         try {
             switch (choice) {
                 case "1": addMember(); break;
                 case "2": addPlan(); break;
                 case "3": startOrRenewSubscription(); break;
                 case "4": recordAttendance(); break;
                 case "5": generateInvoice(); break;
                 case "6": recordPayment(); break;
                 case "7": displayMembers(); break;
                 case "8": System.out.println("Exiting..."); return;
                 default: System.out.println("Invalid choice. Try again.");
             }
         } catch (Exception ex) {
             System.out.println("Error: " + ex.getMessage());
         }
         System.out.println();
     }
 }

 private static void showMenu() {
     System.out.println("=== Gym Membership & Billing System ===");
     System.out.println("1. Add Member");
     System.out.println("2. Add Plan");
     System.out.println("3. Start or Renew Subscription");
     System.out.println("4. Record Attendance");
     System.out.println("5. Generate Invoice");
     System.out.println("6. Record Payment");
     System.out.println("7. Display Members");
     System.out.println("8. Exit");
     System.out.print("Choose an option: ");
 }

 private static void seedDefaultPlans() {
     Plan monthly = new Plan("P" + planSeq.getAndIncrement(), "Monthly", 1500.0, 30, 5.0);
     Plan quarterly = new Plan("P" + planSeq.getAndIncrement(), "Quarterly", 4000.0, 90, 7.5);
     Plan yearly = new Plan("P" + planSeq.getAndIncrement(), "Yearly", 15000.0, 365, 10.0);
     plans.put(monthly.getPlanId(), monthly);
     plans.put(quarterly.getPlanId(), quarterly);
     plans.put(yearly.getPlanId(), yearly);
 }

 private static void addMember() {
     System.out.print("Enter member name: ");
     String name = scanner.nextLine().trim();
     System.out.print("Enter age: ");
     int age = readPositiveInt();
     System.out.print("Enter phone: ");
     String phone = scanner.nextLine().trim();
     String memId = "M" + memberSeq.getAndIncrement();
     int pid = personIdSeq.getAndIncrement();
     Member m = new Member(pid, memId, name, age, phone);
     members.put(memId, m);
     System.out.println("Member added: " + m);
 }

 private static void addPlan() {
     System.out.print("Enter plan name: ");
     String name = scanner.nextLine().trim();
     System.out.print("Enter price per cycle: ");
     double price = readPositiveDouble();
     System.out.print("Enter cycle days (e.g., 30): ");
     int cycleDays = readPositiveInt();
     System.out.print("Enter penalty percent for late renewal (e.g., 5 for 5%): ");
     double penalty = readNonNegativeDouble();
     String pid = "P" + planSeq.getAndIncrement();
     Plan p = new Plan(pid, name, price, cycleDays, penalty);
     plans.put(pid, p);
     System.out.println("Plan added: " + p);
 }

 private static void startOrRenewSubscription() {
     Member m = chooseMember();
     Plan p = choosePlan();
     if (m == null || p == null) return;

     System.out.print("Start subscription from (YYYY-MM-DD) or press Enter for today: ");
     String s = scanner.nextLine().trim();
     LocalDate start = s.isEmpty() ? LocalDate.now() : LocalDate.parse(s);

     // Check if renewal is late -> compute penalty when generating invoice
     Subscription newSub = new Subscription(p, start);
     // Activation/renewal updates validity dates immediately (business rule)
     m.setSubscription(newSub);
     System.out.println("Subscription started/renewed for member " + m.getMembershipId() + ": " + newSub.toShortString());
     // Note: invoices must be generated separately (business rule)
 }

 private static void recordAttendance() {
     Member m = chooseMember();
     if (m == null) return;
     if (!m.hasActiveSubscription()) {
         System.out.println("Cannot record attendance: member does not have an active subscription.");
         return;
     }
     System.out.print("Attendance date (YYYY-MM-DD) or press Enter for today: ");
     String s = scanner.nextLine().trim();
     LocalDate date = s.isEmpty() ? LocalDate.now() : LocalDate.parse(s);
     String aid = "A" + attendanceSeq.getAndIncrement();
     AttendanceRecord ar = new AttendanceRecord(aid, m.getMembershipId(), date);
     m.addAttendance(ar);
     System.out.println("Attendance recorded: " + ar);
 }

 private static void generateInvoice() {
     Member m = chooseMember();
     if (m == null) return;
     if (m.getSubscription() == null) {
         System.out.println("Member has no subscription. Generate invoice for a plan? (Y/N)");
         String c = scanner.nextLine().trim();
         if (!c.equalsIgnoreCase("Y")) return;
         Plan p = choosePlan();
         if (p == null) return;
         double penalty = 0;
         String invId = "INV" + invoiceSeq.getAndIncrement();
         Invoice inv = new Invoice(invId, m.getMembershipId(), p, p.getCycleDays(), penalty);
         m.addInvoice(inv);
         System.out.println("Invoice generated:\n" + inv);
         return;
     }

     Subscription sub = m.getSubscription();
     Plan plan = sub.getPlan();

     // compute penalty if subscription was expired before new activation date:
     // Business rule: Late renewals may include penalty fee as per plan policy.
     // Interpret: if today's date > subscription.startDate AND today's date is after subscription.endDate (i.e., subscription was expired prior to start), then penalty applies.
     double penalty = 0;
     LocalDate today = LocalDate.now();
     // If subscription start date is after previous end date (i.e., it was a renewal that had gap)
     // Hard to detect previous end if overwritten; we interpret penalty if today's date is after subscription.getStartDate() and subscription.getStartDate() > today.minusDays(1)
     // Simpler approach: ask user if renewal was late:
     System.out.print("Was this renewal late (subscription had expired before activation)? (Y/N): ");
     String late = scanner.nextLine().trim();
     if (late.equalsIgnoreCase("Y")) {
         penalty = plan.getPricePerCycle() * plan.getPenaltyPercent() / 100.0;
     }

     String invId = "INV" + invoiceSeq.getAndIncrement();
     Invoice inv = new Invoice(invId, m.getMembershipId(), plan, plan.getCycleDays(), penalty);
     m.addInvoice(inv);
     System.out.println("Invoice generated:\n" + inv);
 }

 private static void recordPayment() {
     Member m = chooseMember();
     if (m == null) return;
     // list unpaid invoices
     List<Invoice> unpaid = new ArrayList<>();
     for (Invoice inv : m.getInvoices()) if (!inv.isPaid()) unpaid.add(inv);
     if (unpaid.isEmpty()) {
         System.out.println("No unpaid invoices for this member.");
         return;
     }
     System.out.println("Unpaid invoices:");
     for (int i = 0; i < unpaid.size(); i++) {
         System.out.println((i+1) + ". " + unpaid.get(i));
     }
     System.out.print("Select invoice number to pay: ");
     int idx = readPositiveInt();
     if (idx < 1 || idx > unpaid.size()) {
         System.out.println("Invalid selection.");
         return;
     }
     Invoice inv = unpaid.get(idx - 1);
     System.out.printf("Invoice total: %.2f\n", inv.getTotal());
     System.out.print("Enter payment amount: ");
     double amt = readPositiveDouble();
     if (Math.abs(amt - inv.getTotal()) > 0.01) {
         System.out.println("Amount must equal invoice total. Payment rejected.");
         return;
     }
     System.out.print("Payment method (CASH/ONLINE/CARD): ");
     String method = scanner.nextLine().trim();
     String payId = "PAY" + paymentSeq.getAndIncrement();
     Payment p = new Payment(payId, inv.getInvoiceId(), amt, method);
     inv.markPaid(p);
     m.addPayment(p);
     System.out.println("Payment recorded: " + p);
 }

 private static void displayMembers() {
     if (members.isEmpty()) {
         System.out.println("No members.");
         return;
     }
     for (Member m : members.values()) {
         System.out.println("-------------------------------------------------");
         System.out.println(m);
         System.out.println("Attendance count: " + m.getAttendanceRecords().size());
         if (!m.getAttendanceRecords().isEmpty()) {
             System.out.println("Attendance summary (last 5):");
             List<AttendanceRecord> atts = m.getAttendanceRecords();
             int start = Math.max(0, atts.size() - 5);
             for (int i = start; i < atts.size(); i++) System.out.println("  " + atts.get(i));
         }
         if (!m.getInvoices().isEmpty()) {
             System.out.println("Invoices:");
             for (Invoice inv : m.getInvoices()) System.out.println("  " + inv);
         }
         if (!m.getPayments().isEmpty()) {
             System.out.println("Payments:");
             for (Payment pay : m.getPayments()) System.out.println("  " + pay);
         }
     }
     System.out.println("-------------------------------------------------");
 }

 private static Member chooseMember() {
     if (members.isEmpty()) {
         System.out.println("No members available. Add member first.");
         return null;
     }
     System.out.println("Members:");
     List<Member> list = new ArrayList<>(members.values());
     for (int i = 0; i < list.size(); i++) {
         System.out.println((i+1) + ". " + list.get(i).getMembershipId() + " - " + list.get(i).getName());
     }
     System.out.print("Select member number: ");
     int idx = readPositiveInt();
     if (idx < 1 || idx > list.size()) {
         System.out.println("Invalid selection.");
         return null;
     }
     return list.get(idx - 1);
 }

 private static Plan choosePlan() {
     if (plans.isEmpty()) {
         System.out.println("No plans. Add plan first.");
         return null;
     }
     System.out.println("Plans:");
     List<Plan> list = new ArrayList<>(plans.values());
     for (int i = 0; i < list.size(); i++) {
         System.out.println((i+1) + ". " + list.get(i));
     }
     System.out.print("Select plan number: ");
     int idx = readPositiveInt();
     if (idx < 1 || idx > list.size()) {
         System.out.println("Invalid selection.");
         return null;
     }
     return list.get(idx - 1);
 }

 private static int readPositiveInt() {
     while (true) {
         String s = scanner.nextLine().trim();
         try {
             int v = Integer.parseInt(s);
             if (v <= 0) throw new NumberFormatException();
             return v;
         } catch (Exception ex) {
             System.out.print("Enter a positive integer: ");
         }
     }
 }

 private static double readPositiveDouble() {
     while (true) {
         String s = scanner.nextLine().trim();
         try {
             double v = Double.parseDouble(s);
             if (v <= 0) throw new NumberFormatException();
             return v;
         } catch (Exception ex) {
             System.out.print("Enter a positive number: ");
         }
     }
 }

 private static double readNonNegativeDouble() {
     while (true) {
         String s = scanner.nextLine().trim();
         try {
             double v = Double.parseDouble(s);
             if (v < 0) throw new NumberFormatException();
             return v;
         } catch (Exception ex) {
             System.out.print("Enter a non-negative number: ");
         }
     }
 }
}

