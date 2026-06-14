package controller;

import dao.UserDAO;
import model.User;
import util.ValidationUtil;

import java.util.Scanner;

public class UserController {
    private final UserDAO userDAO;

    public UserController() {
        this.userDAO = new UserDAO();
    }

    // Constructor for testing with dependency injection
    public UserController(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Handles the user registration flow from the CLI.
     */
    public void registerUser(Scanner scanner) {
        System.out.println("\n--- User Registration ---");

        String username;
        while (true) {
            System.out.print("Enter username (4-20 alphanumeric characters): ");
            username = scanner.nextLine().trim();
            if (!ValidationUtil.isValidUsername(username)) {
                System.out.println("Invalid username format. Try again.");
                continue;
            }
            if (userDAO.getUserByUsername(username) != null) {
                System.out.println("Username already exists. Please choose another one.");
                continue;
            }
            break;
        }

        String password;
        while (true) {
            System.out.print("Enter password (at least 6 characters): ");
            password = scanner.nextLine().trim();
            if (!ValidationUtil.isValidPassword(password)) {
                System.out.println("Password too short. Try again.");
                continue;
            }
            break;
        }

        String email;
        while (true) {
            System.out.print("Enter email address: ");
            email = scanner.nextLine().trim();
            if (!ValidationUtil.isValidEmail(email)) {
                System.out.println("Invalid email format. Try again.");
                continue;
            }
            break;
        }

        System.out.print("Enter role (1 for CUSTOMER, 2 for ADMIN): ");
        String roleChoice = scanner.nextLine().trim();
        User.Role role = User.Role.CUSTOMER;
        if ("2".equals(roleChoice)) {
            role = User.Role.ADMIN;
        }

        User newUser = new User(username, password, email, role);
        if (userDAO.registerUser(newUser)) {
            System.out.println("Registration successful! You can now log in.");
        } else {
            System.out.println("Registration failed. Please check inputs and try again.");
        }
    }

    /**
     * Handles the user login flow from the CLI.
     * Returns the logged-in User, or null if login failed.
     */
    public User loginUser(Scanner scanner) {
        System.out.println("\n--- User Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        User user = userDAO.loginUser(username, password);
        if (user != null) {
            System.out.println("Login successful! Welcome, " + user.getUsername() + " (" + user.getRole() + ").");
            return user;
        } else {
            System.out.println("Invalid username or password. Please try again.");
            return null;
        }
    }
}
