package com.example.stockflow;

/** A store supply that is used but not sold (paper, bags, tape). */
public class ResourceItem {
    private final String id;
    private String name;
    private String unit;
    private int quantity;
    private int reorderLevel;
    private String notes;

    public ResourceItem(String id, String name, String unit, int quantity, int reorderLevel, String notes) {
        this.id = id;
        this.name = name;
        // default unit is pcs
        this.unit = unit == null || unit.isBlank() ? "pcs" : unit;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.notes = notes == null ? "" : notes;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit == null || unit.isBlank() ? "pcs" : unit; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
}