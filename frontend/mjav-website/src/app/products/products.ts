import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductResponse, ProductSearchFilters, ProductService } from '../core/services/product';
import { getProductImage } from '../core/utils/product-images';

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
    protected downloadErrorMessage = '';
    protected isDownloadingCatalogue = false;
    protected filters: ProductSearchFilters = {
        search: '',
        sort: ''
    };
    protected sortOptions = [
        { label: 'Default', value: '' },
        { label: 'Name A-Z', value: 'nameAsc' },
        { label: 'Name Z-A', value: 'nameDesc' },
        { label: 'Newest', value: 'newest' }
    ];
    private searchDelay: ReturnType<typeof setTimeout> | null = null;

    constructor(
        private productService: ProductService,
        private changeDetectorRef: ChangeDetectorRef
    ) { }

    ngOnInit(): void {
        this.loadProducts();
    }

    protected onSearchInput(value: string): void {
        this.filters.search = value;

        if (this.searchDelay) {
            clearTimeout(this.searchDelay);
        }

        this.searchDelay = setTimeout(() => this.loadProducts(), 250);
    }

    protected updateFilter(key: keyof ProductSearchFilters, value: string): void {
        this.filters = {
            ...this.filters,
            [key]: value
        };
        this.loadProducts();
    }

    protected clearFilters(): void {
        this.filters = {
            search: '',
            sort: ''
        };
        this.loadProducts();
    }

    protected hasActiveFilters(): boolean {
        return Object.values(this.filters).some((value) => Boolean(value));
    }

    protected getImage(product: ProductResponse): string {
        return getProductImage(product.slug, product.imageUrl);
    }

    protected downloadCatalogue(): void {
        this.downloadErrorMessage = '';
        this.isDownloadingCatalogue = true;

        this.productService.downloadCatalogue().subscribe({
            next: (cataloguePdf) => {
                this.savePdf(cataloguePdf, 'mjav-product-catalogue.pdf');
                this.isDownloadingCatalogue = false;
                this.changeDetectorRef.detectChanges();
            },
            error: () => {
                this.downloadErrorMessage = 'Unable to download the product catalogue right now.';
                this.isDownloadingCatalogue = false;
                this.changeDetectorRef.detectChanges();
            }
        });
    }

    private loadProducts(): void {
        this.isLoading = true;
        this.errorMessage = '';

        this.productService.getProducts(this.filters).subscribe({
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

    private savePdf(pdf: Blob, fileName: string): void {
        const objectUrl = URL.createObjectURL(pdf);
        const link = document.createElement('a');

        link.href = objectUrl;
        link.download = fileName;
        link.click();
        URL.revokeObjectURL(objectUrl);
    }
}
