import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ProductResponse, ProductService } from './product';

describe('ProductService', () => {
  let service: ProductService;
  let httpMock: HttpTestingController;

  const sampleProduct: ProductResponse = {
    id: 1,
    productName: 'Natural Rubber Band',
    slug: 'natural-rubber-band',
    description: 'Bulk natural rubber bands.',
    availableColors: 'Natural',
    availableSizes: 'Assorted',
    bestFor: 'Packaging',
    imageUrl: '/assets/images/rubber-bands-hero.png',
    active: true
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });

    service = TestBed.inject(ProductService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('fetches products with no query params when filters are empty', () => {
    service.getProducts().subscribe((products) => {
      expect(products).toEqual([sampleProduct]);
    });

    const request = httpMock.expectOne((req) => req.url === '/api/products');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys().length).toBe(0);
    request.flush([sampleProduct]);
  });

  it('includes trimmed search and sort params when provided', () => {
    service.getProducts({ search: '  natural  ', sort: 'nameAsc' }).subscribe();

    const request = httpMock.expectOne((req) => req.url === '/api/products');
    expect(request.request.params.get('search')).toBe('natural');
    expect(request.request.params.get('sort')).toBe('nameAsc');
    request.flush([]);
  });

  it('omits blank filter values from the query params', () => {
    service.getProducts({ search: '   ', sort: '' }).subscribe();

    const request = httpMock.expectOne((req) => req.url === '/api/products');
    expect(request.request.params.keys().length).toBe(0);
    request.flush([]);
  });

  it('fetches a single product by slug', () => {
    service.getProductBySlug('natural-rubber-band').subscribe((product) => {
      expect(product).toEqual(sampleProduct);
    });

    const request = httpMock.expectOne('/api/products/natural-rubber-band');
    expect(request.request.method).toBe('GET');
    request.flush(sampleProduct);
  });

  it('requests the catalogue as a blob', () => {
    const fakeBlob = new Blob(['pdf-bytes']);

    service.downloadCatalogue().subscribe((blob) => {
      expect(blob).toBe(fakeBlob);
    });

    const request = httpMock.expectOne('/api/products/catalogue.pdf');
    expect(request.request.responseType).toBe('blob');
    request.flush(fakeBlob);
  });
});
