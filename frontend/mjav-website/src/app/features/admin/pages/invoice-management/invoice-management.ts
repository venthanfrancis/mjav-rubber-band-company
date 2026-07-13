import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminInvoice, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-invoice-management',
  imports: [],
  templateUrl: './invoice-management.html',
  styleUrl: './invoice-management.css',
})
export class InvoiceManagement implements OnInit {
  invoices: AdminInvoice[] = [];
  isLoading = true;
  errorMessage = '';
  downloadErrorMessage = '';
  successMessage = '';
  sendingReminderInvoiceId: number | null = null;
  statusOptions = ['DRAFT', 'ISSUED', 'PAID', 'OVERDUE', 'CANCELLED'];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.adminService.getAllInvoices().subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load invoices.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  updateStatus(invoice: AdminInvoice, status: string): void {
    this.adminService.updateInvoiceStatus(invoice.id, status).subscribe({
      next: (updatedInvoice) => {
        invoice.status = updatedInvoice.status;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to update invoice status.';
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

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  hasLineItems(invoice: AdminInvoice): boolean {
    return invoice.lineItems?.length > 0;
  }

  downloadInvoicePdf(invoice: AdminInvoice): void {
    this.downloadErrorMessage = '';
    this.successMessage = '';

    this.adminService.downloadInvoicePdf(invoice.id).subscribe({
      next: (pdf) => {
        this.savePdf(pdf, `${invoice.invoiceNumber}.pdf`);
      },
      error: () => {
        this.downloadErrorMessage = 'Unable to download invoice PDF.';
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  sendReminder(invoice: AdminInvoice): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.sendingReminderInvoiceId = invoice.id;

    this.adminService.sendInvoiceReminder(invoice.id).subscribe({
      next: () => {
        this.successMessage = `Reminder sent for ${invoice.invoiceNumber}.`;
        this.sendingReminderInvoiceId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to send invoice reminder.';
        this.sendingReminderInvoiceId = null;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  isSendingReminder(invoice: AdminInvoice): boolean {
    return this.sendingReminderInvoiceId === invoice.id;
  }

  getStatusClass(status: string): string {
    if (status === 'DRAFT' || status === 'ISSUED') {
      return 'status-issued';
    }

    if (status === 'PAID') {
      return 'status-paid';
    }

    if (status === 'OVERDUE') {
      return 'status-overdue';
    }

    return 'status-cancelled';
  }

  private savePdf(pdf: Blob, fileName: string): void {
    const objectUrl = URL.createObjectURL(pdf);
    const link = document.createElement('a');

    link.href = objectUrl;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(objectUrl);
  }
}
