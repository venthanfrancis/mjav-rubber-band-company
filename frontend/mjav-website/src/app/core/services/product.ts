import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface ProductResponse {
    id: number;
    productName: string;
    slug: string;
    description: string;
    availableColors: string;
    availableSizes: string;
    bestFor: string;
    imageUrl: string;
    active: boolean;
}

export interface ProductSearchFilters {
    search?: string;
    sort?: string;
}

@Injectable({
    providedIn: 'root'
})
export class ProductService {
    private readonly apiUrl = '/api/products';

    constructor(private http: HttpClient) { }

    getProducts(filters: ProductSearchFilters = {}): Observable<ProductResponse[]> {
        return this.http.get<ProductResponse[]>(this.apiUrl, {
            params: this.buildSearchParams(filters)
        });
    }

    getProductBySlug(slug: string): Observable<ProductResponse> {
        return this.http.get<ProductResponse>(`${this.apiUrl}/${slug}`);
    }

    downloadCatalogue(): Observable<Blob> {
        return this.http.get(`${this.apiUrl}/catalogue.pdf`, {
            responseType: 'blob'
        });
    }

    private buildSearchParams(filters: ProductSearchFilters): HttpParams {
        let params = new HttpParams();

        Object.entries(filters).forEach(([key, value]) => {
            if (typeof value === 'string' && value.trim()) {
                params = params.set(key, value.trim());
            }
        });

        return params;
    }
}
