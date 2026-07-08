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
  status: string;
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
}