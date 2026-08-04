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
    return new Intl.NumberFormat('en-IN', {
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
    return status.toLowerCase().replaceAll('_', ' ');
  }

  exportCsv(): void {
    if (!this.details) {
      return;
    }

    const rows = [
      ['MJAV Admin Reports'],
      [],
      ['Product Demand'],
      ['Product Name', 'Request Count', 'Percentage'],
      ...this.details.productDemand.map((product) => [
        product.productName,
        product.requestCount,
        `${product.percentage}%`,
      ]),
      [],
      ['Outstanding Invoices'],
      ['Invoice Number', 'Customer ID', 'Amount', 'Currency', 'Status', 'Due Date'],
      ...this.details.outstandingInvoices.map((invoice) => [
        invoice.invoiceNumber,
        invoice.customerId,
        invoice.totalAmount,
        invoice.currency,
        this.formatStatus(invoice.status),
        invoice.dueDate,
      ]),
    ];

    const csvContent = rows.map((row) => row.map((value) => this.escapeCsvValue(value)).join(',')).join('\r\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const downloadUrl = URL.createObjectURL(blob);
    const link = document.createElement('a');

    link.href = downloadUrl;
    link.download = `mjav-admin-reports-${this.getTodayFilePart()}.csv`;
    link.click();
    URL.revokeObjectURL(downloadUrl);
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

  private escapeCsvValue(value: string | number): string {
    const text = String(value);

    if (text.includes(',') || text.includes('"') || text.includes('\n')) {
      return `"${text.replace(/"/g, '""')}"`;
    }

    return text;
  }

  private getTodayFilePart(): string {
    return new Date().toISOString().slice(0, 10);
  }
}
