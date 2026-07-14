import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminProduct, AdminProductRequest, AdminService } from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-product-management',
  imports: [],
  templateUrl: './product-management.html',
  styleUrl: './product-management.css',
})
export class ProductManagement implements OnInit {
  products: AdminProduct[] = [];
  expandedProductIds = new Set<number>();
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  selectedProduct: AdminProduct | null = null;
  isProductFormOpen = false;
  isSavingProduct = false;
  productForm: AdminProductRequest = this.createEmptyProductForm();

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

  openCreateForm(): void {
    this.selectedProduct = null;
    this.productForm = this.createEmptyProductForm();
    this.isProductFormOpen = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
  }

  openEditForm(product: AdminProduct): void {
    this.selectedProduct = product;
    this.isProductFormOpen = true;
    this.productForm = {
      productName: product.productName,
      slug: product.slug,
      description: product.description,
      availableColors: product.availableColors || '',
      availableSizes: product.availableSizes || '',
      bestFor: product.bestFor || '',
      imageUrl: product.imageUrl || '',
      active: product.active,
    };
    this.successMessage = '';
    this.actionErrorMessage = '';
  }

  closeProductForm(): void {
    this.selectedProduct = null;
    this.isProductFormOpen = false;
    this.productForm = this.createEmptyProductForm();
    this.isSavingProduct = false;
  }

  saveProduct(): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    if (!this.productForm.productName.trim() || !this.productForm.slug.trim() || !this.productForm.description.trim()) {
      this.actionErrorMessage = 'Product name, slug, and description are required.';
      return;
    }

    this.isSavingProduct = true;

    const request = {
      ...this.productForm,
      slug: this.productForm.slug.trim().toLowerCase(),
    };

    const saveRequest = this.selectedProduct
      ? this.adminService.updateProduct(this.selectedProduct.id, request)
      : this.adminService.createProduct(request);

    saveRequest.subscribe({
      next: (savedProduct) => {
        this.upsertProduct(savedProduct);
        this.successMessage = this.selectedProduct
          ? `${savedProduct.productName} updated successfully.`
          : `${savedProduct.productName} created successfully.`;
        this.closeProductForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to save product.');
        this.isSavingProduct = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  toggleProductStatus(product: AdminProduct): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.updateProductStatus(product.id, !product.active).subscribe({
      next: (updatedProduct) => {
        this.upsertProduct(updatedProduct);
        this.successMessage = `${updatedProduct.productName} marked as ${this.getStatusLabel(updatedProduct.active)}.`;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.actionErrorMessage = 'Unable to update product status.';
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  getStatusLabel(active: boolean): string {
    return active ? 'Active' : 'Inactive';
  }

  getStatusClass(active: boolean): string {
    return active ? 'status-active' : 'status-inactive';
  }

  getFormTitle(): string {
    return this.selectedProduct ? 'Edit Product' : 'Add Product';
  }

  toggleProductDetails(product: AdminProduct): void {
    if (this.expandedProductIds.has(product.id)) {
      this.expandedProductIds.delete(product.id);
      return;
    }

    this.expandedProductIds.add(product.id);
  }

  isProductExpanded(product: AdminProduct): boolean {
    return this.expandedProductIds.has(product.id);
  }

  private createEmptyProductForm(): AdminProductRequest {
    return {
      productName: '',
      slug: '',
      description: '',
      availableColors: '',
      availableSizes: '',
      bestFor: '',
      imageUrl: '',
      active: true,
    };
  }

  private upsertProduct(product: AdminProduct): void {
    const existingIndex = this.products.findIndex((existingProduct) => existingProduct.id === product.id);

    if (existingIndex >= 0) {
      this.products[existingIndex] = product;
      return;
    }

    this.products = [product, ...this.products];
  }
}
