import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminCustomer, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-customer-management',
  imports: [],
  templateUrl: './customer-management.html',
  styleUrl: './customer-management.css',
})
export class CustomerManagement implements OnInit {
  customers: AdminCustomer[] = [];
  selectedCustomer: AdminCustomer | null = null;
  isLoading = true;
  errorMessage = '';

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
  }

  closeCustomerDetails(): void {
    this.selectedCustomer = null;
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
}