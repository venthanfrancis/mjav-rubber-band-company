import { Component, OnInit } from '@angular/core';
import { CustomerProfile, CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-my-profile',
  imports: [],
  templateUrl: './my-profile.html',
  styleUrl: './my-profile.css',
})
export class MyProfile implements OnInit {
  customer?: CustomerProfile;
  isLoading = true;
  errorMessage = '';

  businessDetails = [
    { label: 'Buying Type', value: 'Tons-based wholesale orders' },
    { label: 'Preferred Products', value: 'Natural Rubber Bands, Color Rubber Bands' },
    { label: 'Order Frequency', value: 'Monthly / Repeat supply' },
    { label: 'Packaging Need', value: 'Bulk cartons for distribution' },
  ];

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getMyProfile().subscribe({
      next: (profile) => {
        this.customer = profile;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load customer profile.';
        this.isLoading = false;
      },
    });
  }

  get customerCode(): string {
    return this.customer ? `MJAV-CUS-${this.customer.id}` : '';
  }

  get accountStatus(): string {
    return this.customer?.active ? 'Active' : 'Inactive';
  }

  get fullAddress(): string {
    if (!this.customer) {
      return '';
    }

    return [
      this.customer.addressLine1,
      this.customer.addressLine2,
      this.customer.city,
      this.customer.province,
      this.customer.postalCode,
      this.customer.country,
    ]
      .filter(Boolean)
      .join(', ');
  }
}
