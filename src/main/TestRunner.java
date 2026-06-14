package main;

import dao.BookingDAO;
import dao.GroundDAO;
import dao.PaymentDAO;
import dao.UserDAO;
import model.Booking;
import model.Ground;
import model.Payment;
import model.User;
import service.BookingService;
import service.RevenueService;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

public class TestRunner {
    private static int testsRun = 0;
    private static int testsPassed = 0;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("     Sports Ground Booking System Test Suite      ");
        System.out.println("==================================================");

        try {
            clearDatabase();

            testUserRegistrationAndLogin();
            testGroundCRUD();
            testBookingCreationAndOverlaps();
            testPaymentsAndRevenue();

            System.out.println("==================================================");
            System.out.println(String.format("Suite complete. Results: %d/%d tests passed.", testsPassed, testsRun));
            System.out.println("==================================================");

            if (testsPassed != testsRun) {
                System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("Unexpected failure during test run: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            DBConnection.closeConnection();
        }
    }

    private static void clearDatabase() throws Exception {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM payments");
            stmt.execute("DELETE FROM bookings");
            stmt.execute("DELETE FROM grounds");
            stmt.execute("DELETE FROM users");
            System.out.println("Database tables cleared successfully.");
        }
    }

    private static void assertEqual(Object actual, Object expected, String message) {
        testsRun++;
        if (expected == null && actual == null) {
            testsPassed++;
            System.out.println("[PASS] " + message);
        } else if (expected != null && expected.equals(actual)) {
            testsPassed++;
            System.out.println("[PASS] " + message);
        } else {
            System.err.println(String.format("[FAIL] %s. Expected: '%s', Got: '%s'", message, expected, actual));
        }
    }

    private static void assertNotNull(Object obj, String message) {
        testsRun++;
        if (obj != null) {
            testsPassed++;
            System.out.println("[PASS] " + message);
        } else {
            System.err.println("[FAIL] " + message + ". Got null.");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        testsRun++;
        if (condition) {
            testsPassed++;
            System.out.println("[PASS] " + message);
        } else {
            System.err.println("[FAIL] " + message);
        }
    }

    private static void testUserRegistrationAndLogin() {
        System.out.println("\n--- Testing User DAO ---");
        UserDAO userDAO = new UserDAO();

        // 1. Register customer
        User user1 = new User("john_doe", "pass123", "john@example.com", User.Role.CUSTOMER);
        boolean reg1 = userDAO.registerUser(user1);
        assertTrue(reg1, "Register customer 'john_doe'");

        // 2. Register duplicate username
        User user2 = new User("john_doe", "otherpass", "john2@example.com", User.Role.CUSTOMER);
        boolean reg2 = userDAO.registerUser(user2);
        assertTrue(!reg2, "Register duplicate username (should fail)");

        // 3. Register admin
        User admin = new User("admin_bill", "admin789", "bill@admin.com", User.Role.ADMIN);
        boolean regAdmin = userDAO.registerUser(admin);
        assertTrue(regAdmin, "Register admin 'admin_bill'");

        // 4. Test login successful
        User loginUser = userDAO.loginUser("john_doe", "pass123");
        assertNotNull(loginUser, "Login with valid credentials");
        if (loginUser != null) {
            assertEqual(loginUser.getUsername(), "john_doe", "Check logged-in username");
            assertEqual(loginUser.getRole(), User.Role.CUSTOMER, "Check logged-in role");
        }

        // 5. Test login failed credentials
        User failedLogin = userDAO.loginUser("john_doe", "wrongpassword");
        assertEqual(failedLogin, null, "Login with incorrect credentials (should fail)");
    }

    private static void testGroundCRUD() {
        System.out.println("\n--- Testing Ground DAO ---");
        GroundDAO groundDAO = new GroundDAO();

        // 1. Add ground
        Ground ground = new Ground("Main Arena", "Football", 50.0, "Zone A", true);
        boolean added = groundDAO.addGround(ground);
        assertTrue(added, "Add football ground 'Main Arena'");

        // 2. Fetch ground and verify details
        List<Ground> list = groundDAO.getAllGrounds();
        assertEqual(list.size(), 1, "List size should be 1");
        Ground savedGround = list.get(0);
        assertEqual(savedGround.getName(), "Main Arena", "Check ground name");
        assertEqual(savedGround.getType(), "Football", "Check ground type");
        assertEqual(savedGround.getPricePerHour(), 50.0, "Check hourly rate");

        // 3. Update ground
        savedGround.setPricePerHour(60.0);
        savedGround.setAvailable(false);
        boolean updated = groundDAO.updateGround(savedGround);
        assertTrue(updated, "Update ground price to $60.0 and availability to false");

        Ground updatedGround = groundDAO.getGroundById(savedGround.getId());
        assertNotNull(updatedGround, "Fetch updated ground");
        if (updatedGround != null) {
            assertEqual(updatedGround.getPricePerHour(), 60.0, "Check updated price");
            assertEqual(updatedGround.isAvailable(), false, "Check updated availability (false)");
        }

        // Restore availability for booking tests
        updatedGround.setAvailable(true);
        groundDAO.updateGround(updatedGround);
    }

    private static void testBookingCreationAndOverlaps() {
        System.out.println("\n--- Testing Booking Service (Overlap & Constraints) ---");
        GroundDAO groundDAO = new GroundDAO();
        UserDAO userDAO = new UserDAO();

        User user = userDAO.getUserByUsername("john_doe");
        Ground ground = groundDAO.getAllGrounds().get(0);

        BookingService service = new BookingService();

        // 1. Create a valid booking from 14:00 to 16:00 (2 hours)
        // Price should be 2 * 60 = 120.0
        String res1 = service.createBooking(user.getId(), ground.getId(), "2026-10-15", "14:00", "16:00");
        assertTrue(res1.startsWith("Success"), "Book ground at 14:00-16:00");

        // 2. Attempt to book during an overlapping slot (15:00 - 17:00)
        String res2 = service.createBooking(user.getId(), ground.getId(), "2026-10-15", "15:00", "17:00");
        assertTrue(res2.startsWith("Error"), "Book overlapping slot 15:00-17:00 (should fail)");

        // 3. Attempt to book during an overlapping slot (13:30 - 14:30)
        String res3 = service.createBooking(user.getId(), ground.getId(), "2026-10-15", "13:30", "14:30");
        assertTrue(res3.startsWith("Error"), "Book overlapping slot 13:30-14:30 (should fail)");

        // 4. Attempt to book adjacent, non-overlapping slot (16:00 - 18:00)
        String res4 = service.createBooking(user.getId(), ground.getId(), "2026-10-15", "16:00", "18:00");
        assertTrue(res4.startsWith("Success"), "Book adjacent slot 16:00-18:00");

        // 5. Attempt invalid time (end before start)
        String res5 = service.createBooking(user.getId(), ground.getId(), "2026-10-15", "12:00", "11:00");
        assertTrue(res5.startsWith("Error"), "Book slot where end time is before start time (should fail)");

        // 6. Attempt booking past date
        String res6 = service.createBooking(user.getId(), ground.getId(), "2020-01-01", "10:00", "11:00");
        assertTrue(res6.startsWith("Error"), "Book slot in past date (should fail)");
    }

    private static void testPaymentsAndRevenue() {
        System.out.println("\n--- Testing Payment Service and Revenue ---");
        BookingDAO bookingDAO = new BookingDAO();
        BookingService bookingService = new BookingService();
        RevenueService revenueService = new RevenueService();

        List<Booking> bookings = bookingDAO.getAllBookings();
        assertTrue(bookings.size() >= 2, "Verify bookings list has at least two entries");

        Booking booking1 = bookings.get(0);
        Booking booking2 = bookings.get(1);

        // Verify status is PENDING initially
        assertEqual(booking1.getStatus(), Booking.Status.PENDING, "Booking 1 initial status");
        assertEqual(booking2.getStatus(), Booking.Status.PENDING, "Booking 2 initial status");

        // 1. Process payment for booking 1
        String payRes1 = bookingService.processPayment(booking1.getId(), "Card");
        assertTrue(payRes1.startsWith("Success"), "Process payment for Booking 1");

        Booking updatedBooking1 = bookingDAO.getBookingById(booking1.getId());
        assertEqual(updatedBooking1.getStatus(), Booking.Status.CONFIRMED, "Booking 1 status after payment");

        // 2. Cancel booking 2 (unpaid)
        String cancelRes = bookingService.cancelBooking(booking2.getId(), booking2.getUserId(), false);
        assertTrue(cancelRes.startsWith("Success"), "Cancel unpaid Booking 2");

        Booking updatedBooking2 = bookingDAO.getBookingById(booking2.getId());
        assertEqual(updatedBooking2.getStatus(), Booking.Status.CANCELLED, "Booking 2 status after cancellation");

        // 3. Check revenue calculations
        String report = revenueService.generateRevenueReport();
        System.out.println("\nGenerated Report Preview:");
        System.out.println(report);

        // Booking 1 total amount should be 2 hours * $60 = $120.0
        // Total revenue should be $120.0
        assertTrue(report.contains("Total Revenue Received (Paid): $120.00"), "Check report contains correct total revenue");
        assertTrue(report.contains("Football    : $120.00"), "Check report contains revenue breakdown for type Football");
    }
}
