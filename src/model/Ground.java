package model;

public class Ground {
    private int id;
    private String name;
    private String type; // e.g. Football, Cricket, Badminton
    private double pricePerHour;
    private String location;
    private boolean isAvailable;

    public Ground() {}

    public Ground(int id, String name, String type, double pricePerHour, String location, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.location = location;
        this.isAvailable = isAvailable;
    }

    public Ground(String name, String type, double pricePerHour, String location, boolean isAvailable) {
        this.name = name;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.location = location;
        this.isAvailable = isAvailable;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Type: %s | Price/Hr: $%.2f | Location: %s | Available: %s",
                id, name, type, pricePerHour, location, isAvailable ? "Yes" : "No");
    }
}
