import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminReportSummary, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css',
})
export class AdminDashboard implements OnInit {
  isLoading = true;
  errorMessage = '';
  summaryCards: { label: string; value: string; note: string }[] = [];

  recentActivities = [
    {
      title: 'New enquiry received',
      details: 'Maple Wholesale Supplies requested 2 tons of natural rubber bands.',
      time: 'Today, 10:30 AM',
      status: 'New',
      statusClass: 'status-new'
    },
    {
      title: 'Quotation sent',
      details: 'MJAV-QT-1024 was sent to customer@mjav.ca.',
      time: 'Yesterday, 3:45 PM',
      status: 'Sent',
      statusClass: 'status-sent'
    },
    {
      title: 'Order status updated',
      details: 'MJAV-ORD-1180 changed from pending to processing.',
      time: 'Yesterday, 11:15 AM',
      status: 'Processing',
      statusClass: 'status-processing'
    },
    {
      title: 'Invoice generated',
      details: 'MJAV-INV-0901 generated for confirmed wholesale order.',
      time: 'June 26, 2026',
      status: 'Invoice',
      statusClass: 'status-invoice'
    }
  ];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getReportSummary().subscribe({
      next: (summary) => {
        this.summaryCards = this.buildSummaryCards(summary);
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard summary.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  private buildSummaryCards(summary: AdminReportSummary): { label: string; value: string; note: string }[] {
    return [
      {
        label: 'Customers',
        value: summary.totalCustomers.toString(),
        note: 'Wholesale customer accounts',
      },
      {
        label: 'New Enquiries',
        value: summary.pendingEnquiries.toString(),
        note: `${summary.totalEnquiries} total enquiries received`,
      },
      {
        label: 'Quotations',
        value: summary.totalQuotations.toString(),
        note: `${summary.approvedQuotations} accepted quotations`,
      },
      {
        label: 'Orders',
        value: summary.totalOrders.toString(),
        note: `${summary.completedOrders} delivered orders`,
      },
      {
        label: 'Invoices',
        value: summary.totalInvoices.toString(),
        note: `${summary.outstandingInvoices} issued invoices awaiting payment`,
      },
    ];
  }
}
