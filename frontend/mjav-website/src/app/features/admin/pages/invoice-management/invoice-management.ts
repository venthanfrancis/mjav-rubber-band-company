import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminInvoice,
  AdminService,
  CreateAdminInvoiceLineItemRequest,
  CreateAdminInvoiceRequest,
} from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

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
  actionErrorMessage = '';
  editFormInvoice: AdminInvoice | null = null;
  isSavingInvoice = false;
  invoiceForm: CreateAdminInvoiceRequest = this.createEmptyInvoiceForm();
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

  openEditForm(invoice: AdminInvoice): void {
    this.editFormInvoice = invoice;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.downloadErrorMessage = '';
    this.invoiceForm = {
      customerId: invoice.customerId,
      orderId: invoice.orderId,
      invoiceNumber: invoice.invoiceNumber,
      totalAmount: invoice.totalAmount,
      currency: invoice.currency,
      status: invoice.status,
      invoiceDate: invoice.invoiceDate,
      dueDate: invoice.dueDate,
      notes: invoice.notes || '',
      lineItems: invoice.lineItems?.map((item) => ({
        productName: item.productName,
        color: item.color,
        size: item.size,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        lineTotal: item.lineTotal,
      })),
    };
  }

  closeEditForm(): void {
    this.editFormInvoice = null;
    this.isSavingInvoice = false;
    this.invoiceForm = this.createEmptyInvoiceForm();
  }

  get invoiceLineItems(): CreateAdminInvoiceLineItemRequest[] {
    return this.invoiceForm.lineItems ?? [];
  }

  updateInvoiceLineItemAmount(index: number, field: 'unitPrice' | 'lineTotal', value: number): void {
    const lineItem = this.invoiceLineItems[index];

    if (!lineItem) {
      return;
    }

    lineItem[field] = value;

    const totalAmount = this.invoiceLineItems.reduce(
      (total, item) => total + Number(item.lineTotal || 0),
      0
    );

    if (totalAmount > 0) {
      this.invoiceForm.totalAmount = totalAmount;
    }
  }

  saveInvoice(): void {
    if (!this.editFormInvoice) {
      this.actionErrorMessage = 'Invoice is required before saving.';
      return;
    }

    if (!this.invoiceForm.invoiceNumber || this.invoiceForm.totalAmount <= 0) {
      this.actionErrorMessage = 'Invoice number and total amount are required.';
      return;
    }

    this.isSavingInvoice = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.downloadErrorMessage = '';

    this.adminService.updateInvoice(this.editFormInvoice.id, this.invoiceForm).subscribe({
      next: (updatedInvoice) => {
        this.upsertInvoice(updatedInvoice);
        this.successMessage = `Invoice ${updatedInvoice.invoiceNumber} updated successfully.`;
        this.closeEditForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update invoice.');
        this.isSavingInvoice = false;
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

  exportInvoicesCsv(): void {
    if (this.invoices.length === 0) {
      return;
    }

    const rows = [
      ['Invoice Number', 'Customer ID', 'Order Number', 'Status', 'Total Amount', 'Currency', 'Invoice Date', 'Due Date', 'Notes'],
      ...this.invoices.map((invoice) => [
        invoice.invoiceNumber,
        invoice.customerId,
        this.formatOrderNumber(invoice.orderId),
        this.formatStatus(invoice.status),
        invoice.totalAmount,
        invoice.currency,
        this.formatDate(invoice.invoiceDate),
        this.formatDate(invoice.dueDate),
        invoice.notes || '',
      ]),
    ];

    this.downloadCsv(rows, `mjav-invoices-${this.getTodayFilePart()}.csv`);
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

  private downloadCsv(rows: (string | number)[][], fileName: string): void {
    const csvContent = rows
      .map((row) => row.map((value) => this.escapeCsvValue(value)).join(','))
      .join('\r\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const downloadUrl = URL.createObjectURL(blob);
    const link = document.createElement('a');

    link.href = downloadUrl;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(downloadUrl);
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

  private createEmptyInvoiceForm(): CreateAdminInvoiceRequest {
    return {
      customerId: 0,
      orderId: 0,
      invoiceNumber: '',
      totalAmount: 0,
      currency: 'CAD',
      status: 'ISSUED',
      invoiceDate: '',
      dueDate: '',
      notes: '',
      lineItems: [],
    };
  }

  private upsertInvoice(updatedInvoice: AdminInvoice): void {
    const invoiceIndex = this.invoices.findIndex((invoice) => invoice.id === updatedInvoice.id);

    if (invoiceIndex >= 0) {
      this.invoices[invoiceIndex] = updatedInvoice;
      return;
    }

    this.invoices = [updatedInvoice, ...this.invoices];
  }
}
