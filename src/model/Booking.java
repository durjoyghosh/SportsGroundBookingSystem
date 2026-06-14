package model;

public class Booking {
    private int id;
    private int userId;
    private int groundId;
    private String bookingDate; // YYYY-MM-DD
    private String startTime;   // HH:MM
    private String endTime;     // HH:MM
    private double totalAmount;
    private Status status;

    public enum Status {
        PENDING,
        CONFIRMED,
        CANCELLED
    }

    public Booking() {}

    public Booking(int id, int userId, int groundId, String bookingDate, String startTime, String endTime, double totalAmount, Status status) {
        this.id = id;
        this.userId = userId;
        this.groundId = groundId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public Booking(int userId, int groundId, String bookingDate, String startTime, String endTime, double totalAmount, Status status) {
        this.userId = userId;
        this.groundId = groundId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getGroundId() {
        return groundId;
    }

    public void setGroundId(int groundId) {
        this.groundId = groundId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Booking ID: %d | User ID: %d | Ground ID: %d | Date: %s | Time: %s - %s | Total: $%.2f | Status: %s",
                id, userId, groundId, bookingDate, startTime, endTime, totalAmount, status);
    }
}
