import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  CustomerEnquiry,
  CustomerInvoice,
  CustomerOrder,
  CustomerQuotation,
  CustomerService,
  CustomerSupportMessage,
} from '../../../../core/services/customer';

type DashboardActivity = {
  title: string;
  details: string;
  status: string;
  statusClass: string;
  createdAt: string;
};

@Component({
  selector: 'app-customer-dashboard',
  imports: [RouterLink],
  templateUrl: './customer-dashboard.html',
  styleUrl: './customer-dashboard.css',
})
export class CustomerDashboard implements OnInit {
  isLoading = true;
  errorMessage = '';
  summaryCards: { label: string; value: string; note: string }[] = [];
  recentActivities: DashboardActivity[] = [];

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    forkJoin({
      enquiries: this.customerService.getMyEnquiries(),
      quotations: this.customerService.getMyQuotations(),
      orders: this.customerService.getMyOrders(),
      invoices: this.customerService.getMyInvoices(),
      messages: this.customerService.getMyMessages(),
    }).subscribe({
      next: (data) => {
        this.summaryCards = [
          {
            label: 'My Enquiries',
            value: data.enquiries.length.toString(),
            note: 'Product requests sent to MJAV',
          },
          {
            label: 'Quotations',
            value: data.quotations.length.toString(),
            note: 'Quotes shared by MJAV',
          },
          {
            label: 'Orders',
            value: data.orders.length.toString(),
            note: 'Confirmed wholesale orders',
          },
          {
            label: 'Invoices',
            value: data.invoices.length.toString(),
            note: 'Invoices linked to your account',
          },
          {
            label: 'Support Messages',
            value: data.messages.length.toString(),
            note: 'Messages and support conversations',
          },
        ];

        this.recentActivities = this.buildRecentActivities(
          data.enquiries,
          data.quotations,
          data.orders,
          data.invoices,
          data.messages
        );

        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard data.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  private buildRecentActivities(
    enquiries: CustomerEnquiry[],
    quotations: CustomerQuotation[],
    orders: CustomerOrder[],
    invoices: CustomerInvoice[],
    messages: CustomerSupportMessage[]
  ): DashboardActivity[] {
    return [
      ...enquiries.map((enquiry) => ({
        title: 'Enquiry submitted',
        details: enquiry.productsRequired,
        status: enquiry.status,
        statusClass: this.getStatusClass(enquiry.status),
        createdAt: enquiry.createdAt,
      })),
      ...quotations.map((quotation) => ({
        title: `Quotation ${quotation.quotationNumber}`,
        details: quotation.productsQuoted,
        status: quotation.status,
        statusClass: this.getStatusClass(quotation.status),
        createdAt: quotation.createdAt,
      })),
      ...orders.map((order) => ({
        title: `Order ${order.orderNumber}`,
        details: order.productsOrdered,
        status: order.status,
        statusClass: this.getStatusClass(order.status),
        createdAt: order.createdAt,
      })),
      ...invoices.map((invoice) => ({
        title: `Invoice ${invoice.invoiceNumber}`,
        details: `${invoice.currency} ${invoice.totalAmount}`,
        status: invoice.status,
        statusClass: this.getStatusClass(invoice.status),
        createdAt: invoice.createdAt,
      })),
      ...messages.map((message) => ({
        title: message.subject,
        details: message.message,
        status: message.status,
        statusClass: this.getStatusClass(message.status),
        createdAt: message.createdAt,
      })),
    ]
      .sort((first, second) => new Date(second.createdAt).getTime() - new Date(first.createdAt).getTime())
      .slice(0, 5);
  }

  private getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('new') || normalizedStatus.includes('draft')) {
      return 'status-review';
    }

    if (
      normalizedStatus.includes('processing') ||
      normalizedStatus.includes('sent') ||
      normalizedStatus.includes('issued')
    ) {
      return 'status-progress';
    }

    return 'status-pending';
  }
}
