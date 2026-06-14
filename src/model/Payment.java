package model;

public class Payment {
    private int id;
    private int bookingId;
    private double amount;
    private String paymentDate; // YYYY-MM-DD HH:MM:SS
    private String paymentMethod; // Card, UPI, Cash, etc.
    private Status status;

    public enum Status {
        SUCCESS,
        FAILED
    }

    public Payment() {}

    public Payment(int id, int bookingId, double amount, String paymentDate, String paymentMethod, Status status) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public Payment(int bookingId, double amount, String paymentDate, String paymentMethod, Status status) {
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Payment ID: %d | Booking ID: %d | Amount: $%.2f | Date: %s | Method: %s | Status: %s",
                id, bookingId, amount, paymentDate, paymentMethod, status);
    }
}
