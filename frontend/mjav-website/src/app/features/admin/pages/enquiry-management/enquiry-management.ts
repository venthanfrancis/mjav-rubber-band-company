import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminEnquiry, AdminService } from '../../../../core/services/admin';
import { EnquiryService, EnquiryStatus } from '../../../../core/services/enquiry';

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
  selectedEnquiry: AdminEnquiry | null = null;
  statusOptions: EnquiryStatus[] = ['NEW', 'IN_REVIEW', 'QUOTED', 'CONVERTED_TO_ORDER', 'CLOSED'];

  constructor(
    private adminService: AdminService,
    private enquiryService: EnquiryService,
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
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.enquiryService.convertEnquiryToCustomer(enquiry.id).subscribe({
      next: (customer) => {
        enquiry.customerId = customer.id;

        if (this.selectedEnquiry?.id === enquiry.id) {
          this.selectedEnquiry = {
            ...enquiry,
            customerId: customer.id
          };
        }

        this.successMessage = `Customer account created for ${customer.companyName}.`;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = error.error?.message || 'Unable to create customer from enquiry.';
        this.changeDetectorRef.detectChanges();
      }
    });
  }
}
