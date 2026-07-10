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

export interface AdminQuotation {
  id: number;
  customerId: number;
  enquiryId: number;
  quotationNumber: string;
  productsQuoted: string;
  totalAmount: number;
  currency: string;
  status: string;
  notes: string;
  createdAt: string;
}

export interface AdminOrder {
  id: number;
  customerId: number;
  quotationId: number;
  orderNumber: string;
  productsOrdered: string;
  totalAmount: number;
  currency: string;
  status: string;
  deliveryNotes: string;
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

  getAllQuotations(): Observable<AdminQuotation[]> {
    return this.http.get<AdminQuotation[]>(`${this.apiUrl}/quotations`);
  }

  getQuotationById(quotationId: number): Observable<AdminQuotation> {
    return this.http.get<AdminQuotation>(`${this.apiUrl}/quotations/${quotationId}`);
  }

  updateQuotationStatus(quotationId: number, status: string): Observable<AdminQuotation> {
    return this.http.patch<AdminQuotation>(
      `${this.apiUrl}/quotations/${quotationId}/status?status=${status}`,
      {}
    );
  }

  getAllOrders(): Observable<AdminOrder[]> {
    return this.http.get<AdminOrder[]>(`${this.apiUrl}/orders`);
  }

  getOrderById(orderId: number): Observable<AdminOrder> {
    return this.http.get<AdminOrder>(`${this.apiUrl}/orders/${orderId}`);
  }

  updateOrderStatus(orderId: number, status: string): Observable<AdminOrder> {
    return this.http.patch<AdminOrder>(
      `${this.apiUrl}/orders/${orderId}/status?status=${status}`,
      {}
    );
  }
}
