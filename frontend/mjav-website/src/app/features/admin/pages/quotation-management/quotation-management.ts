import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminQuotation,
  AdminService,
  CreateAdminOrderRequest,
  CreateAdminQuotationLineItemRequest,
  CreateAdminQuotationRequest,
} from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-quotation-management',
  imports: [],
  templateUrl: './quotation-management.html',
  styleUrl: './quotation-management.css',
})
export class QuotationManagement implements OnInit {
  quotations: AdminQuotation[] = [];
  expandedQuotationIds = new Set<number>();
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  orderFormQuotation: AdminQuotation | null = null;
  editFormQuotation: AdminQuotation | null = null;
  isCreatingOrder = false;
  isSavingQuotation = false;
  orderForm = {
    orderNumber: '',
    productsOrdered: '',
    totalAmount: 0,
    currency: 'CAD',
    deliveryNotes: '',
  };
  quotationForm: CreateAdminQuotationRequest = this.createEmptyQuotationForm();
  statusOptions = ['DRAFT', 'SENT', 'ACCEPTED', 'REJECTED', 'EXPIRED'];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getAllQuotations().subscribe({
      next: (quotations) => {
        this.quotations = quotations;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load quotations.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  updateStatus(quotation: AdminQuotation, status: string): void {
    this.adminService.updateQuotationStatus(quotation.id, status).subscribe({
      next: (updatedQuotation) => {
        quotation.status = updatedQuotation.status;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to update quotation status.';
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  openOrderForm(quotation: AdminQuotation): void {
    if (!quotation.customerId) {
      this.actionErrorMessage = 'Customer is required before creating an order.';
      return;
    }

    const datePart = new Date().toISOString().slice(0, 10).replaceAll('-', '');

    this.orderFormQuotation = quotation;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.orderForm = {
      orderNumber: `ORD-${datePart}-${quotation.id}`,
      productsOrdered: quotation.productsQuoted,
      totalAmount: quotation.totalAmount,
      currency: quotation.currency,
      deliveryNotes: '',
    };
  }

  closeOrderForm(): void {
    this.orderFormQuotation = null;
    this.isCreatingOrder = false;
  }

  openEditForm(quotation: AdminQuotation): void {
    this.editFormQuotation = quotation;
    this.orderFormQuotation = null;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.quotationForm = {
      customerId: quotation.customerId,
      enquiryId: quotation.enquiryId ?? undefined,
      quotationNumber: quotation.quotationNumber,
      productsQuoted: quotation.productsQuoted,
      lineItems: quotation.lineItems?.map((item) => ({
        productName: item.productName,
        color: item.color,
        size: item.size,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        lineTotal: item.lineTotal,
      })),
      totalAmount: quotation.totalAmount,
      currency: quotation.currency,
      status: quotation.status,
      notes: quotation.notes || '',
    };
  }

  closeEditForm(): void {
    this.editFormQuotation = null;
    this.isSavingQuotation = false;
    this.quotationForm = this.createEmptyQuotationForm();
  }

  updateQuotationLineItemAmount(index: number, field: 'unitPrice' | 'lineTotal', value: number): void {
    const lineItems = this.quotationForm.lineItems ?? [];
    lineItems[index][field] = value;

    const totalAmount = lineItems.reduce((total, item) => total + Number(item.lineTotal || 0), 0);

    if (totalAmount > 0) {
      this.quotationForm.totalAmount = totalAmount;
    }
  }

  saveQuotation(): void {
    if (!this.editFormQuotation) {
      this.actionErrorMessage = 'Quotation is required before saving.';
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

    this.isSavingQuotation = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.updateQuotation(this.editFormQuotation.id, this.quotationForm).subscribe({
      next: (quotation) => {
        this.upsertQuotation(quotation);
        this.successMessage = `Quotation ${quotation.quotationNumber} updated successfully.`;
        this.closeEditForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update quotation.');
        this.isSavingQuotation = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  createOrder(): void {
    if (!this.orderFormQuotation) {
      this.actionErrorMessage = 'Quotation is required before creating an order.';
      return;
    }

    if (
      !this.orderForm.orderNumber ||
      !this.orderForm.productsOrdered ||
      this.orderForm.totalAmount <= 0
    ) {
      this.actionErrorMessage = 'Order number, products ordered, and total amount are required.';
      return;
    }

    const request: CreateAdminOrderRequest = {
      customerId: this.orderFormQuotation.customerId,
      quotationId: this.orderFormQuotation.id,
      orderNumber: this.orderForm.orderNumber,
      productsOrdered: this.orderForm.productsOrdered,
      lineItems: this.orderFormQuotation.lineItems?.map((item) => ({
        productName: item.productName,
        color: item.color,
        size: item.size,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        lineTotal: item.lineTotal,
      })),
      totalAmount: this.orderForm.totalAmount,
      currency: this.orderForm.currency,
      status: 'CONFIRMED',
      deliveryNotes: this.orderForm.deliveryNotes,
    };

    this.isCreatingOrder = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.createOrder(request).subscribe({
      next: (order) => {
        const quotation = this.orderFormQuotation;

        if (!quotation) {
          return;
        }

        this.adminService.updateQuotationStatus(quotation.id, 'ACCEPTED').subscribe({
          next: (updatedQuotation) => {
            quotation.status = updatedQuotation.status;
            this.successMessage = `Order ${order.orderNumber} created successfully.`;
            this.closeOrderForm();
            this.changeDetectorRef.detectChanges();
          },
          error: () => {
            quotation.status = 'ACCEPTED';
            this.successMessage = `Order ${order.orderNumber} created successfully.`;
            this.actionErrorMessage = 'Order was created, but quotation status could not be updated.';
            this.closeOrderForm();
            this.changeDetectorRef.detectChanges();
          }
        });
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to create order.');
        this.isCreatingOrder = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatEnquiryNumber(enquiryId: number | null): string {
    if (enquiryId === null) {
      return 'Not linked';
    }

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

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  hasLineItems(quotation: AdminQuotation): boolean {
    return quotation.lineItems?.length > 0;
  }

  toggleQuotationDetails(quotation: AdminQuotation): void {
    if (this.expandedQuotationIds.has(quotation.id)) {
      this.expandedQuotationIds.delete(quotation.id);
      return;
    }

    this.expandedQuotationIds.add(quotation.id);
  }

  isQuotationExpanded(quotation: AdminQuotation): boolean {
    return this.expandedQuotationIds.has(quotation.id);
  }

  getStatusClass(status: string): string {
    if (status === 'DRAFT') {
      return 'status-draft';
    }

    if (status === 'SENT') {
      return 'status-sent';
    }

    if (status === 'ACCEPTED') {
      return 'status-accepted';
    }

    return 'status-closed';
  }

  private createEmptyQuotationForm(): CreateAdminQuotationRequest {
    return {
      customerId: 0,
      quotationNumber: '',
      productsQuoted: '',
      lineItems: [] as CreateAdminQuotationLineItemRequest[],
      totalAmount: 0,
      currency: 'CAD',
      status: 'SENT',
      notes: '',
    };
  }

  private upsertQuotation(quotation: AdminQuotation): void {
    const existingIndex = this.quotations.findIndex(
      (existingQuotation) => existingQuotation.id === quotation.id
    );

    if (existingIndex >= 0) {
      this.quotations[existingIndex] = quotation;
      return;
    }

    this.quotations = [quotation, ...this.quotations];
  }
}
