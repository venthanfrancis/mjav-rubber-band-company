import { Component } from '@angular/core';

@Component({
  selector: 'app-reports',
  imports: [],
  templateUrl: './reports.html',
  styleUrl: './reports.css',
})
export class Reports {
  reportCards = [
    { label: 'Monthly Enquiries', value: '42', note: '+12% from last month' },
    { label: 'Monthly Quotations', value: '28', note: '7 pending approval' },
    { label: 'Monthly Orders', value: '19', note: '5 orders processing' },
    { label: 'Invoice Value', value: '$86.4K', note: 'Current month billing' },
  ];

  topProducts = [
    { name: 'Natural Rubber Bands', requests: 18, percentage: '42%' },
    { name: 'Color Rubber Bands', requests: 11, percentage: '26%' },
    { name: 'Heavy Duty Rubber Bands', requests: 8, percentage: '19%' },
    { name: 'Silky Rubber Bands', requests: 5, percentage: '13%' },
  ];

  recentReports = [
    {
      title: 'Monthly enquiry summary generated',
      details: 'Admin reviewed public and customer enquiry volume.',
      date: 'July 02, 2026'
    },
    {
      title: 'Invoice report exported',
      details: 'Payment status report prepared for accounting review.',
      date: 'July 01, 2026'
    },
    {
      title: 'Product demand report updated',
      details: 'Natural rubber bands remain the highest requested product.',
      date: 'June 30, 2026'
    }
  ];
}