import { Component, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CreateEnquiryRequest, EnquiryService } from '../core/services/enquiry';
import { ProductService } from '../core/services/product';
import { getApiErrorMessage } from '../core/utils/api-error';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './contact.html',
  styleUrl: './contact.css',
})
export class ContactComponent implements OnInit {
  contactForm;
  products = [
    'DC Rubber Band',
    'Natural Rubber Band',
    'Center Line Rubber Band',
    'White Rubber Band',
    'Pure Rubber Band',
    'Red Rubber Band',
    'Plain Rubber Band',
    'Silky Rubber Band',
  ];
  companyTypes = [
    'Wholesaler',
    'Distributor',
    'Packaging Business',
    'Industrial Buyer',
    'Manufacturing Unit',
  ];
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private formBuilder: FormBuilder,
    private enquiryService: EnquiryService,
    private productService: ProductService
  ) {
    this.contactForm = this.formBuilder.group({
      fullName: ['', Validators.required],
      companyName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', Validators.required],
      companyType: ['Wholesaler', Validators.required],
      productInterest: ['DC Rubber Band', Validators.required],
      quantityRequirement: ['', Validators.required],
      message: ['', Validators.required],
    });
  }

  ngOnInit(): void {
    this.productService.getProducts().subscribe({
      next: (products) => {
        const activeProductNames = products
          .filter((product) => product.active)
          .map((product) => product.productName);

        if (activeProductNames.length > 0) {
          this.products = activeProductNames;
          this.contactForm.patchValue({
            productInterest: activeProductNames[0],
          });
        }
      },
      error: () => {
        this.contactForm.patchValue({
          productInterest: this.products[0],
        });
      },
    });
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.contactForm.invalid) {
      this.contactForm.markAllAsTouched();
      return;
    }

    const formValue = this.contactForm.value;
    const productName = formValue.productInterest ?? '';
    const quantity = formValue.quantityRequirement ?? '';

    const request: CreateEnquiryRequest = {
      fullName: formValue.fullName ?? '',
      companyName: formValue.companyName ?? '',
      emailAddress: formValue.email ?? '',
      phoneNumber: formValue.phone ?? '',
      companyType: formValue.companyType ?? '',
      productsRequired: `${productName} - Custom - Custom - ${quantity}`,
      productItems: [
        {
          productName,
          color: 'Custom',
          size: 'Custom',
          quantity,
        },
      ],
      message: formValue.message ?? '',
    };

    this.isSubmitting = true;

    this.enquiryService.createEnquiry(request).subscribe({
      next: () => {
        this.successMessage = 'Your wholesale inquiry has been submitted successfully.';
        this.isSubmitting = false;
        this.contactForm.reset({
          companyType: 'Wholesaler',
          productInterest: 'DC Rubber Band',
        });
      },
      error: (error) => {
        this.errorMessage = getApiErrorMessage(
          error,
          'Unable to submit your inquiry right now. Please try again.'
        );
        this.isSubmitting = false;
      },
    });
  }
}
