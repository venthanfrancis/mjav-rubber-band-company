import { Component } from '@angular/core';

@Component({
  selector: 'app-my-invoices',
  imports: [],
  templateUrl: './my-invoices.html',
  styleUrl: './my-invoices.css',
})
export class MyInvoices {
  invoices = [
    {
      invoiceNo: 'MJAV-INV-0901',
      orderNo: 'MJAV-ORD-1180',
      invoiceDate: 'June 26, 2026',
      dueDate: 'July 10, 2026',
      amount: '$8,400 CAD',
      paymentStatus: 'Pending',
      statusClass: 'status-pending'
    },
    {
      invoiceNo: 'MJAV-INV-0875',
      orderNo: 'MJAV-ORD-1162',
      invoiceDate: 'June 06, 2026',
      dueDate: 'June 20, 2026',
      amount: '$13,900 CAD',
      paymentStatus: 'Generated',
      statusClass: 'status-generated'
    },
    {
      invoiceNo: 'MJAV-INV-0838',
      orderNo: 'MJAV-ORD-1128',
      invoiceDate: 'May 15, 2026',
      dueDate: 'May 29, 2026',
      amount: '$4,150 CAD',
      paymentStatus: 'Paid',
      statusClass: 'status-paid'
    }
  ];
}