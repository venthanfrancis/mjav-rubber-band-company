import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  AdminEnquiry,
  AdminInvoice,
  AdminOrder,
  AdminQuotation,
  AdminReportSummary,
  AdminService,
} from '../../../../core/services/admin';

type AdminActivity = {
  title: string;
  details: string;
  time: string;
  status: string;
  statusClass: string;
  createdAt: string;
};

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
  recentActivities: AdminActivity[] = [];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    forkJoin({
      summary: this.adminService.getReportSummary(),
      enquiries: this.adminService.getAllEnquiries(),
      quotations: this.adminService.getAllQuotations(),
      orders: this.adminService.getAllOrders(),
      invoices: this.adminService.getAllInvoices(),
    }).subscribe({
      next: (data) => {
        this.summaryCards = this.buildSummaryCards(data.summary);
        this.recentActivities = this.buildRecentActivities(
          data.enquiries,
          data.quotations,
          data.orders,
          data.invoices
        );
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

  private buildRecentActivities(
    enquiries: AdminEnquiry[],
    quotations: AdminQuotation[],
    orders: AdminOrder[],
    invoices: AdminInvoice[]
  ): AdminActivity[] {
    return [
      ...enquiries.map((enquiry) => ({
        title: 'New enquiry received',
        details: `${enquiry.companyName} requested ${enquiry.productsRequired}`,
        time: this.formatDate(enquiry.createdAt),
        status: enquiry.status,
        statusClass: this.getStatusClass(enquiry.status),
        createdAt: enquiry.createdAt,
      })),
      ...quotations.map((quotation) => ({
        title: `Quotation ${quotation.quotationNumber}`,
        details: quotation.productsQuoted,
        time: this.formatDate(quotation.createdAt),
        status: quotation.status,
        statusClass: this.getStatusClass(quotation.status),
        createdAt: quotation.createdAt,
      })),
      ...orders.map((order) => ({
        title: `Order ${order.orderNumber}`,
        details: order.productsOrdered,
        time: this.formatDate(order.createdAt),
        status: order.status,
        statusClass: this.getStatusClass(order.status),
        createdAt: order.createdAt,
      })),
      ...invoices.map((invoice) => ({
        title: `Invoice ${invoice.invoiceNumber}`,
        details: `${invoice.currency} ${invoice.totalAmount}`,
        time: this.formatDate(invoice.createdAt),
        status: invoice.status,
        statusClass: this.getStatusClass(invoice.status),
        createdAt: invoice.createdAt,
      })),
    ]
      .sort((first, second) => new Date(second.createdAt).getTime() - new Date(first.createdAt).getTime())
      .slice(0, 5);
  }

  private formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  private getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('new') || normalizedStatus.includes('draft')) {
      return 'status-new';
    }

    if (
      normalizedStatus.includes('sent') ||
      normalizedStatus.includes('accepted') ||
      normalizedStatus.includes('paid') ||
      normalizedStatus.includes('delivered')
    ) {
      return 'status-sent';
    }

    if (
      normalizedStatus.includes('processing') ||
      normalizedStatus.includes('shipped') ||
      normalizedStatus.includes('issued')
    ) {
      return 'status-processing';
    }

    return 'status-invoice';
  }
}
