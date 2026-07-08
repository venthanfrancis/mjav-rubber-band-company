import { HttpClient } from '@angular/common/http';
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

@Injectable({
    providedIn: 'root'
})
export class ProductService {
    private readonly apiUrl = '/api/products';

    constructor(private http: HttpClient) { }

    getProducts(): Observable<ProductResponse[]> {
        return this.http.get<ProductResponse[]>(this.apiUrl);
    }

    getProductBySlug(slug: string): Observable<ProductResponse> {
        return this.http.get<ProductResponse>(`${this.apiUrl}/${slug}`);
    }
}
