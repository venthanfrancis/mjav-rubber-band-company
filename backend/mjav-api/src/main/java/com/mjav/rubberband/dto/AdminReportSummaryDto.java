package com.mjav.rubberband.dto;

public class AdminReportSummaryDto {

    private final long totalCustomers;
    private final long totalEnquiries;
    private final long totalQuotations;
    private final long totalOrders;
    private final long totalInvoices;
    private final long pendingEnquiries;
    private final long approvedQuotations;
    private final long completedOrders;
    private final long outstandingInvoices;

    public AdminReportSummaryDto(
            long totalCustomers,
            long totalEnquiries,
            long totalQuotations,
            long totalOrders,
            long totalInvoices,
            long pendingEnquiries,
            long approvedQuotations,
            long completedOrders,
            long outstandingInvoices) {
        this.totalCustomers = totalCustomers;
        this.totalEnquiries = totalEnquiries;
        this.totalQuotations = totalQuotations;
        this.totalOrders = totalOrders;
        this.totalInvoices = totalInvoices;
        this.pendingEnquiries = pendingEnquiries;
        this.approvedQuotations = approvedQuotations;
        this.completedOrders = completedOrders;
        this.outstandingInvoices = outstandingInvoices;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalEnquiries() {
        return totalEnquiries;
    }

    public long getTotalQuotations() {
        return totalQuotations;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public long getTotalInvoices() {
        return totalInvoices;
    }

    public long getPendingEnquiries() {
        return pendingEnquiries;
    }

    public long getApprovedQuotations() {
        return approvedQuotations;
    }

    public long getCompletedOrders() {
        return completedOrders;
    }

    public long getOutstandingInvoices() {
        return outstandingInvoices;
    }
}
