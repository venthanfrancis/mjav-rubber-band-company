import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  CreateCustomerEnquiryProductItemRequest,
  CreateCustomerEnquiryRequest,
  CustomerEnquiry,
  CustomerService,
} from '../../../../core/services/customer';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-my-enquiries',
  imports: [],
  templateUrl: './my-enquiries.html',
  styleUrl: './my-enquiries.css',
})
export class MyEnquiries implements OnInit {
  enquiries: CustomerEnquiry[] = [];
  expandedEnquiryIds = new Set<number>();
  isLoading = true;
  isFormOpen = false;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  enquiryForm: CreateCustomerEnquiryRequest = this.createEmptyEnquiryForm();

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.customerService.getMyEnquiries().subscribe({
      next: (enquiries) => {
        this.enquiries = enquiries;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load enquiries right now.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  openEnquiryForm(): void {
    this.isFormOpen = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.enquiryForm = this.createEmptyEnquiryForm();
  }

  closeEnquiryForm(): void {
    this.isFormOpen = false;
    this.isSubmitting = false;
    this.enquiryForm = this.createEmptyEnquiryForm();
  }

  addProductItem(): void {
    this.enquiryForm.productItems.push(this.createEmptyProductItem());
  }

  removeProductItem(index: number): void {
    if (this.enquiryForm.productItems.length === 1) {
      this.actionErrorMessage = 'At least one product item is required.';
      return;
    }

    this.enquiryForm.productItems.splice(index, 1);
  }

  submitEnquiry(): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    if (!this.enquiryForm.productsRequired.trim()) {
      this.actionErrorMessage = 'Products required is required.';
      return;
    }

    const hasInvalidItem = this.enquiryForm.productItems.some(
      (item) =>
        !item.productName.trim() ||
        !item.color.trim() ||
        !item.size.trim() ||
        !item.quantity.trim()
    );

    if (hasInvalidItem) {
      this.actionErrorMessage = 'Each product item needs product, color, size, and quantity.';
      return;
    }

    const request: CreateCustomerEnquiryRequest = {
      productsRequired: this.enquiryForm.productsRequired.trim(),
      message: this.enquiryForm.message.trim(),
      productItems: this.enquiryForm.productItems.map((item) => ({
        productName: item.productName.trim(),
        color: item.color.trim(),
        size: item.size.trim(),
        quantity: item.quantity.trim(),
      })),
    };

    this.isSubmitting = true;

    this.customerService.createEnquiry(request).subscribe({
      next: (createdEnquiry) => {
        this.enquiries = [createdEnquiry, ...this.enquiries];
        this.successMessage = `${this.formatEnquiryNumber(createdEnquiry.id)} submitted successfully.`;
        this.closeEnquiryForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to submit enquiry right now.');
        this.isSubmitting = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatEnquiryNumber(id: number): string {
    return `MJAV-ENQ-${id.toString().padStart(4, '0')}`;
  }

  formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  hasProductItems(enquiry: CustomerEnquiry): boolean {
    return enquiry.productItems?.length > 0;
  }

  toggleEnquiryDetails(enquiry: CustomerEnquiry): void {
    if (this.expandedEnquiryIds.has(enquiry.id)) {
      this.expandedEnquiryIds.delete(enquiry.id);
      return;
    }

    this.expandedEnquiryIds.add(enquiry.id);
  }

  isEnquiryExpanded(enquiry: CustomerEnquiry): boolean {
    return this.expandedEnquiryIds.has(enquiry.id);
  }

  getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('sent') || normalizedStatus.includes('quoted')) {
      return 'status-sent';
    }

    if (normalizedStatus.includes('closed') || normalizedStatus.includes('completed')) {
      return 'status-closed';
    }

    return 'status-review';
  }

  private createEmptyEnquiryForm(): CreateCustomerEnquiryRequest {
    return {
      productsRequired: '',
      message: '',
      productItems: [this.createEmptyProductItem()],
    };
  }

  private createEmptyProductItem(): CreateCustomerEnquiryProductItemRequest {
    return {
      productName: '',
      color: '',
      size: '',
      quantity: '',
    };
  }
}
