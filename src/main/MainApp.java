package main;

import controller.BookingController;
import controller.GroundController;
import controller.UserController;
import model.User;
import service.RevenueService;
import util.DBConnection;

import java.util.Scanner;

public class MainApp {
    private static User currentUser = null;
    private static final Scanner scanner = new Scanner(System.in);

    private static final UserController userController = new UserController();
    private static final GroundController groundController = new GroundController();
    private static final BookingController bookingController = new BookingController();
    private static final RevenueService revenueService = new RevenueService();

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" Welcome to the Sports Ground Booking System CLI!");
        System.out.println("==================================================");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DBConnection.closeConnection();
            scanner.close();
        }));

        try {
            boolean running = true;
            while (running) {
                if (currentUser == null) {
                    running = showGuestMenu();
                } else if (currentUser.getRole() == User.Role.ADMIN) {
                    showAdminMenu();
                } else {
                    showCustomerMenu();
                }
            }
        } catch (Exception e) {
            System.err.println("An unexpected system error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection();
            System.out.println("\nThank you for using the Sports Ground Booking System. Goodbye!");
        }
    }

    private static boolean showGuestMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register / Signup");
        System.out.println("3. Exit");
        System.out.print("Please enter your choice: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                currentUser = userController.loginUser(scanner);
                break;
            case "2":
                userController.registerUser(scanner);
                break;
            case "3":
                return false;
            default:
                System.out.println("Invalid choice. Please choose 1, 2, or 3.");
        }
        return true;
    }

    private static void showCustomerMenu() {
        System.out.println("\n=== Customer Dashboard ===");
        System.out.println("Logged in as: " + currentUser.getUsername());
        System.out.println("---------------------------");
        System.out.println("1. View Available Grounds");
        System.out.println("2. Search Grounds");
        System.out.println("3. Book a Sports Ground");
        System.out.println("4. View My Bookings");
        System.out.println("5. Pay for Booking");
        System.out.println("6. Cancel a Booking");
        System.out.println("7. Logout");
        System.out.print("Please enter your choice: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                groundController.displayAvailableGrounds();
                break;
            case "2":
                groundController.searchGrounds(scanner);
                break;
            case "3":
                bookingController.bookGround(scanner, currentUser.getId());
                break;
            case "4":
                bookingController.viewMyBookings(currentUser.getId());
                break;
            case "5":
                bookingController.payForBooking(scanner, currentUser.getId());
                break;
            case "6":
                bookingController.cancelBooking(scanner, currentUser.getId(), false);
                break;
            case "7":
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please enter a number between 1 and 7.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n=== Admin Dashboard ===");
        System.out.println("Logged in as: " + currentUser.getUsername() + " (ADMIN)");
        System.out.println("---------------------------");
        System.out.println("1. Add Sports Ground");
        System.out.println("2. Edit Sports Ground");
        System.out.println("3. Delete Sports Ground");
        System.out.println("4. View All Grounds");
        System.out.println("5. View All Bookings");
        System.out.println("6. Cancel a Booking");
        System.out.println("7. View Revenue Reports");
        System.out.println("8. Logout");
        System.out.print("Please enter your choice: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                groundController.addGround(scanner);
                break;
            case "2":
                groundController.editGround(scanner);
                break;
            case "3":
                groundController.deleteGround(scanner);
                break;
            case "4":
                groundController.displayAllGrounds();
                break;
            case "5":
                bookingController.viewAllBookings();
                break;
            case "6":
                bookingController.cancelBooking(scanner, currentUser.getId(), true);
                break;
            case "7":
                System.out.println(revenueService.generateRevenueReport());
                break;
            case "8":
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please enter a number between 1 and 8.");
        }
    }

    private static void logout() {
        System.out.println("Logging out " + currentUser.getUsername() + "...");
        currentUser = null;
    }
}
