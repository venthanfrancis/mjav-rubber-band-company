import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminQuotation, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-quotation-management',
  imports: [],
  templateUrl: './quotation-management.html',
  styleUrl: './quotation-management.css',
})
export class QuotationManagement implements OnInit {
  quotations: AdminQuotation[] = [];
  isLoading = true;
  errorMessage = '';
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

  formatEnquiryNumber(enquiryId: number): string {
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
}
