package sdams.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Payment {
    private final String id;
    private final Booking booking;
    private final BigDecimal amount;
    private final String paymentMethod;
    private final LocalDate paymentDate;
    private final String status;

    public Payment(String id, Booking booking, BigDecimal amount, String paymentMethod, LocalDate paymentDate, String status) {
        if (amount.signum() < 0) throw new IllegalArgumentException("Payment amount cannot be negative");
        this.id = id; this.booking = booking; this.amount = amount; this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate; this.status = status;
    }
    public String getId() { return id; }
    public Booking getBooking() { return booking; }
    public BigDecimal getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getStatus() { return status; }
}
