import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-customer-dashboard',
  imports: [RouterLink],
  templateUrl: './customer-dashboard.html',
  styleUrl: './customer-dashboard.css',
})
export class CustomerDashboard {
  summaryCards = [
    { label: 'My Enquiries', value: '3', note: '2 waiting for review' },
    { label: 'Quotations', value: '2', note: '1 ready to confirm' },
    { label: 'Orders', value: '4', note: '1 currently in progress' },
    { label: 'Invoices', value: '1', note: 'Payment pending' },
  ];

  recentActivities = [
    { title: 'Quotation MJAV-QT-1024 received', details: 'Bulk natural rubber bands, wholesale quantity', status: 'Review', statusClass: 'status-review' },
    { title: 'Order MJAV-ORD-1180 updated', details: 'Production status changed to processing', status: 'Processing', statusClass: 'status-progress' },
    { title: 'Invoice MJAV-INV-0901 generated', details: 'Invoice available for confirmed order', status: 'Pending', statusClass: 'status-pending' },
  ];
}