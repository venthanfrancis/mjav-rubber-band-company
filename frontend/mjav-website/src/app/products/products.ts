import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductResponse, ProductService } from '../core/services/product';

@Component({
    selector: 'app-products',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './products.html',
    styleUrl: './products.css'
})
export class ProductsComponent implements OnInit {
    protected products: ProductResponse[] = [];
    protected isLoading = true;
    protected errorMessage = '';

    constructor(
        private productService: ProductService,
        private changeDetectorRef: ChangeDetectorRef
    ) { }

    ngOnInit(): void {
        this.productService.getProducts().subscribe({
            next: (products) => {
                this.products = products;
                this.isLoading = false;
                this.changeDetectorRef.detectChanges();
            },
            error: () => {
                this.errorMessage = 'Unable to load products. Please try again later.';
                this.isLoading = false;
                this.changeDetectorRef.detectChanges();
            }
        });
    }
}
