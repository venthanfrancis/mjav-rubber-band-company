import { Component } from '@angular/core';

@Component({
  selector: 'app-customer-management',
  imports: [],
  templateUrl: './customer-management.html',
  styleUrl: './customer-management.css',
})
export class CustomerManagement {
  customers = [
    {
      code: 'MJAV-CUS-1001',
      company: 'Maple Wholesale Supplies Inc.',
      contact: 'Arun Kumar',
      email: 'customer@mjav.ca',
      type: 'Wholesale Customer',
      enquiries: 6,
      orders: 4,
      status: 'Active',
      statusClass: 'status-active'
    },
    {
      code: 'MJAV-CUS-1002',
      company: 'Ontario Packaging Distributors',
      contact: 'Sarah Williams',
      email: 'orders@ontariopackaging.ca',
      type: 'Distributor',
      enquiries: 4,
      orders: 2,
      status: 'Active',
      statusClass: 'status-active'
    },
    {
      code: 'MJAV-CUS-1003',
      company: 'NorthLine Industrial Supply',
      contact: 'Michael Chen',
      email: 'purchasing@northline.ca',
      type: 'Industrial Buyer',
      enquiries: 2,
      orders: 1,
      status: 'Pending Setup',
      statusClass: 'status-pending'
    }
  ];
}