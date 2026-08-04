import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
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
  successMessage = '';
  confirmingQuotationId: number | null = null;
  expandedQuotationIds = new Set<number>();

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.customerService.getMyQuotations().subscribe({
      next: (quotations) => {
        this.quotations = quotations;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load quotations right now.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatEnquiryNumber(enquiryId: number): string {
    return `MJAV-ENQ-${enquiryId.toString().padStart(4, '0')}`;
  }

  formatAmount(amount: number, currency: string): string {
    return `${currency} ${amount.toLocaleString('en-IN')}`;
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

  toggleQuotationDetails(quotation: CustomerQuotation): void {
    if (this.expandedQuotationIds.has(quotation.id)) {
      this.expandedQuotationIds.delete(quotation.id);
      return;
    }

    this.expandedQuotationIds.add(quotation.id);
  }

  isQuotationExpanded(quotation: CustomerQuotation): boolean {
    return this.expandedQuotationIds.has(quotation.id);
  }

  confirmQuotation(quotation: CustomerQuotation): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.confirmingQuotationId = quotation.id;

    this.customerService.confirmQuotation(quotation.id).subscribe({
      next: (order) => {
        quotation.status = 'ACCEPTED';
        this.successMessage = `Quotation confirmed. Order ${order.orderNumber} has been created.`;
        this.confirmingQuotationId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to confirm quotation right now.';
        this.confirmingQuotationId = null;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  canConfirmQuotation(quotation: CustomerQuotation): boolean {
    return quotation.status === 'SENT';
  }

  isConfirmingQuotation(quotation: CustomerQuotation): boolean {
    return this.confirmingQuotationId === quotation.id;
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
