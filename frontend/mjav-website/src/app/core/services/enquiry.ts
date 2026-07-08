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
  message: string;
}

export type EnquiryStatus = 'NEW' | 'IN_REVIEW' | 'QUOTED' | 'CONVERTED_TO_ORDER' | 'CLOSED';

export interface UpdateEnquiryStatusRequest {
  status: EnquiryStatus;
}

export interface CustomerResponse {
  id: number;
  userId: number;
  companyName: string;
  companyType: string;
  phone: string | null;
  addressLine1: string | null;
  addressLine2: string | null;
  city: string | null;
  province: string | null;
  postalCode: string | null;
  country: string | null;
  active: boolean;
  createdAt: string;
}

export interface EnquiryResponse {
  id: number;
  customerId: number | null;
  fullName: string;
  companyName: string;
  emailAddress: string;
  phoneNumber: string;
  companyType: string;
  productsRequired: string;
  message: string;
  status: EnquiryStatus;
  createdAt: string;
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

  getEnquiries(): Observable<EnquiryResponse[]> {
    return this.http.get<EnquiryResponse[]>(this.apiUrl);
  }

  getEnquiryById(id: number): Observable<EnquiryResponse> {
    return this.http.get<EnquiryResponse>(`${this.apiUrl}/${id}`);
  }

  updateEnquiryStatus(id: number, request: UpdateEnquiryStatusRequest): Observable<EnquiryResponse> {
    return this.http.patch<EnquiryResponse>(`${this.apiUrl}/${id}/status`, request);
  }

  convertEnquiryToCustomer(id: number): Observable<CustomerResponse> {
    return this.http.post<CustomerResponse>(`${this.apiUrl}/${id}/convert-to-customer`, {});
  }
}
