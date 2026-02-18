package com.alpha;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    private DBConnection dbConnection;

    public DataRetriever() {
        this.dbConnection = new DBConnection();
    }


    public List<InvoiceTotal> findInvoiceTotals() {
        List<InvoiceTotal> invoiceTotals = new ArrayList<>();
        String query = """
            SELECT 
                i.id,
                i.customer_name,
                i.status,
                COALESCE(SUM(il.quantity * il.unit_price), 0) as total
            FROM invoice i
            LEFT JOIN invoice_line il ON i.id = il.invoice_id
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(resultSet.getInt("id"));
                invoiceTotal.setCustomerName(resultSet.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceStatus.valueOf(resultSet.getString("status")));
                invoiceTotal.setTotal(resultSet.getDouble("total"));
                invoiceTotals.add(invoiceTotal);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q1 - findInvoiceTotals: " + e.getMessage(), e);
        }

        return invoiceTotals;
    }


    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() {
        List<InvoiceTotal> invoiceTotals = new ArrayList<>();
        String query = """
            SELECT 
                i.id,
                i.customer_name,
                i.status,
                COALESCE(SUM(il.quantity * il.unit_price), 0) as total
            FROM invoice i
            LEFT JOIN invoice_line il ON i.id = il.invoice_id
            WHERE i.status IN ('CONFIRMED', 'PAID')
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(resultSet.getInt("id"));
                invoiceTotal.setCustomerName(resultSet.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceStatus.valueOf(resultSet.getString("status")));
                invoiceTotal.setTotal(resultSet.getDouble("total"));
                invoiceTotals.add(invoiceTotal);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q2 - findConfirmedAndPaidInvoiceTotals: " + e.getMessage(), e);
        }

        return invoiceTotals;
    }


    public InvoiceStatusTotals computeStatusTotals() {
        InvoiceStatusTotals totals = new InvoiceStatusTotals();
        String query = """
            SELECT 
                i.status,
                COALESCE(SUM(il.quantity * il.unit_price), 0) as total
            FROM invoice i
            LEFT JOIN invoice_line il ON i.id = il.invoice_id
            GROUP BY i.status
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                String status = resultSet.getString("status");
                double total = resultSet.getDouble("total");

                switch (status) {
                    case "PAID": totals.setTotalPaid(total); break;
                    case "CONFIRMED": totals.setTotalConfirmed(total); break;
                    case "DRAFT": totals.setTotalDraft(total); break;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q3 - computeStatusTotals: " + e.getMessage(), e);
        }

        return totals;
    }


    public Double computeWeightedTurnover() {
        String query = """
            SELECT 
                SUM(
                    CASE 
                        WHEN i.status = 'PAID' THEN il.quantity * il.unit_price
                        WHEN i.status = 'CONFIRMED' THEN il.quantity * il.unit_price * 0.5
                        ELSE 0
                    END
                ) as weighted_turnover
            FROM invoice i
            LEFT JOIN invoice_line il ON i.id = il.invoice_id
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            if (resultSet.next()) {
                return resultSet.getDouble("weighted_turnover");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q4 - computeWeightedTurnover: " + e.getMessage(), e);
        }

        return 0.0;
    }


    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() {
        List<InvoiceTaxSummary> summaries = new ArrayList<>();
        String query = """
            WITH invoice_totals AS (
                SELECT 
                    i.id,
                    i.customer_name,
                    i.status,
                    COALESCE(SUM(il.quantity * il.unit_price), 0) as total_ht
                FROM invoice i
                LEFT JOIN invoice_line il ON i.id = il.invoice_id
                GROUP BY i.id, i.customer_name, i.status
            ),
            tax_info AS (
                SELECT rate 
                FROM tax_config 
                WHERE label = 'TVA STANDARD'
                LIMIT 1
            )
            SELECT 
                it.id,
                it.customer_name,
                it.status::text,
                it.total_ht,
                ti.rate as tva_rate,
                it.total_ht * ti.rate / 100 as tva_amount,
                it.total_ht * (1 + ti.rate / 100) as total_ttc
            FROM invoice_totals it
            CROSS JOIN tax_info ti
            ORDER BY it.id
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                InvoiceTaxSummary summary = new InvoiceTaxSummary();
                summary.setInvoiceId(resultSet.getInt("id"));
                summary.setCustomerName(resultSet.getString("customer_name"));
                summary.setStatus(InvoiceStatus.valueOf(resultSet.getString("status")));
                summary.setTotalHt(resultSet.getBigDecimal("total_ht"));
                summary.setTvaAmount(resultSet.getBigDecimal("tva_amount"));
                summary.setTotalTtc(resultSet.getBigDecimal("total_ttc"));
                summaries.add(summary);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q5-A - findInvoiceTaxSummaries: " + e.getMessage(), e);
        }

        return summaries;
    }


    public BigDecimal computeWeightedTurnoverTtc() {
        String query = """
            WITH invoice_totals AS (
                SELECT 
                    i.id,
                    i.status,
                    COALESCE(SUM(il.quantity * il.unit_price), 0) as total_ht
                FROM invoice i
                LEFT JOIN invoice_line il ON i.id = il.invoice_id
                GROUP BY i.id, i.status
            ),
            tax_info AS (
                SELECT rate 
                FROM tax_config 
                WHERE label = 'TVA STANDARD'
                LIMIT 1
            )
            SELECT 
                SUM(
                    CASE 
                        WHEN it.status = 'PAID' THEN it.total_ht * (1 + ti.rate/100)
                        WHEN it.status = 'CONFIRMED' THEN it.total_ht * (1 + ti.rate/100) * 0.5
                        ELSE 0
                    END
                ) as weighted_turnover_ttc
            FROM invoice_totals it
            CROSS JOIN tax_info ti
        """;

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            if (resultSet.next()) {
                BigDecimal result = resultSet.getBigDecimal("weighted_turnover_ttc");
                return result != null ? result.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur Q5-B - computeWeightedTurnoverTtc: " + e.getMessage(), e);
        }

        return BigDecimal.ZERO;
    }

    /**
     * Méthode utilitaire pour exécuter une requête personnalisée
     */
    public ResultSet executeQuery(String query) throws SQLException {
        Connection connection = dbConnection.getConnection();
        Statement statement = connection.createStatement();
        return statement.executeQuery(query);
    }

    /**
     * Méthode utilitaire pour exécuter une mise à jour
     */
    public int executeUpdate(String query) throws SQLException {
        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(query);
        }
    }
}
