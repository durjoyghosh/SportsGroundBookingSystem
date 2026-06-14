package controller;

import dao.GroundDAO;
import model.Ground;
import util.ValidationUtil;

import java.util.List;
import java.util.Scanner;

public class GroundController {
    private final GroundDAO groundDAO;

    public GroundController() {
        this.groundDAO = new GroundDAO();
    }

    // Constructor for testing with dependency injection
    public GroundController(GroundDAO groundDAO) {
        this.groundDAO = groundDAO;
    }

    /**
     * Admin workflow to add a new sports ground.
     */
    public void addGround(Scanner scanner) {
        System.out.println("\n--- Add New Sports Ground ---");
        
        System.out.print("Enter ground name: ");
        String name = scanner.nextLine().trim();
        if (!ValidationUtil.isValidString(name)) {
            System.out.println("Error: Name cannot be empty.");
            return;
        }

        System.out.print("Enter ground type (e.g., Football, Cricket, Tennis): ");
        String type = scanner.nextLine().trim();
        if (!ValidationUtil.isValidString(type)) {
            System.out.println("Error: Type cannot be empty.");
            return;
        }

        double price = 0;
        while (true) {
            System.out.print("Enter price per hour: ");
            String priceInput = scanner.nextLine().trim();
            try {
                price = Double.parseDouble(priceInput);
                if (price < 0) {
                    System.out.println("Price cannot be negative. Try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Try again.");
            }
        }

        System.out.print("Enter location/address: ");
        String location = scanner.nextLine().trim();
        if (!ValidationUtil.isValidString(location)) {
            System.out.println("Error: Location cannot be empty.");
            return;
        }

        Ground ground = new Ground(name, type, price, location, true);
        if (groundDAO.addGround(ground)) {
            System.out.println("Ground added successfully!");
        } else {
            System.out.println("Failed to add ground. Please try again.");
        }
    }

    /**
     * Admin workflow to edit an existing sports ground.
     */
    public void editGround(Scanner scanner) {
        System.out.println("\n--- Edit Sports Ground ---");
        displayAllGrounds();

        System.out.print("Enter the ID of the ground you want to edit: ");
        String idInput = scanner.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Aborting.");
            return;
        }

        Ground ground = groundDAO.getGroundById(id);
        if (ground == null) {
            System.out.println("Ground not found.");
            return;
        }

        System.out.println("Editing Ground: " + ground.getName());
        System.out.print("Enter new name (leave empty to keep current: '" + ground.getName() + "'): ");
        String name = scanner.nextLine().trim();
        if (ValidationUtil.isValidString(name)) {
            ground.setName(name);
        }

        System.out.print("Enter new type (leave empty to keep current: '" + ground.getType() + "'): ");
        String type = scanner.nextLine().trim();
        if (ValidationUtil.isValidString(type)) {
            ground.setType(type);
        }

        System.out.print("Enter new price per hour (leave empty to keep current: $" + String.format("%.2f", ground.getPricePerHour()) + "): ");
        String priceInput = scanner.nextLine().trim();
        if (ValidationUtil.isValidString(priceInput)) {
            try {
                double price = Double.parseDouble(priceInput);
                if (price >= 0) {
                    ground.setPricePerHour(price);
                } else {
                    System.out.println("Invalid price. Keeping current price.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid price format. Keeping current price.");
            }
        }

        System.out.print("Enter new location (leave empty to keep current: '" + ground.getLocation() + "'): ");
        String location = scanner.nextLine().trim();
        if (ValidationUtil.isValidString(location)) {
            ground.setLocation(location);
        }

        System.out.print("Is ground available? (y/n, leave empty to keep current): ");
        String availInput = scanner.nextLine().trim().toLowerCase();
        if ("y".equals(availInput)) {
            ground.setAvailable(true);
        } else if ("n".equals(availInput)) {
            ground.setAvailable(false);
        }

        if (groundDAO.updateGround(ground)) {
            System.out.println("Ground updated successfully!");
        } else {
            System.out.println("Failed to update ground.");
        }
    }

    /**
     * Admin workflow to delete a ground.
     */
    public void deleteGround(Scanner scanner) {
        System.out.println("\n--- Delete Sports Ground ---");
        displayAllGrounds();

        System.out.print("Enter the ID of the ground you want to delete: ");
        String idInput = scanner.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Aborting.");
            return;
        }

        Ground ground = groundDAO.getGroundById(id);
        if (ground == null) {
            System.out.println("Ground not found.");
            return;
        }

        System.out.print("Are you sure you want to delete '" + ground.getName() + "'? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if ("y".equals(confirm)) {
            if (groundDAO.deleteGround(id)) {
                System.out.println("Ground deleted successfully!");
            } else {
                System.out.println("Failed to delete ground. (Note: It may be referenced in existing bookings).");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    /**
     * Lists all grounds in the system.
     */
    public void displayAllGrounds() {
        List<Ground> grounds = groundDAO.getAllGrounds();
        System.out.println("\n--- All Sports Grounds ---");
        if (grounds.isEmpty()) {
            System.out.println("No sports grounds registered yet.");
        } else {
            for (Ground g : grounds) {
                System.out.println(g);
            }
        }
    }

    /**
     * Lists available grounds for booking.
     */
    public void displayAvailableGrounds() {
        List<Ground> grounds = groundDAO.getAvailableGrounds();
        System.out.println("\n--- Available Sports Grounds ---");
        if (grounds.isEmpty()) {
            System.out.println("No available sports grounds at the moment.");
        } else {
            for (Ground g : grounds) {
                System.out.println(g);
            }
        }
    }

    /**
     * Interactive search for grounds.
     */
    public void searchGrounds(Scanner scanner) {
        System.out.println("\n--- Search Sports Grounds ---");
        System.out.print("Enter search keyword (name, type, or location): ");
        String query = scanner.nextLine().trim();
        
        List<Ground> grounds = groundDAO.searchGrounds(query);
        System.out.println("\n--- Search Results ---");
        if (grounds.isEmpty()) {
            System.out.println("No sports grounds found matching your keyword.");
        } else {
            for (Ground g : grounds) {
                System.out.println(g);
            }
        }
    }
}
