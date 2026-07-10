import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminProduct, AdminService } from '../../../../core/services/admin';

@Component({
  selector: 'app-product-management',
  imports: [],
  templateUrl: './product-management.html',
  styleUrl: './product-management.css',
})
export class ProductManagement implements OnInit {
  products: AdminProduct[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getAllProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load products.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatProductCode(productId: number): string {
    return `MJAV-PROD-${productId.toString().padStart(3, '0')}`;
  }

  getStatusLabel(active: boolean): string {
    return active ? 'Active' : 'Inactive';
  }

  getStatusClass(active: boolean): string {
    return active ? 'status-active' : 'status-inactive';
  }
}
