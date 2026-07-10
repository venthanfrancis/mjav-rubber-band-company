import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-customer-dashboard',
  imports: [RouterLink],
  templateUrl: './customer-dashboard.html',
  styleUrl: './customer-dashboard.css',
})
export class CustomerDashboard implements OnInit {
  isLoading = true;
  errorMessage = '';
  summaryCards: { label: string; value: string; note: string }[] = [];

  recentActivities = [
    { title: 'Quotation MJAV-QT-1024 received', details: 'Bulk natural rubber bands, wholesale quantity', status: 'Review', statusClass: 'status-review' },
    { title: 'Order MJAV-ORD-1180 updated', details: 'Production status changed to processing', status: 'Processing', statusClass: 'status-progress' },
    { title: 'Invoice MJAV-INV-0901 generated', details: 'Invoice available for confirmed order', status: 'Pending', statusClass: 'status-pending' },
  ];

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    forkJoin({
      enquiries: this.customerService.getMyEnquiries(),
      quotations: this.customerService.getMyQuotations(),
      orders: this.customerService.getMyOrders(),
      invoices: this.customerService.getMyInvoices(),
      messages: this.customerService.getMyMessages(),
    }).subscribe({
      next: (data) => {
        this.summaryCards = [
          {
            label: 'My Enquiries',
            value: data.enquiries.length.toString(),
            note: 'Product requests sent to MJAV',
          },
          {
            label: 'Quotations',
            value: data.quotations.length.toString(),
            note: 'Quotes shared by MJAV',
          },
          {
            label: 'Orders',
            value: data.orders.length.toString(),
            note: 'Confirmed wholesale orders',
          },
          {
            label: 'Invoices',
            value: data.invoices.length.toString(),
            note: 'Invoices linked to your account',
          },
          {
            label: 'Support Messages',
            value: data.messages.length.toString(),
            note: 'Messages and support conversations',
          },
        ];

        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard data.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }
}
