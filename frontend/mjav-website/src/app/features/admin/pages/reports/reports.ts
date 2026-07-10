import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminReportSummary, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-reports',
  imports: [],
  templateUrl: './reports.html',
  styleUrl: './reports.css',
})
export class Reports implements OnInit {
  summary: AdminReportSummary | null = null;
  isLoading = true;
  errorMessage = '';
  reportCards: { label: string; value: string; note: string }[] = [];

  topProducts = [
    { name: 'Natural Rubber Bands', requests: 18, percentage: '42%' },
    { name: 'Color Rubber Bands', requests: 11, percentage: '26%' },
    { name: 'Heavy Duty Rubber Bands', requests: 8, percentage: '19%' },
    { name: 'Silky Rubber Bands', requests: 5, percentage: '13%' },
  ];

  recentReports = [
    {
      title: 'Monthly enquiry summary generated',
      details: 'Admin reviewed public and customer enquiry volume.',
      date: 'July 02, 2026'
    },
    {
      title: 'Invoice report exported',
      details: 'Payment status report prepared for accounting review.',
      date: 'July 01, 2026'
    },
    {
      title: 'Product demand report updated',
      details: 'Natural rubber bands remain the highest requested product.',
      date: 'June 30, 2026'
    }
  ];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getReportSummary().subscribe({
      next: (summary) => {
        this.summary = summary;
        this.reportCards = this.buildReportCards(summary);
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load report summary.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  private buildReportCards(summary: AdminReportSummary): { label: string; value: string; note: string }[] {
    return [
      {
        label: 'Total Enquiries',
        value: summary.totalEnquiries.toString(),
        note: `${summary.pendingEnquiries} new enquiries waiting for review`,
      },
      {
        label: 'Total Quotations',
        value: summary.totalQuotations.toString(),
        note: `${summary.approvedQuotations} accepted quotations`,
      },
      {
        label: 'Total Orders',
        value: summary.totalOrders.toString(),
        note: `${summary.completedOrders} delivered orders`,
      },
      {
        label: 'Total Invoices',
        value: summary.totalInvoices.toString(),
        note: `${summary.outstandingInvoices} issued invoices awaiting payment`,
      },
    ];
  }
}
