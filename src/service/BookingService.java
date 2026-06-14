package service;

import dao.BookingDAO;
import dao.GroundDAO;
import dao.PaymentDAO;
import model.Booking;
import model.Ground;
import model.Payment;
import util.DateTimeUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO;
    private final GroundDAO groundDAO;
    private final PaymentDAO paymentDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.groundDAO = new GroundDAO();
        this.paymentDAO = new PaymentDAO();
    }

    // Constructor for testing with dependency injection
    public BookingService(BookingDAO bookingDAO, GroundDAO groundDAO, PaymentDAO paymentDAO) {
        this.bookingDAO = bookingDAO;
        this.groundDAO = groundDAO;
        this.paymentDAO = paymentDAO;
    }

    /**
     * Checks if a specific time slot is available for booking a ground.
     */
    public boolean isSlotAvailable(int groundId, String bookingDate, String startTime, String endTime) {
        LocalTime start = DateTimeUtil.parseTime(startTime);
        LocalTime end = DateTimeUtil.parseTime(endTime);
        if (start == null || end == null || !start.isBefore(end)) {
            return false;
        }

        List<Booking> bookings = bookingDAO.getBookingsByGroundAndDate(groundId, bookingDate);
        for (Booking existing : bookings) {
            LocalTime existingStart = DateTimeUtil.parseTime(existing.getStartTime());
            LocalTime existingEnd = DateTimeUtil.parseTime(existing.getEndTime());
            if (DateTimeUtil.doSlotsOverlap(start, end, existingStart, existingEnd)) {
                return false; // Overlap detected
            }
        }
        return true;
    }

    /**
     * Handles creating a new booking.
     */
    public String createBooking(int userId, int groundId, String bookingDate, String startTime, String endTime) {
        Ground ground = groundDAO.getGroundById(groundId);
        if (ground == null) {
            return "Error: Ground not found.";
        }
        if (!ground.isAvailable()) {
            return "Error: Ground is currently under maintenance or unavailable.";
        }

        LocalDate date = DateTimeUtil.parseDate(bookingDate);
        if (date == null) {
            return "Error: Invalid date format. Please use YYYY-MM-DD.";
        }
        if (!DateTimeUtil.isFutureOrToday(date)) {
            return "Error: Cannot book grounds for past dates.";
        }

        LocalTime start = DateTimeUtil.parseTime(startTime);
        LocalTime end = DateTimeUtil.parseTime(endTime);
        if (start == null || end == null) {
            return "Error: Invalid time format. Please use HH:MM (24-hour).";
        }
        if (!DateTimeUtil.isTimeSlotValid(start, end)) {
            return "Error: Start time must be before end time.";
        }

        if (!isSlotAvailable(groundId, bookingDate, startTime, endTime)) {
            return "Error: The selected ground is already booked during this time slot.";
        }

        double hours = DateTimeUtil.calculateHours(start, end);
        double totalAmount = hours * ground.getPricePerHour();

        Booking booking = new Booking(userId, groundId, bookingDate, startTime, endTime, totalAmount, Booking.Status.PENDING);
        boolean saved = bookingDAO.saveBooking(booking);

        if (saved) {
            return "Success: Booking created successfully. Booking ID: " + booking.getId() + ". Total: $" + String.format("%.2f", totalAmount) + ". Please complete payment to confirm.";
        } else {
            return "Error: Internal error. Could not save booking.";
        }
    }

    /**
     * Handles payment processing for a booking.
     */
    public String processPayment(int bookingId, String paymentMethod) {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            return "Error: Booking not found.";
        }
        if (booking.getStatus() != Booking.Status.PENDING) {
            return "Error: Payment can only be made for PENDING bookings. Current status: " + booking.getStatus();
        }

        // Create Payment record
        String timestamp = DateTimeUtil.getCurrentTimestamp();
        Payment payment = new Payment(bookingId, booking.getTotalAmount(), timestamp, paymentMethod, Payment.Status.SUCCESS);

        boolean paymentSaved = paymentDAO.savePayment(payment);
        if (paymentSaved) {
            // Confirm the booking
            boolean statusUpdated = bookingDAO.updateBookingStatus(bookingId, Booking.Status.CONFIRMED);
            if (statusUpdated) {
                return "Success: Payment processed successfully. Booking #" + bookingId + " is now CONFIRMED.";
            } else {
                return "Warning: Payment logged, but failed to update booking status.";
            }
        } else {
            return "Error: Failed to record payment.";
        }
    }

    /**
     * Cancels an existing booking.
     */
    public String cancelBooking(int bookingId, int userId, boolean isAdmin) {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            return "Error: Booking not found.";
        }

        // A customer can only cancel their own booking, admins can cancel any booking.
        if (!isAdmin && booking.getUserId() != userId) {
            return "Error: Unauthorized action. You can only cancel your own bookings.";
        }

        if (booking.getStatus() == Booking.Status.CANCELLED) {
            return "Error: Booking is already cancelled.";
        }

        boolean updated = bookingDAO.updateBookingStatus(bookingId, Booking.Status.CANCELLED);
        if (updated) {
            // If it was confirmed, we mock a refund
            Payment payment = paymentDAO.getPaymentByBookingId(bookingId);
            if (payment != null && payment.getStatus() == Payment.Status.SUCCESS) {
                return "Success: Booking #" + bookingId + " cancelled. Refund of $" + String.format("%.2f", booking.getTotalAmount()) + " initiated.";
            }
            return "Success: Booking #" + bookingId + " cancelled successfully.";
        } else {
            return "Error: Failed to cancel booking.";
        }
    }
}
