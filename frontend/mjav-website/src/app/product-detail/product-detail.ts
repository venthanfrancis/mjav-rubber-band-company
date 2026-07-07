import { Component } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { rubberBandProducts, RubberBandProduct } from '../products/product-data';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.css'
})
export class ProductDetailComponent {
  protected product: RubberBandProduct | undefined;

  constructor(private route: ActivatedRoute) {
    const slug = this.route.snapshot.paramMap.get('slug');
    this.product = rubberBandProducts.find((item) => item.slug === slug);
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
      { label: 'Color Options', value: this.product?.colors.join(', ') ?? '' },
      { label: 'Size Options', value: this.product?.sizes.join(', ') ?? '' },
      { label: 'Order Type', value: 'Bulk wholesale quantity' },
      { label: 'Business Use', value: this.product?.bestFor.join(', ') ?? '' }
    ];
  }
}
