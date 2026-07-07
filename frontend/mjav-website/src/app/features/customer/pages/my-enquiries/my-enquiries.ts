import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-my-enquiries',
  imports: [RouterLink],
  templateUrl: './my-enquiries.html',
  styleUrl: './my-enquiries.css',
})
export class MyEnquiries {
  enquiries = [
    {
      enquiryNo: 'MJAV-ENQ-1008',
      product: 'Natural Rubber Bands',
      quantity: '2 tons',
      submittedDate: 'June 18, 2026',
      status: 'Under Review',
      statusClass: 'status-review',
      response: 'Admin is checking available sizes and bulk pricing.'
    },
    {
      enquiryNo: 'MJAV-ENQ-1006',
      product: 'Color Rubber Bands',
      quantity: '1.5 tons',
      submittedDate: 'June 10, 2026',
      status: 'Quotation Sent',
      statusClass: 'status-sent',
      response: 'Quotation is available in your quotations page.'
    },
    {
      enquiryNo: 'MJAV-ENQ-1002',
      product: 'Heavy Duty Rubber Bands',
      quantity: '3 tons',
      submittedDate: 'May 28, 2026',
      status: 'Closed',
      statusClass: 'status-closed',
      response: 'Order was confirmed and moved to processing.'
    }
  ];
}