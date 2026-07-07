import { Component } from '@angular/core';

@Component({
  selector: 'app-enquiry-management',
  imports: [],
  templateUrl: './enquiry-management.html',
  styleUrl: './enquiry-management.css',
})
export class EnquiryManagement {
  enquiries = [
    {
      enquiryNo: 'MJAV-ENQ-1008',
      company: 'Maple Wholesale Supplies Inc.',
      contact: 'Arun Kumar',
      product: 'Natural Rubber Bands',
      quantity: '2 tons',
      submittedDate: 'July 01, 2026',
      assignedTo: 'MJAV Admin',
      status: 'New',
      statusClass: 'status-new'
    },
    {
      enquiryNo: 'MJAV-ENQ-1007',
      company: 'Ontario Packaging Distributors',
      contact: 'Sarah Williams',
      product: 'Color Rubber Bands',
      quantity: '1.5 tons',
      submittedDate: 'June 29, 2026',
      assignedTo: 'Staff Review',
      status: 'Under Review',
      statusClass: 'status-review'
    },
    {
      enquiryNo: 'MJAV-ENQ-1006',
      company: 'NorthLine Industrial Supply',
      contact: 'Michael Chen',
      product: 'Heavy Duty Rubber Bands',
      quantity: '3 tons',
      submittedDate: 'June 24, 2026',
      assignedTo: 'MJAV Admin',
      status: 'Quote Ready',
      statusClass: 'status-ready'
    }
  ];
}