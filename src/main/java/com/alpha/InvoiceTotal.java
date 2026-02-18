package com.alpha;



public class InvoiceTotal {
    private int id;
    private String customerName;
    private InvoiceStatus status;
    private double total;

    public InvoiceTotal() {}

    public InvoiceTotal(int id, String customerName, InvoiceStatus status, double total) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.total = total;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    @Override
    public String toString() {
        if (status != null) {
            return id + " | " + customerName + " | " + status + " | " + String.format("%.2f", total);
        }
        return id + " | " + customerName + " | " + String.format("%.2f", total);
    }
}