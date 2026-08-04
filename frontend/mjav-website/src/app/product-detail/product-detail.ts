import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ProductResponse, ProductService } from '../core/services/product';
import { getProductImage } from '../core/utils/product-images';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.css'
})
export class ProductDetailComponent implements OnInit {
  protected product: ProductResponse | undefined;
  protected isLoading = true;
  protected errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private productService: ProductService,
    private changeDetectorRef: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug');

    if (!slug) {
      this.errorMessage = 'Product not found.';
      this.isLoading = false;
      return;
    }

    this.productService.getProductBySlug(slug).pipe(
      finalize(() => {
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      })
    ).subscribe({
      next: (product) => {
        this.product = product;
      },
      error: () => {
        this.errorMessage = 'Unable to load product details.';
      }
    });
  }

  protected get productImage(): string {
    if (!this.product) {
      return '';
    }

    return getProductImage(this.product.slug, this.product.imageUrl);
  }

  protected get summaryCards() {
    return [
      { label: 'Minimum Order', value: '1 ton and above' },
      { label: 'Supply Type', value: 'Wholesale bulk supply' },
      { label: 'Packaging', value: 'Bulk cartons / custom packing' },
      { label: 'Buyer Type', value: 'Wholesalers and distributors' }
    ];
  }

  protected get specifications() {
    return [
      { label: 'Material', value: 'Durable rubber compound' },
      { label: 'Color Options', value: this.product?.availableColors ?? '' },
      { label: 'Size Options', value: this.product?.availableSizes ?? '' },
      { label: 'Order Type', value: 'Bulk wholesale quantity' },
      { label: 'Business Use', value: this.product?.bestFor ?? '' }
    ];
  }
}
