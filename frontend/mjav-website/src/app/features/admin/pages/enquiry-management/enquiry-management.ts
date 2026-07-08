import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { EnquiryResponse, EnquiryService } from '../../../../core/services/enquiry';

@Component({
  selector: 'app-enquiry-management',
  imports: [],
  templateUrl: './enquiry-management.html',
  styleUrl: './enquiry-management.css',
})
export class EnquiryManagement implements OnInit {
  enquiries: EnquiryResponse[] = [];
  isLoading = true;
  errorMessage = '';
  selectedEnquiry: EnquiryResponse | null = null;

  constructor(
    private enquiryService: EnquiryService,
    private changeDetectorRef: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.enquiryService.getEnquiries().subscribe({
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

  reviewEnquiry(enquiry: EnquiryResponse): void {
    this.selectedEnquiry = enquiry;
  }
}