import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CreateEnquiryRequest, EnquiryService } from '../../../../core/services/enquiry';
import { ProductService } from '../../../../core/services/product';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-enquiry',
  imports: [ReactiveFormsModule],
  templateUrl: './enquiry.html',
  styleUrl: './enquiry.css',
})
export class Enquiry implements OnInit {
  enquiryForm;
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  products: string[] = [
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
    private productService: ProductService,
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

  ngOnInit(): void {
    this.productService.getProducts().subscribe({
      next: (products) => {
        this.products = products.map((product) => product.productName);
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.changeDetectorRef.detectChanges();
      }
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

    const productItems = (formValue.productItems ?? [])
      .map((item: any) => ({
        productName: item.productName ?? '',
        color: item.color ?? '',
        size: item.size ?? '',
        quantity: item.quantity ?? ''
      }));

    const productsRequired = productItems
      .map((item) => `${item.productName} - ${item.color} - ${item.size} - ${item.quantity}`)
      .join('; ');

    const request: CreateEnquiryRequest = {
      fullName: formValue.fullName ?? '',
      companyName: formValue.companyName ?? '',
      emailAddress: formValue.email ?? '',
      phoneNumber: formValue.phone ?? '',
      companyType: formValue.companyType ?? '',
      productsRequired,
      productItems,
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
      error: (error) => {
        this.errorMessage = getApiErrorMessage(error, 'Unable to submit enquiry. Please try again.');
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
