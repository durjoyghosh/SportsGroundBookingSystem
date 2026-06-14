package ui;

import model.User;

/**
 * Singleton-style session holder.
 * Stores the currently logged-in user throughout the application lifecycle.
 */
public class SessionManager {

    private static User currentUser = null;

    private SessionManager() {}

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == User.Role.ADMIN;
    }

    public static boolean isCustomer() {
        return currentUser != null && currentUser.getRole() == User.Role.CUSTOMER;
    }
}
