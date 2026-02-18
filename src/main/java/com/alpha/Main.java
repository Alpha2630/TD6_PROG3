package com.alpha;

import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        DataRetriever retriever = new DataRetriever();




        System.out.println("-".repeat(40));
        List<InvoiceTotal> allInvoiceTotals = retriever.findInvoiceTotals();
        for (InvoiceTotal invoiceTotal : allInvoiceTotals) {
            System.out.println(invoiceTotal);
        }


        System.out.println("-".repeat(40));
        List<InvoiceTotal> confirmedAndPaidTotals = retriever.findConfirmedAndPaidInvoiceTotals();
        for (InvoiceTotal invoiceTotal : confirmedAndPaidTotals) {
            System.out.println(invoiceTotal);
        }


        System.out.println("-".repeat(40));
        InvoiceStatusTotals statusTotals = retriever.computeStatusTotals();
        System.out.println(statusTotals);


        System.out.println("-".repeat(40));
        Double weightedTurnover = retriever.computeWeightedTurnover();
        System.out.println("💰 Chiffre d'affaires pondéré HT = " + String.format("%.2f", weightedTurnover));


        System.out.println("-".repeat(40));
        List<InvoiceTaxSummary> taxSummaries = retriever.findInvoiceTaxSummaries();
        for (InvoiceTaxSummary summary : taxSummaries) {
            System.out.println(summary);
        }



        System.out.println("-".repeat(40));
        BigDecimal weightedTurnoverTtc = retriever.computeWeightedTurnoverTtc();
        System.out.println("💰 Chiffre d'affaires pondéré TTC = " + String.format("%.2f", weightedTurnoverTtc));


    }
}