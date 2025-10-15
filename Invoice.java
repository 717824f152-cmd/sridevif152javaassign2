package assign2;

//Invoice.java
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Invoice {
 private final String invoiceId;
 private final String memberId;
 private final Plan plan;
 private final int cycleDays;
 private final double subtotal;
 private final double taxes;
 private final double penalty;
 private final double total;
 private final LocalDate createdOn;
 private boolean paid;
 private Payment payment; // optional

 public static final double TAX_RATE = 0.18; // 18% tax

 public Invoice(String invoiceId, String memberId, Plan plan, int cycleDays, double penalty) {
     this.invoiceId = invoiceId;
     this.memberId = memberId;
     this.plan = plan;
     this.cycleDays = cycleDays;
     this.subtotal = plan.getPricePerCycle();
     this.penalty = Math.max(0, penalty);
     this.taxes = subtotal * TAX_RATE;
     this.total = subtotal + taxes + this.penalty;
     this.createdOn = LocalDate.now();
     this.paid = false;
 }

 public String getInvoiceId() { return invoiceId; }
 public String getMemberId() { return memberId; }
 public double getSubtotal() { return subtotal; }
 public double getTaxes() { return taxes; }
 public double getPenalty() { return penalty; }
 public double getTotal() { return total; }
 public boolean isPaid() { return paid; }
 public void markPaid(Payment p) {
     this.paid = true;
     this.payment = p;
 }
 public Payment getPayment() { return payment; }

 @Override
 public String toString() {
     DateTimeFormatter f = DateTimeFormatter.ISO_DATE;
     return String.format(
         "Invoice[%s] Member:%s Plan:%s CycleDays:%d Created:%s\n Subtotal: %.2f Taxes: %.2f Penalty: %.2f => TOTAL: %.2f\n Status: %s",
         invoiceId, memberId, plan.getName(), cycleDays, createdOn.format(f), subtotal, taxes, penalty, total, (paid ? "PAID" : "UNPAID")
     );
 }
}

