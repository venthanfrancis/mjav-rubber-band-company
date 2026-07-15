import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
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
  downloadErrorMessage = '';
  viewErrorMessage = '';

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.customerService.getMyInvoices().subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load invoices right now.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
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

  downloadInvoicePdf(invoice: CustomerInvoice): void {
    this.downloadErrorMessage = '';
    this.viewErrorMessage = '';

    this.customerService.downloadMyInvoicePdf(invoice.id).subscribe({
      next: (pdf) => {
        this.savePdf(pdf, `${invoice.invoiceNumber}.pdf`);
      },
      error: () => {
        this.downloadErrorMessage = 'Unable to download invoice PDF right now.';
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  viewInvoicePdf(invoice: CustomerInvoice): void {
    this.viewErrorMessage = '';
    this.downloadErrorMessage = '';

    this.customerService.downloadMyInvoicePdf(invoice.id).subscribe({
      next: (pdf) => {
        this.openPdf(pdf);
      },
      error: () => {
        this.viewErrorMessage = 'Unable to open invoice PDF right now.';
        this.changeDetectorRef.detectChanges();
      },
    });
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

  private savePdf(pdf: Blob, fileName: string): void {
    const objectUrl = URL.createObjectURL(pdf);
    const link = document.createElement('a');

    link.href = objectUrl;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(objectUrl);
  }

  private openPdf(pdf: Blob): void {
    const objectUrl = URL.createObjectURL(pdf);
    const openedWindow = window.open(objectUrl, '_blank', 'noopener');

    if (!openedWindow) {
      this.viewErrorMessage = 'Your browser blocked the invoice preview. Please use Download PDF instead.';
      URL.revokeObjectURL(objectUrl);
      return;
    }

    setTimeout(() => URL.revokeObjectURL(objectUrl), 30000);
  }
}
