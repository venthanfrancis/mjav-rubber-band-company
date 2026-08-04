import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminCustomer,
  AdminCustomerHistory,
  AdminService,
  UpdateAdminCustomerRequest,
} from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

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
  isCustomerFormOpen = false;
  isSavingCustomer = false;
  updatingStatusCustomerId: number | null = null;
  errorMessage = '';
  historyErrorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  customerForm: UpdateAdminCustomerRequest = this.createEmptyCustomerForm();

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

  openCustomerForm(customer: AdminCustomer): void {
    this.selectedCustomer = customer;
    this.isCustomerFormOpen = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.customerForm = {
      companyName: customer.companyName,
      companyType: customer.companyType,
      phone: customer.phone || '',
    };
  }

  closeCustomerForm(): void {
    this.isCustomerFormOpen = false;
    this.isSavingCustomer = false;
    this.customerForm = this.createEmptyCustomerForm();
  }

  saveCustomer(): void {
    if (!this.selectedCustomer) {
      this.actionErrorMessage = 'Select a customer before saving.';
      return;
    }

    this.successMessage = '';
    this.actionErrorMessage = '';

    if (!this.customerForm.companyName.trim() || !this.customerForm.companyType.trim()) {
      this.actionErrorMessage = 'Company name and company type are required.';
      return;
    }

    this.isSavingCustomer = true;

    this.adminService.updateCustomer(this.selectedCustomer.customerId, {
      companyName: this.customerForm.companyName.trim(),
      companyType: this.customerForm.companyType.trim(),
      phone: this.customerForm.phone.trim(),
    }).subscribe({
      next: (customer) => {
        this.upsertCustomer(customer);
        this.selectedCustomer = customer;
        this.successMessage = `${customer.companyName} updated successfully.`;
        this.closeCustomerForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update customer.');
        this.isSavingCustomer = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  toggleCustomerStatus(customer: AdminCustomer): void {
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.updatingStatusCustomerId = customer.customerId;

    this.adminService.updateCustomerStatus(customer.customerId, !customer.active).subscribe({
      next: (updatedCustomer) => {
        this.upsertCustomer(updatedCustomer);

        if (this.selectedCustomer?.customerId === updatedCustomer.customerId) {
          this.selectedCustomer = updatedCustomer;
        }

        this.successMessage = `${updatedCustomer.companyName} marked as ${this.getStatusLabel(updatedCustomer.active)}.`;
        this.updatingStatusCustomerId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update customer status.');
        this.updatingStatusCustomerId = null;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  isUpdatingStatus(customer: AdminCustomer): boolean {
    return this.updatingStatusCustomerId === customer.customerId;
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
    return `${currency} ${amount.toLocaleString('en-IN')}`;
  }

  private createEmptyCustomerForm(): UpdateAdminCustomerRequest {
    return {
      companyName: '',
      companyType: 'Wholesaler',
      phone: '',
    };
  }

  private upsertCustomer(customer: AdminCustomer): void {
    const existingIndex = this.customers.findIndex(
      (existingCustomer) => existingCustomer.customerId === customer.customerId
    );

    if (existingIndex >= 0) {
      this.customers[existingIndex] = customer;
      return;
    }

    this.customers = [customer, ...this.customers];
  }
}
