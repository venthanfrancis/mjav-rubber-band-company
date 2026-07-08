import { ChangeDetectorRef, Component } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CreateEnquiryRequest, EnquiryService } from '../../../../core/services/enquiry';

@Component({
  selector: 'app-enquiry',
  imports: [ReactiveFormsModule],
  templateUrl: './enquiry.html',
  styleUrl: './enquiry.css',
})
export class Enquiry {
  enquiryForm;
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  products = [
    'DC Rubber Band',
    'Natural Rubber Band',
    'Center Line Rubber Band',
    'White Rubber Band',
    'Pure Rubber Band',
    'Red Rubber Band',
    'Plain Rubber Band',
    'Silky Rubber Band'
  ];

  colors = ['Natural', 'Red', 'White', 'Amber', 'Mixed', 'Custom'];
  sizes = ['Small', 'Medium', 'Large', 'Custom bulk sizes'];

  constructor(
    private formBuilder: FormBuilder,
    private enquiryService: EnquiryService,
    private changeDetectorRef: ChangeDetectorRef
  ) {
    this.enquiryForm = this.formBuilder.group({
      fullName: ['', Validators.required],
      companyName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', Validators.required],
      companyType: ['Wholesaler', Validators.required],
      productItems: this.formBuilder.array([this.createProductItem()]),
      message: ['', Validators.required],
    });
  }

  get productItems(): FormArray {
    return this.enquiryForm.get('productItems') as FormArray;
  }

  addProduct(): void {
    this.productItems.push(this.createProductItem());
  }

  removeProduct(index: number): void {
    if (this.productItems.length === 1) {
      return;
    }

    this.productItems.removeAt(index);
  }

  onSubmit(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (this.enquiryForm.invalid) {
      this.enquiryForm.markAllAsTouched();
      return;
    }

    const formValue = this.enquiryForm.value;

    const productsRequired = (formValue.productItems ?? [])
      .map((item: any) => `${item.productName} - ${item.color} - ${item.size} - ${item.quantity}`)
      .join('; ');

    const request: CreateEnquiryRequest = {
      fullName: formValue.fullName ?? '',
      companyName: formValue.companyName ?? '',
      emailAddress: formValue.email ?? '',
      phoneNumber: formValue.phone ?? '',
      companyType: formValue.companyType ?? '',
      productsRequired,
      message: formValue.message ?? ''
    };

    this.isSubmitting = true;

    this.enquiryService.createEnquiry(request).subscribe({
      next: () => {
        this.successMessage = 'Your enquiry has been submitted successfully.';
        this.isSubmitting = false;
        this.enquiryForm.reset({
          companyType: 'Wholesaler',
          message: ''
        });
        this.productItems.clear();
        this.productItems.push(this.createProductItem());
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to submit enquiry. Please try again.';
        this.isSubmitting = false;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  private createProductItem() {
    return this.formBuilder.group({
      productName: ['Natural Rubber Band', Validators.required],
      color: ['Natural', Validators.required],
      size: ['Large', Validators.required],
      quantity: ['', Validators.required]
    });
  }
}