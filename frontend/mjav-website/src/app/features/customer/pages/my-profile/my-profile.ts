import { Component } from '@angular/core';

@Component({
  selector: 'app-my-profile',
  imports: [],
  templateUrl: './my-profile.html',
  styleUrl: './my-profile.css',
})
export class MyProfile {
  customer = {
    companyName: 'Maple Wholesale Supplies Inc.',
    customerCode: 'MJAV-CUS-1001',
    accountType: 'Wholesale Customer',
    status: 'Active',
    contactPerson: 'Arun Kumar',
    email: 'customer@mjav.ca',
    phone: '+1 416 555 0198',
    address: '120 Industrial Road, Brampton, Ontario, Canada',
  };

  businessDetails = [
    { label: 'Buying Type', value: 'Tons-based wholesale orders' },
    { label: 'Preferred Products', value: 'Natural Rubber Bands, Color Rubber Bands' },
    { label: 'Order Frequency', value: 'Monthly / Repeat supply' },
    { label: 'Packaging Need', value: 'Bulk cartons for distribution' },
  ];
}