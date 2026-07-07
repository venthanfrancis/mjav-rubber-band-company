import { Component } from '@angular/core';

@Component({
  selector: 'app-support-messages',
  imports: [],
  templateUrl: './support-messages.html',
  styleUrl: './support-messages.css',
})
export class SupportMessages {
  messages = [
    {
      subject: 'Quotation quantity update',
      category: 'Quotation',
      date: 'July 01, 2026',
      sender: 'MJAV Support',
      message: 'We can update the quote quantity to 2.5 tons. Revised pricing will be shared shortly.',
      status: 'Open',
      statusClass: 'status-open'
    },
    {
      subject: 'Delivery schedule request',
      category: 'Order',
      date: 'June 27, 2026',
      sender: 'Customer',
      message: 'Please confirm the expected delivery week for order MJAV-ORD-1180.',
      status: 'Replied',
      statusClass: 'status-replied'
    },
    {
      subject: 'Invoice copy needed',
      category: 'Invoice',
      date: 'June 15, 2026',
      sender: 'Customer',
      message: 'Please share a copy of invoice MJAV-INV-0875 for our accounting team.',
      status: 'Closed',
      statusClass: 'status-closed'
    }
  ];
}