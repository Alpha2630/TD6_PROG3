package com.alpha;

import java.math.BigDecimal;

public class InvoiceTaxSummary {
    private int invoiceId;
    private String customerName;
    private InvoiceStatus status;
    private BigDecimal totalHt;
    private BigDecimal tvaAmount;
    private BigDecimal totalTtc;

    public InvoiceTaxSummary() {}

    public InvoiceTaxSummary(int invoiceId, String customerName, InvoiceStatus status,
                             BigDecimal totalHt, BigDecimal tvaAmount, BigDecimal totalTtc) {
        this.invoiceId = invoiceId;
        this.customerName = customerName;
        this.status = status;
        this.totalHt = totalHt;
        this.tvaAmount = tvaAmount;
        this.totalTtc = totalTtc;
    }

    // Getters et Setters
    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public BigDecimal getTotalHt() { return totalHt; }
    public void setTotalHt(BigDecimal totalHt) { this.totalHt = totalHt; }

    public BigDecimal getTvaAmount() { return tvaAmount; }
    public void setTvaAmount(BigDecimal tvaAmount) { this.tvaAmount = tvaAmount; }

    public BigDecimal getTotalTtc() { return totalTtc; }
    public void setTotalTtc(BigDecimal totalTtc) { this.totalTtc = totalTtc; }

    @Override
    public String toString() {
        return invoiceId + " | HT " + String.format("%.2f", totalHt) +
                " | TVA " + String.format("%.2f", tvaAmount) +
                " | TTC " + String.format("%.2f", totalTtc);
    }
}