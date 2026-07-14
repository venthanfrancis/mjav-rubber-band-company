import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface CustomerProfile {
  id: number;
  userId: number;
  contactName: string;
  email: string;
  companyName: string;
  companyType: string;
  phone: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  province: string;
  postalCode: string;
  country: string;
  active: boolean;
  createdAt: string;
}

export interface UpdateCustomerProfileRequest {
  companyName: string;
  companyType: string;
  phone: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  province: string;
  postalCode: string;
  country: string;
}

export interface CustomerEnquiry {
  id: number;
  customerId: number;
  fullName: string;
  companyName: string;
  emailAddress: string;
  phoneNumber: string;
  companyType: string;
  productsRequired: string;
  productItems: CustomerEnquiryProductItem[];
  message: string;
  status: string;
  createdAt: string;
}

export interface CustomerEnquiryProductItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
}

export interface CreateCustomerEnquiryRequest {
  productsRequired: string;
  productItems: CreateCustomerEnquiryProductItemRequest[];
  message: string;
}

export interface CreateCustomerEnquiryProductItemRequest {
  productName: string;
  color: string;
  size: string;
  quantity: string;
}

export interface CustomerQuotation {
  id: number;
  customerId: number;
  enquiryId: number;
  quotationNumber: string;
  productsQuoted: string;
  lineItems: CustomerQuotationLineItem[];
  totalAmount: number;
  currency: string;
  status: string;
  notes: string;
  createdAt: string;
}

export interface CustomerQuotationLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CustomerOrder {
  id: number;
  customerId: number;
  quotationId: number;
  orderNumber: string;
  productsOrdered: string;
  lineItems: CustomerOrderLineItem[];
  totalAmount: number;
  currency: string;
  status: string;
  deliveryNotes: string;
  createdAt: string;
  statusHistory: CustomerOrderStatusHistory[];
}

export interface CustomerOrderStatusHistory {
  id: number | null;
  status: string;
  note: string;
  createdAt: string;
}

export interface CustomerOrderLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CustomerInvoice {
  id: number;
  customerId: number;
  orderId: number;
  invoiceNumber: string;
  totalAmount: number;
  currency: string;
  status: string;
  invoiceDate: string;
  dueDate: string;
  notes: string;
  lineItems: CustomerInvoiceLineItem[];
  createdAt: string;
}

export interface CustomerInvoiceLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CustomerSupportMessage {
  id: number;
  customerId: number;
  subject: string;
  message: string;
  status: string;
  createdAt: string;
}

export interface CreateSupportMessageRequest {
  subject: string;
  message: string;
}

@Injectable({
  providedIn: 'root',
})
export class CustomerService {
  private apiUrl = '/api/customers';

  constructor(private http: HttpClient) {}

  getMyProfile(): Observable<CustomerProfile> {
    return this.http.get<CustomerProfile>(`${this.apiUrl}/me`);
  }

  updateMyProfile(request: UpdateCustomerProfileRequest): Observable<CustomerProfile> {
    return this.http.put<CustomerProfile>(`${this.apiUrl}/me`, request);
  }

  getMyEnquiries(): Observable<CustomerEnquiry[]> {
    return this.http.get<CustomerEnquiry[]>(`${this.apiUrl}/me/enquiries`);
  }

  createEnquiry(request: CreateCustomerEnquiryRequest): Observable<CustomerEnquiry> {
    return this.http.post<CustomerEnquiry>(`${this.apiUrl}/me/enquiries`, request);
  }

  getMyQuotations(): Observable<CustomerQuotation[]> {
    return this.http.get<CustomerQuotation[]>(`${this.apiUrl}/me/quotations`);
  }

  confirmQuotation(quotationId: number): Observable<CustomerOrder> {
    return this.http.post<CustomerOrder>(
      `${this.apiUrl}/me/quotations/${quotationId}/confirm`,
      {}
    );
  }

  getMyOrders(): Observable<CustomerOrder[]> {
    return this.http.get<CustomerOrder[]>(`${this.apiUrl}/me/orders`);
  }

  getMyInvoices(): Observable<CustomerInvoice[]> {
    return this.http.get<CustomerInvoice[]>(`${this.apiUrl}/me/invoices`);
  }

  downloadMyInvoicePdf(invoiceId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/me/invoices/${invoiceId}/pdf`, {
      responseType: 'blob',
    });
  }

  getMyMessages(): Observable<CustomerSupportMessage[]> {
    return this.http.get<CustomerSupportMessage[]>(`${this.apiUrl}/me/messages`);
  }

  createMessage(request: CreateSupportMessageRequest): Observable<CustomerSupportMessage> {
    return this.http.post<CustomerSupportMessage>(`${this.apiUrl}/me/messages`, request);
  }
}
