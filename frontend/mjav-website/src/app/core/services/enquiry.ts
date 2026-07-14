import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface CreateEnquiryRequest {
  fullName: string;
  companyName: string;
  emailAddress: string;
  phoneNumber: string;
  companyType: string;
  productsRequired: string;
  productItems: EnquiryProductItemRequest[];
  message: string;
}

export interface EnquiryProductItemRequest {
  productName: string;
  color: string;
  size: string;
  quantity: string;
}

export type EnquiryStatus = 'NEW' | 'IN_REVIEW' | 'QUOTED' | 'CONVERTED_TO_ORDER' | 'CLOSED';

export interface EnquiryResponse {
  id: number;
  customerId: number | null;
  fullName: string;
  companyName: string;
  emailAddress: string;
  phoneNumber: string;
  companyType: string;
  productsRequired: string;
  productItems: EnquiryProductItemResponse[];
  message: string;
  status: EnquiryStatus;
  createdAt: string;
}

export interface EnquiryProductItemResponse {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
}

@Injectable({
  providedIn: 'root'
})
export class EnquiryService {
  private readonly apiUrl = '/api/enquiries';

  constructor(private http: HttpClient) { }

  createEnquiry(request: CreateEnquiryRequest): Observable<EnquiryResponse> {
    return this.http.post<EnquiryResponse>(this.apiUrl, request);
  }
}
