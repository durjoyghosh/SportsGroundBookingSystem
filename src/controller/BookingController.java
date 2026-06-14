package controller;

import dao.BookingDAO;
import dao.GroundDAO;
import service.BookingService;
import model.Booking;
import model.Ground;

import java.util.List;
import java.util.Scanner;

public class BookingController {
    private final BookingService bookingService;
    private final BookingDAO bookingDAO;
    private final GroundDAO groundDAO;

    public BookingController() {
        this.bookingService = new BookingService();
        this.bookingDAO = new BookingDAO();
        this.groundDAO = new GroundDAO();
    }

    // Constructor for testing with dependency injection
    public BookingController(BookingService bookingService, BookingDAO bookingDAO, GroundDAO groundDAO) {
        this.bookingService = bookingService;
        this.bookingDAO = bookingDAO;
        this.groundDAO = groundDAO;
    }

    /**
     * Customer flow to book a ground.
     */
    public void bookGround(Scanner scanner, int userId) {
        System.out.println("\n--- Book a Sports Ground ---");
        
        // Show available grounds first
        List<Ground> grounds = groundDAO.getAvailableGrounds();
        if (grounds.isEmpty()) {
            System.out.println("No available sports grounds to book.");
            return;
        }
        for (Ground g : grounds) {
            System.out.println(g);
        }

        System.out.print("\nEnter the ID of the ground you want to book: ");
        String idInput = scanner.nextLine().trim();
        int groundId;
        try {
            groundId = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ground ID. Aborting.");
            return;
        }

        System.out.print("Enter booking date (YYYY-MM-DD): ");
        String bookingDate = scanner.nextLine().trim();

        System.out.print("Enter start time (HH:MM in 24h, e.g. 14:00): ");
        String startTime = scanner.nextLine().trim();

        System.out.print("Enter end time (HH:MM in 24h, e.g. 16:00): ");
        String endTime = scanner.nextLine().trim();

        String result = bookingService.createBooking(userId, groundId, bookingDate, startTime, endTime);
        System.out.println(result);
    }

    /**
     * Customer flow to view their own booking history.
     */
    public void viewMyBookings(int userId) {
        System.out.println("\n--- My Bookings ---");
        List<Booking> bookings = bookingDAO.getBookingsByUserId(userId);
        if (bookings.isEmpty()) {
            System.out.println("You have not booked any grounds yet.");
        } else {
            for (Booking b : bookings) {
                String groundName = getGroundName(b.getGroundId());
                System.out.println(b + " | Ground: " + groundName);
            }
        }
    }

    /**
     * Admin flow to view all bookings in the system.
     */
    public void viewAllBookings() {
        System.out.println("\n--- All System Bookings ---");
        List<Booking> bookings = bookingDAO.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found in the system.");
        } else {
            for (Booking b : bookings) {
                String groundName = getGroundName(b.getGroundId());
                System.out.println(b + " | Ground: " + groundName);
            }
        }
    }

    /**
     * Customer flow to pay for a PENDING booking.
     */
    public void payForBooking(Scanner scanner, int userId) {
        System.out.println("\n--- Pay for Booking ---");
        // Print user's pending bookings
        List<Booking> bookings = bookingDAO.getBookingsByUserId(userId);
        boolean hasPending = false;
        for (Booking b : bookings) {
            if (b.getStatus() == Booking.Status.PENDING) {
                String groundName = getGroundName(b.getGroundId());
                System.out.println(b + " | Ground: " + groundName);
                hasPending = true;
            }
        }

        if (!hasPending) {
            System.out.println("You have no PENDING bookings awaiting payment.");
            return;
        }

        System.out.print("\nEnter the Booking ID to pay for: ");
        String idInput = scanner.nextLine().trim();
        int bookingId;
        try {
            bookingId = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Booking ID.");
            return;
        }

        // Validate booking belongs to user
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null || booking.getUserId() != userId) {
            System.out.println("Error: Booking not found or unauthorized.");
            return;
        }

        if (booking.getStatus() != Booking.Status.PENDING) {
            System.out.println("This booking is already " + booking.getStatus() + ". No payment required.");
            return;
        }

        System.out.print("Select Payment Method (e.g. Card, UPI, Cash): ");
        String method = scanner.nextLine().trim();
        if (method.isEmpty()) {
            method = "Card";
        }

        String result = bookingService.processPayment(bookingId, method);
        System.out.println(result);
    }

    /**
     * Flow to cancel a booking (supports both customer and admin cancellation).
     */
    public void cancelBooking(Scanner scanner, int userId, boolean isAdmin) {
        System.out.println("\n--- Cancel Booking ---");
        
        if (isAdmin) {
            viewAllBookings();
        } else {
            viewMyBookings(userId);
        }

        System.out.print("\nEnter the Booking ID you wish to cancel: ");
        String idInput = scanner.nextLine().trim();
        int bookingId;
        try {
            bookingId = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Booking ID.");
            return;
        }

        String result = bookingService.cancelBooking(bookingId, userId, isAdmin);
        System.out.println(result);
    }

    private String getGroundName(int groundId) {
        Ground g = groundDAO.getGroundById(groundId);
        return g != null ? g.getName() : "Unknown Ground";
    }
}
