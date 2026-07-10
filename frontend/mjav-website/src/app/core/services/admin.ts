import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface AdminEnquiry {
  id: number;
  customerId: number;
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
  providedIn: 'root',
})
export class AdminService {
  private apiUrl = '/api/admin';

  constructor(private http: HttpClient) {}

  getAllEnquiries(): Observable<AdminEnquiry[]> {
    return this.http.get<AdminEnquiry[]>(`${this.apiUrl}/enquiries`);
  }

  getEnquiryById(enquiryId: number): Observable<AdminEnquiry> {
    return this.http.get<AdminEnquiry>(`${this.apiUrl}/enquiries/${enquiryId}`);
  }

  updateEnquiryStatus(enquiryId: number, status: string): Observable<AdminEnquiry> {
    return this.http.patch<AdminEnquiry>(
      `${this.apiUrl}/enquiries/${enquiryId}/status?status=${status}`,
      {}
    );
  }
}
