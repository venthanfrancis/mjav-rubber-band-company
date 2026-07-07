import { Component } from '@angular/core';

@Component({
  selector: 'app-user-management',
  imports: [],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css',
})
export class UserManagement {
  users = [
    {
      name: 'MJAV Admin',
      email: 'admin@mjav.ca',
      role: 'ADMIN',
      linkedAccount: 'Internal admin account',
      status: 'Active',
      statusClass: 'status-active',
      lastLogin: 'July 02, 2026'
    },
    {
      name: 'MJAV Staff',
      email: 'staff@mjav.ca',
      role: 'STAFF',
      linkedAccount: 'Operations team',
      status: 'Active',
      statusClass: 'status-active',
      lastLogin: 'July 01, 2026'
    },
    {
      name: 'Arun Kumar',
      email: 'customer@mjav.ca',
      role: 'CUSTOMER',
      linkedAccount: 'Maple Wholesale Supplies Inc.',
      status: 'Active',
      statusClass: 'status-active',
      lastLogin: 'June 30, 2026'
    },
    {
      name: 'Sarah Williams',
      email: 'orders@ontariopackaging.ca',
      role: 'CUSTOMER',
      linkedAccount: 'Ontario Packaging Distributors',
      status: 'Pending Setup',
      statusClass: 'status-pending',
      lastLogin: 'Not logged in'
    }
  ];
}