import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminCustomer, AdminCustomerHistory, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-customer-management',
  imports: [],
  templateUrl: './customer-management.html',
  styleUrl: './customer-management.css',
})
export class CustomerManagement implements OnInit {
  customers: AdminCustomer[] = [];
  selectedCustomer: AdminCustomer | null = null;
  selectedCustomerHistory: AdminCustomerHistory | null = null;
  isLoading = true;
  isHistoryLoading = false;
  errorMessage = '';
  historyErrorMessage = '';

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.adminService.getAllCustomers().subscribe({
      next: (customers) => {
        this.customers = customers;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load customers.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  viewCustomer(customer: AdminCustomer): void {
    this.selectedCustomer = customer;
    this.selectedCustomerHistory = null;
    this.historyErrorMessage = '';
    this.isHistoryLoading = true;

    this.adminService.getCustomerHistory(customer.customerId).subscribe({
      next: (history) => {
        this.selectedCustomerHistory = history;
        this.isHistoryLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.historyErrorMessage = 'Unable to load customer history.';
        this.isHistoryLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  closeCustomerDetails(): void {
    this.selectedCustomer = null;
    this.selectedCustomerHistory = null;
    this.historyErrorMessage = '';
    this.isHistoryLoading = false;
  }

  formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  getStatusLabel(active: boolean): string {
    return active ? 'Active' : 'Inactive';
  }

  getStatusClass(active: boolean): string {
    return active ? 'status-active' : 'status-inactive';
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  formatAmount(amount: number, currency: string): string {
    return `${currency} ${amount.toLocaleString('en-CA')}`;
  }
}
