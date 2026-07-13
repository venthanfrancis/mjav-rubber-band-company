import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
    selector: 'app-industries',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './industries.html',
    styleUrl: './industries.css'
})
export class IndustriesComponent { }
