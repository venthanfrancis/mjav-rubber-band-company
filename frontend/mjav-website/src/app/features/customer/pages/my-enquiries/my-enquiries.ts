import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CustomerEnquiry, CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-my-enquiries',
  imports: [RouterLink],
  templateUrl: './my-enquiries.html',
  styleUrl: './my-enquiries.css',
})
export class MyEnquiries implements OnInit {
  enquiries: CustomerEnquiry[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getMyEnquiries().subscribe({
      next: (enquiries) => {
        this.enquiries = enquiries;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load enquiries right now.';
        this.isLoading = false;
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
}
