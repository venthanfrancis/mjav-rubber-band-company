import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css',
})
export class AdminDashboard {
  summaryCards = [
    { label: 'Customers', value: '28', note: '6 active wholesale accounts' },
    { label: 'New Enquiries', value: '12', note: '4 waiting for review' },
    { label: 'Pending Quotes', value: '7', note: 'Need pricing confirmation' },
    { label: 'Active Orders', value: '15', note: '5 currently processing' },
    { label: 'Unpaid Invoices', value: '3', note: '$24,600 CAD outstanding' },
  ];

  recentActivities = [
    {
      title: 'New enquiry received',
      details: 'Maple Wholesale Supplies requested 2 tons of natural rubber bands.',
      time: 'Today, 10:30 AM',
      status: 'New',
      statusClass: 'status-new'
    },
    {
      title: 'Quotation sent',
      details: 'MJAV-QT-1024 was sent to customer@mjav.ca.',
      time: 'Yesterday, 3:45 PM',
      status: 'Sent',
      statusClass: 'status-sent'
    },
    {
      title: 'Order status updated',
      details: 'MJAV-ORD-1180 changed from pending to processing.',
      time: 'Yesterday, 11:15 AM',
      status: 'Processing',
      statusClass: 'status-processing'
    },
    {
      title: 'Invoice generated',
      details: 'MJAV-INV-0901 generated for confirmed wholesale order.',
      time: 'June 26, 2026',
      status: 'Invoice',
      statusClass: 'status-invoice'
    }
  ];
}