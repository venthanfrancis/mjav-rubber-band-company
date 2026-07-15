import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  CustomerProfile,
  CustomerService,
  UpdateCustomerProfileRequest,
} from '../../../../core/services/customer';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-my-profile',
  imports: [FormsModule],
  templateUrl: './my-profile.html',
  styleUrl: './my-profile.css',
})
export class MyProfile implements OnInit {
  customer?: CustomerProfile;
  isLoading = true;
  isEditing = false;
  isSaving = false;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  profileForm: UpdateCustomerProfileRequest = this.createEmptyProfileForm();

  businessDetails = [
    { label: 'Buying Type', value: 'Tons-based wholesale orders' },
    { label: 'Preferred Products', value: 'Natural Rubber Bands, Color Rubber Bands' },
    { label: 'Order Frequency', value: 'Monthly / Repeat supply' },
    { label: 'Packaging Need', value: 'Bulk cartons for distribution' },
  ];

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.customerService.getMyProfile().subscribe({
      next: (profile) => {
        this.customer = profile;
        this.profileForm = this.mapProfileToForm(profile);
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load customer profile.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  openEditForm(): void {
    if (!this.customer) {
      return;
    }

    this.profileForm = this.mapProfileToForm(this.customer);
    this.isEditing = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
  }

  closeEditForm(): void {
    this.isEditing = false;
    this.isSaving = false;

    if (this.customer) {
      this.profileForm = this.mapProfileToForm(this.customer);
    }
  }

  saveProfile(): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    if (!this.profileForm.companyName.trim() || !this.profileForm.companyType.trim()) {
      this.actionErrorMessage = 'Company name and company type are required.';
      return;
    }

    const request: UpdateCustomerProfileRequest = {
      companyName: this.profileForm.companyName.trim(),
      companyType: this.profileForm.companyType.trim(),
      phone: this.profileForm.phone.trim(),
      addressLine1: this.profileForm.addressLine1.trim(),
      addressLine2: this.profileForm.addressLine2.trim(),
      city: this.profileForm.city.trim(),
      province: this.profileForm.province.trim(),
      postalCode: this.profileForm.postalCode.trim(),
      country: this.profileForm.country.trim(),
    };

    this.isSaving = true;

    this.customerService.updateMyProfile(request).subscribe({
      next: (updatedProfile) => {
        this.customer = updatedProfile;
        this.profileForm = this.mapProfileToForm(updatedProfile);
        this.successMessage = 'Profile updated successfully.';
        this.closeEditForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update profile.');
        this.isSaving = false;
        this.changeDetectorRef.detectChanges();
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

  private createEmptyProfileForm(): UpdateCustomerProfileRequest {
    return {
      companyName: '',
      companyType: '',
      phone: '',
      addressLine1: '',
      addressLine2: '',
      city: '',
      province: '',
      postalCode: '',
      country: '',
    };
  }

  private mapProfileToForm(profile: CustomerProfile): UpdateCustomerProfileRequest {
    return {
      companyName: profile.companyName || '',
      companyType: profile.companyType || '',
      phone: profile.phone || '',
      addressLine1: profile.addressLine1 || '',
      addressLine2: profile.addressLine2 || '',
      city: profile.city || '',
      province: profile.province || '',
      postalCode: profile.postalCode || '',
      country: profile.country || '',
    };
  }
}
