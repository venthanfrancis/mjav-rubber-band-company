import { Component } from '@angular/core';

@Component({
  selector: 'app-product-management',
  imports: [],
  templateUrl: './product-management.html',
  styleUrl: './product-management.css',
})
export class ProductManagement {
  products = [
    {
      code: 'MJAV-PROD-001',
      name: 'DC Rubber Band',
      category: 'Wholesale Rubber Bands',
      colors: 'Natural, Red, Mixed',
      sizes: 'Medium, Large, Bulk custom sizes',
      minimumOrder: '1 ton',
      status: 'Active',
      statusClass: 'status-active'
    },
    {
      code: 'MJAV-PROD-002',
      name: 'Natural Rubber Band',
      category: 'Natural Rubber',
      colors: 'Natural',
      sizes: 'Small, Medium, Large',
      minimumOrder: '1 ton',
      status: 'Active',
      statusClass: 'status-active'
    },
    {
      code: 'MJAV-PROD-003',
      name: 'Center Line Rubber Band',
      category: 'Identification Bands',
      colors: 'Natural with color line',
      sizes: 'Medium, Large',
      minimumOrder: '1 ton',
      status: 'Active',
      statusClass: 'status-active'
    },
    {
      code: 'MJAV-PROD-004',
      name: 'White Rubber Band',
      category: 'Color Rubber Bands',
      colors: 'White',
      sizes: 'Medium, Large, Custom',
      minimumOrder: '1 ton',
      status: 'Limited',
      statusClass: 'status-limited'
    },
    {
      code: 'MJAV-PROD-005',
      name: 'Silky Rubber Band',
      category: 'Premium Bands',
      colors: 'Natural, Red, White',
      sizes: 'Medium, Large',
      minimumOrder: '2 tons',
      status: 'Active',
      statusClass: 'status-active'
    }
  ];
}