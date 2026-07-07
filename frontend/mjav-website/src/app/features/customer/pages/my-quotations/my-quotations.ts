import { Component } from '@angular/core';

@Component({
  selector: 'app-my-quotations',
  imports: [],
  templateUrl: './my-quotations.html',
  styleUrl: './my-quotations.css',
})
export class MyQuotations {
  quotations = [
    {
      quoteNo: 'MJAV-QT-1024',
      enquiryNo: 'MJAV-ENQ-1008',
      product: 'Natural Rubber Bands',
      quantity: '2 tons',
      amount: '$8,400 CAD',
      validUntil: 'July 20, 2026',
      status: 'Ready to Confirm',
      statusClass: 'status-ready'
    },
    {
      quoteNo: 'MJAV-QT-1019',
      enquiryNo: 'MJAV-ENQ-1006',
      product: 'Color Rubber Bands',
      quantity: '1.5 tons',
      amount: '$6,250 CAD',
      validUntil: 'July 12, 2026',
      status: 'Pending Review',
      statusClass: 'status-pending'
    },
    {
      quoteNo: 'MJAV-QT-1007',
      enquiryNo: 'MJAV-ENQ-1002',
      product: 'Heavy Duty Rubber Bands',
      quantity: '3 tons',
      amount: '$13,900 CAD',
      validUntil: 'June 30, 2026',
      status: 'Converted to Order',
      statusClass: 'status-converted'
    }
  ];
}