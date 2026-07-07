import { Component } from '@angular/core';

@Component({
  selector: 'app-my-orders',
  imports: [],
  templateUrl: './my-orders.html',
  styleUrl: './my-orders.css',
})
export class MyOrders {
  orders = [
    {
      orderNo: 'MJAV-ORD-1180',
      quoteNo: 'MJAV-QT-1024',
      product: 'Natural Rubber Bands',
      quantity: '2 tons',
      orderDate: 'June 25, 2026',
      expectedDelivery: 'July 18, 2026',
      orderStatus: 'Processing',
      orderStatusClass: 'status-processing',
      invoiceStatus: 'Pending'
    },
    {
      orderNo: 'MJAV-ORD-1162',
      quoteNo: 'MJAV-QT-1007',
      product: 'Heavy Duty Rubber Bands',
      quantity: '3 tons',
      orderDate: 'June 05, 2026',
      expectedDelivery: 'June 28, 2026',
      orderStatus: 'Shipped',
      orderStatusClass: 'status-shipped',
      invoiceStatus: 'Generated'
    },
    {
      orderNo: 'MJAV-ORD-1128',
      quoteNo: 'MJAV-QT-0985',
      product: 'Color Rubber Bands',
      quantity: '1 ton',
      orderDate: 'May 14, 2026',
      expectedDelivery: 'June 01, 2026',
      orderStatus: 'Delivered',
      orderStatusClass: 'status-delivered',
      invoiceStatus: 'Paid'
    }
  ];
}