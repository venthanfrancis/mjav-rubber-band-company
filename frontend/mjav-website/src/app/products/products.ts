import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { rubberBandProducts } from './product-data';

@Component({
    selector: 'app-products',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './products.html',
    styleUrl: './products.css'
})
export class ProductsComponent {
    protected products = rubberBandProducts;
}
