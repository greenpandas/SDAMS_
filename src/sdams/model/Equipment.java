package sdams.model;

import java.time.LocalDate;

public final class Equipment {
    private final String id;
    private final String name;
    private final String category;
    private final int quantity;
    private final int reorderLevel;
    private final String condition;
    private final String location;
    private final LocalDate lastUpdated;

    public Equipment(String id, String name, String category, int quantity, int reorderLevel,
                     String condition, String location, LocalDate lastUpdated) {
        if (quantity < 0 || reorderLevel < 0) throw new IllegalArgumentException("Stock values cannot be negative");
        this.id = id; this.name = name; this.category = category; this.quantity = quantity;
        this.reorderLevel = reorderLevel; this.condition = condition; this.location = location; this.lastUpdated = lastUpdated;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public String getCondition() { return condition; }
    public String getLocation() { return location; }
    public LocalDate getLastUpdated() { return lastUpdated; }
    public boolean isLowStock() { return quantity <= reorderLevel; }
}
