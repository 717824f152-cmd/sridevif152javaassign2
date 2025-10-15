package assign2;

//Payment.java
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Payment {
 private final String paymentId;
 private final String invoiceId;
 private final double amount;
 private final String method;
 private final LocalDate paidOn;

 public Payment(String paymentId, String invoiceId, double amount, String method) {
     if (amount < 0) throw new IllegalArgumentException("Amount >= 0");
     this.paymentId = paymentId;
     this.invoiceId = invoiceId;
     this.amount = amount;
     this.method = (method == null || method.trim().isEmpty()) ? "CASH" : method.trim();
     this.paidOn = LocalDate.now();
 }

 public String getPaymentId() { return paymentId; }
 public String getInvoiceId() { return invoiceId; }
 public double getAmount() { return amount; }
 public String getMethod() { return method; }
 public LocalDate getPaidOn() { return paidOn; }

 @Override
 public String toString() {
     DateTimeFormatter f = DateTimeFormatter.ISO_DATE;
     return String.format("Payment[%s] Invoice:%s Amount:%.2f Method:%s Date:%s", paymentId, invoiceId, amount, method, paidOn.format(f));
 }
}

