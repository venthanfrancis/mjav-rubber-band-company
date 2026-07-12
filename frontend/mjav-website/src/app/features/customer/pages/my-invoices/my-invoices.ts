import { Component, OnInit } from '@angular/core';
import { CustomerInvoice, CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-my-invoices',
  imports: [],
  templateUrl: './my-invoices.html',
  styleUrl: './my-invoices.css',
})
export class MyInvoices implements OnInit {
  invoices: CustomerInvoice[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getMyInvoices().subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load invoices right now.';
        this.isLoading = false;
      },
    });
  }

  formatOrderNumber(orderId: number): string {
    return `MJAV-ORD-${orderId.toString().padStart(4, '0')}`;
  }

  formatAmount(amount: number, currency: string): string {
    return `${currency} ${amount.toLocaleString('en-CA')}`;
  }

  formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  hasLineItems(invoice: CustomerInvoice): boolean {
    return invoice.lineItems?.length > 0;
  }

  getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('paid')) {
      return 'status-paid';
    }

    if (normalizedStatus.includes('issued') || normalizedStatus.includes('draft')) {
      return 'status-generated';
    }

    return 'status-pending';
  }
}
