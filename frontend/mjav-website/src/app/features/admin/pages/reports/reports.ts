import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { AdminReportDetails, AdminReportSummary, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-reports',
  imports: [],
  templateUrl: './reports.html',
  styleUrl: './reports.css',
})
export class Reports implements OnInit {
  summary: AdminReportSummary | null = null;
  details: AdminReportDetails | null = null;
  isLoading = true;
  errorMessage = '';
  reportCards: { label: string; value: string; note: string }[] = [];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    forkJoin({
      summary: this.adminService.getReportSummary(),
      details: this.adminService.getReportDetails(),
    }).subscribe({
      next: ({ summary, details }) => {
        this.summary = summary;
        this.details = details;
        this.reportCards = this.buildReportCards(summary);
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load report details.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatAmount(amount: number, currency: string): string {
    return new Intl.NumberFormat('en-CA', {
      style: 'currency',
      currency,
    }).format(amount);
  }

  formatDate(value: string): string {
    return new Intl.DateTimeFormat('en-CA', {
      month: 'short',
      day: '2-digit',
      year: 'numeric',
    }).format(new Date(value));
  }

  formatStatus(status: string): string {
    return status.toLowerCase().replace('_', ' ');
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
