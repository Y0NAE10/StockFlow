package com.example.stockflow;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// one finished sale
public class Sale {
    private final String id;
    private final LocalDateTime dateTime;
    private final double total;
    private final String paymentMethod;
    private final String itemsSummary;
    public Sale(String id, LocalDateTime dateTime, double total, String paymentMethod, String itemsSummary) {
        this.id = id; this.dateTime = dateTime; this.total = total; this.paymentMethod = paymentMethod; this.itemsSummary = itemsSummary;
    }
    public String getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getItemsSummary() { return itemsSummary; }
    // date text for tables
    public String getFormattedDate() { return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); }
}
