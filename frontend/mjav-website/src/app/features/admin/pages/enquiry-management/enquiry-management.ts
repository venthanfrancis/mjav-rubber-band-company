import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminEnquiry,
  AdminEnquiryProductItem,
  AdminService,
  CreateAdminQuotationRequest,
} from '../../../../core/services/admin';
import { EnquiryStatus } from '../../../../core/services/enquiry';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

interface QuotationFormLineItem {
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

@Component({
  selector: 'app-enquiry-management',
  imports: [],
  templateUrl: './enquiry-management.html',
  styleUrl: './enquiry-management.css',
})
export class EnquiryManagement implements OnInit {
  enquiries: AdminEnquiry[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  convertingEnquiryId: number | null = null;
  linkingEnquiryId: number | null = null;
  linkCustomerId = 0;
  selectedEnquiry: AdminEnquiry | null = null;
  quotationFormEnquiry: AdminEnquiry | null = null;
  isCreatingQuotation = false;
  quotationForm = {
    quotationNumber: '',
    productsQuoted: '',
    totalAmount: 0,
    currency: 'INR',
    notes: '',
    lineItems: [] as QuotationFormLineItem[],
  };
  statusOptions: EnquiryStatus[] = ['NEW', 'IN_REVIEW', 'QUOTED', 'CONVERTED_TO_ORDER', 'CLOSED'];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.adminService.getAllEnquiries().subscribe({
      next: (enquiries) => {
        this.enquiries = enquiries;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load enquiries.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  getStatusClass(status: string): string {
    if (status === 'NEW') {
      return 'status-new';
    }

    if (status === 'IN_REVIEW') {
      return 'status-review';
    }

    if (status === 'QUOTED') {
      return 'status-ready';
    }

    return 'status-closed';
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  formatDate(dateValue: string): string {
    return new Date(dateValue).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'long',
      day: '2-digit'
    });
  }

  hasProductItems(enquiry: AdminEnquiry): boolean {
    return enquiry.productItems?.length > 0;
  }

  reviewEnquiry(enquiry: AdminEnquiry): void {
    this.selectedEnquiry = enquiry;
  }

  updateStatus(enquiry: AdminEnquiry, status: EnquiryStatus): void {
    this.adminService.updateEnquiryStatus(enquiry.id, status).subscribe({
      next: (updatedEnquiry) => {
        enquiry.status = updatedEnquiry.status;

        if (this.selectedEnquiry?.id === updatedEnquiry.id) {
          this.selectedEnquiry = updatedEnquiry;
        }

        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        console.error('Failed to update enquiry status', error);
      }
    });
  }

  convertToCustomer(enquiry: AdminEnquiry): void {
    if (enquiry.customerId) {
      this.actionErrorMessage = 'This enquiry is already linked to a customer.';
      return;
    }

    this.successMessage = '';
    this.actionErrorMessage = '';
    this.convertingEnquiryId = enquiry.id;

    this.adminService.convertEnquiryToCustomer(enquiry.id).subscribe({
      next: (customer) => {
        enquiry.customerId = customer.id;

        if (this.selectedEnquiry?.id === enquiry.id) {
          this.selectedEnquiry = {
            ...enquiry,
            customerId: customer.id
          };
        }

        this.successMessage = `Customer account created for ${customer.companyName}.`;
        this.convertingEnquiryId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to create customer from enquiry.');
        this.convertingEnquiryId = null;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  linkToExistingCustomer(enquiry: AdminEnquiry): void {
    if (enquiry.customerId) {
      this.actionErrorMessage = 'This enquiry is already linked to a customer.';
      return;
    }

    if (this.linkCustomerId <= 0) {
      this.actionErrorMessage = 'Enter a valid customer ID before linking.';
      return;
    }

    this.successMessage = '';
    this.actionErrorMessage = '';
    this.linkingEnquiryId = enquiry.id;

    this.adminService.linkEnquiryToCustomer(enquiry.id, this.linkCustomerId).subscribe({
      next: (updatedEnquiry) => {
        this.upsertEnquiry(updatedEnquiry);
        this.selectedEnquiry = updatedEnquiry;
        this.linkCustomerId = 0;
        this.successMessage = `Enquiry MJAV-ENQ-${updatedEnquiry.id} linked to customer ${updatedEnquiry.customerId}.`;
        this.linkingEnquiryId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to link enquiry to customer.');
        this.linkingEnquiryId = null;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  openQuotationForm(enquiry: AdminEnquiry): void {
    if (!enquiry.customerId) {
      this.actionErrorMessage = 'Convert this enquiry to a customer before creating a quotation.';
      return;
    }

    const datePart = new Date().toISOString().slice(0, 10).replaceAll('-', '');

    this.quotationFormEnquiry = enquiry;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.quotationForm = {
      quotationNumber: `QT-${datePart}-${enquiry.id}`,
      productsQuoted: enquiry.productsRequired,
      totalAmount: 0,
      currency: 'INR',
      notes: '',
      lineItems: this.createQuotationLineItems(enquiry.productItems),
    };
  }

  updateLineItemAmount(index: number, field: 'unitPrice' | 'lineTotal', value: number): void {
    this.quotationForm.lineItems[index][field] = value;
    this.syncTotalAmountFromLineItems();
  }

  private createQuotationLineItems(productItems: AdminEnquiryProductItem[] = []): QuotationFormLineItem[] {
    return productItems.map((item) => ({
      productName: item.productName,
      color: item.color,
      size: item.size,
      quantity: item.quantity,
      unitPrice: 0,
      lineTotal: 0,
    }));
  }

  private syncTotalAmountFromLineItems(): void {
    const totalAmount = this.quotationForm.lineItems
      .reduce((total, item) => total + Number(item.lineTotal || 0), 0);

    if (totalAmount > 0) {
      this.quotationForm.totalAmount = totalAmount;
    }
  }

  closeQuotationForm(): void {
    this.quotationFormEnquiry = null;
    this.isCreatingQuotation = false;
  }

  createQuotation(): void {
    if (!this.quotationFormEnquiry?.customerId) {
      this.actionErrorMessage = 'Customer is required before creating a quotation.';
      return;
    }

    if (
      !this.quotationForm.quotationNumber ||
      !this.quotationForm.productsQuoted ||
      this.quotationForm.totalAmount <= 0
    ) {
      this.actionErrorMessage = 'Quotation number, products quoted, and total amount are required.';
      return;
    }

    const request: CreateAdminQuotationRequest = {
      customerId: this.quotationFormEnquiry.customerId,
      enquiryId: this.quotationFormEnquiry.id,
      quotationNumber: this.quotationForm.quotationNumber,
      productsQuoted: this.quotationForm.productsQuoted,
      lineItems: this.quotationForm.lineItems,
      totalAmount: this.quotationForm.totalAmount,
      currency: this.quotationForm.currency,
      status: 'SENT',
      notes: this.quotationForm.notes,
    };

    this.isCreatingQuotation = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.createQuotation(request).subscribe({
      next: (quotation) => {
        if (this.quotationFormEnquiry) {
          this.quotationFormEnquiry.status = 'QUOTED';
        }

        this.successMessage = `Quotation ${quotation.quotationNumber} created successfully.`;
        this.closeQuotationForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to create quotation.');
        this.isCreatingQuotation = false;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  exportEnquiriesCsv(): void {
    if (this.enquiries.length === 0) {
      return;
    }

    const rows = [
      ['Enquiry Number', 'Company', 'Buyer Name', 'Email', 'Phone', 'Company Type', 'Status', 'Products Required', 'Submitted Date'],
      ...this.enquiries.map((enquiry) => [
        `MJAV-ENQ-${enquiry.id}`,
        enquiry.companyName,
        enquiry.fullName,
        enquiry.emailAddress,
        enquiry.phoneNumber,
        enquiry.companyType,
        this.formatStatus(enquiry.status),
        enquiry.productsRequired,
        this.formatDate(enquiry.createdAt),
      ]),
    ];

    this.downloadCsv(rows, `mjav-enquiries-${this.getTodayFilePart()}.csv`);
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

  private upsertEnquiry(updatedEnquiry: AdminEnquiry): void {
    const enquiryIndex = this.enquiries.findIndex((enquiry) => enquiry.id === updatedEnquiry.id);

    if (enquiryIndex >= 0) {
      this.enquiries[enquiryIndex] = updatedEnquiry;
      return;
    }

    this.enquiries = [updatedEnquiry, ...this.enquiries];
  }
}
