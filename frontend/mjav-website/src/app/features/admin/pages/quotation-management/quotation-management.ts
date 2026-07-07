import { Component } from '@angular/core';

@Component({
  selector: 'app-quotation-management',
  imports: [],
  templateUrl: './quotation-management.html',
  styleUrl: './quotation-management.css',
})
export class QuotationManagement {
  quotations = [
    {
      quoteNo: 'MJAV-QT-1024',
      enquiryNo: 'MJAV-ENQ-1008',
      company: 'Maple Wholesale Supplies Inc.',
      product: 'Natural Rubber Bands',
      quantity: '2 tons',
      amount: '$8,400 CAD',
      validUntil: 'July 20, 2026',
      status: 'Draft',
      statusClass: 'status-draft'
    },
    {
      quoteNo: 'MJAV-QT-1019',
      enquiryNo: 'MJAV-ENQ-1007',
      company: 'Ontario Packaging Distributors',
      product: 'Color Rubber Bands',
      quantity: '1.5 tons',
      amount: '$6,250 CAD',
      validUntil: 'July 12, 2026',
      status: 'Sent',
      statusClass: 'status-sent'
    },
    {
      quoteNo: 'MJAV-QT-1007',
      enquiryNo: 'MJAV-ENQ-1006',
      company: 'NorthLine Industrial Supply',
      product: 'Heavy Duty Rubber Bands',
      quantity: '3 tons',
      amount: '$13,900 CAD',
      validUntil: 'June 30, 2026',
      status: 'Accepted',
      statusClass: 'status-accepted'
    }
  ];
}