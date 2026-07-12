import { Component, OnInit } from '@angular/core';
import { CustomerQuotation, CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-my-quotations',
  imports: [],
  templateUrl: './my-quotations.html',
  styleUrl: './my-quotations.css',
})
export class MyQuotations implements OnInit {
  quotations: CustomerQuotation[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getMyQuotations().subscribe({
      next: (quotations) => {
        this.quotations = quotations;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load quotations right now.';
        this.isLoading = false;
      },
    });
  }

  formatEnquiryNumber(enquiryId: number): string {
    return `MJAV-ENQ-${enquiryId.toString().padStart(4, '0')}`;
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

  hasLineItems(quotation: CustomerQuotation): boolean {
    return quotation.lineItems?.length > 0;
  }

  getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('sent') || normalizedStatus.includes('accepted')) {
      return 'status-ready';
    }

    if (normalizedStatus.includes('draft')) {
      return 'status-pending';
    }

    return 'status-converted';
  }
}
