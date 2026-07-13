import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface AdminEnquiry {
  id: number;
  customerId: number | null;
  fullName: string;
  companyName: string;
  emailAddress: string;
  phoneNumber: string;
  companyType: string;
  productsRequired: string;
  productItems: AdminEnquiryProductItem[];
  message: string;
  status: string;
  createdAt: string;
}

export interface AdminEnquiryProductItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
}

export interface AdminQuotation {
  id: number;
  customerId: number;
  enquiryId: number;
  quotationNumber: string;
  productsQuoted: string;
  lineItems: AdminQuotationLineItem[];
  totalAmount: number;
  currency: string;
  status: string;
  notes: string;
  createdAt: string;
}

export interface AdminQuotationLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface AdminOrder {
  id: number;
  customerId: number;
  quotationId: number;
  orderNumber: string;
  productsOrdered: string;
  lineItems: AdminOrderLineItem[];
  totalAmount: number;
  currency: string;
  status: string;
  deliveryNotes: string;
  createdAt: string;
  statusHistory: AdminOrderStatusHistory[];
}

export interface AdminOrderStatusHistory {
  id: number | null;
  status: string;
  note: string;
  createdAt: string;
}

export interface AdminOrderLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface AdminInvoice {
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
  lineItems: AdminInvoiceLineItem[];
  createdAt: string;
}

export interface AdminInvoiceLineItem {
  id: number;
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface AdminSupportMessage {
  id: number;
  customerId: number;
  subject: string;
  message: string;
  status: string;
  createdAt: string;
}

export interface AdminCustomerProfile {
  id: number;
  userId: number;
  contactName: string;
  email: string;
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

export interface AdminCustomer {
  customerId: number;
  userId: number;
  companyName: string;
  contactPerson: string;
  email: string;
  phone: string;
  companyType: string;
  active: boolean;
  createdAt: string;
}

export interface AdminCustomerHistory {
  customer: AdminCustomer;
  enquiries: AdminEnquiry[];
  quotations: AdminQuotation[];
  orders: AdminOrder[];
  invoices: AdminInvoice[];
  supportMessages: AdminSupportMessage[];
}

export interface AdminProduct {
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

export interface AdminUser {
  userId: number;
  fullName: string;
  email: string;
  role: string;
  active: boolean;
  createdAt: string;
}

export interface AdminReportSummary {
  totalCustomers: number;
  totalEnquiries: number;
  totalQuotations: number;
  totalOrders: number;
  totalInvoices: number;
  pendingEnquiries: number;
  approvedQuotations: number;
  completedOrders: number;
  outstandingInvoices: number;
}

export interface AdminReportDetails {
  productDemand: AdminProductDemandReport[];
  outstandingInvoices: AdminOutstandingInvoiceReport[];
}

export interface AdminProductDemandReport {
  productName: string;
  requestCount: number;
  percentage: number;
}

export interface AdminOutstandingInvoiceReport {
  invoiceId: number;
  customerId: number;
  invoiceNumber: string;
  totalAmount: number;
  currency: string;
  status: string;
  dueDate: string;
}

export interface CreateAdminQuotationRequest {
  customerId: number;
  enquiryId?: number;
  quotationNumber: string;
  productsQuoted: string;
  lineItems?: CreateAdminQuotationLineItemRequest[];
  totalAmount: number;
  currency: string;
  status: string;
  notes?: string;
}

export interface CreateAdminQuotationLineItemRequest {
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CreateAdminOrderRequest {
  customerId: number;
  quotationId: number;
  orderNumber: string;
  productsOrdered: string;
  lineItems?: CreateAdminOrderLineItemRequest[];
  totalAmount: number;
  currency: string;
  status: string;
  deliveryNotes?: string;
}

export interface CreateAdminOrderLineItemRequest {
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CreateAdminInvoiceRequest {
  customerId: number;
  orderId: number;
  invoiceNumber: string;
  totalAmount: number;
  currency: string;
  status: string;
  invoiceDate: string;
  dueDate: string;
  notes?: string;
  lineItems?: CreateAdminInvoiceLineItemRequest[];
}

export interface CreateAdminInvoiceLineItemRequest {
  productName: string;
  color: string;
  size: string;
  quantity: string;
  unitPrice: number;
  lineTotal: number;
}

export interface AdminProductRequest {
  productName: string;
  slug: string;
  description: string;
  availableColors?: string;
  availableSizes?: string;
  bestFor?: string;
  imageUrl?: string;
  active: boolean;
}

@Injectable({
  providedIn: 'root',
})
export class AdminService {
  private apiUrl = '/api/admin';
  private enquiryApiUrl = '/api/enquiries';

  constructor(private http: HttpClient) {}

  getAllCustomers(): Observable<AdminCustomer[]> {
    return this.http.get<AdminCustomer[]>(`${this.apiUrl}/customers`);
  }

  getCustomerById(customerId: number): Observable<AdminCustomer> {
    return this.http.get<AdminCustomer>(`${this.apiUrl}/customers/${customerId}`);
  }

  getCustomerHistory(customerId: number): Observable<AdminCustomerHistory> {
    return this.http.get<AdminCustomerHistory>(`${this.apiUrl}/customers/${customerId}/history`);
  }

  getAllProducts(): Observable<AdminProduct[]> {
    return this.http.get<AdminProduct[]>(`${this.apiUrl}/products`);
  }

  getProductById(productId: number): Observable<AdminProduct> {
    return this.http.get<AdminProduct>(`${this.apiUrl}/products/${productId}`);
  }

  createProduct(request: AdminProductRequest): Observable<AdminProduct> {
    return this.http.post<AdminProduct>(`${this.apiUrl}/products`, request);
  }

  updateProduct(productId: number, request: AdminProductRequest): Observable<AdminProduct> {
    return this.http.put<AdminProduct>(`${this.apiUrl}/products/${productId}`, request);
  }

  updateProductStatus(productId: number, active: boolean): Observable<AdminProduct> {
    return this.http.patch<AdminProduct>(
      `${this.apiUrl}/products/${productId}/status?active=${active}`,
      {}
    );
  }

  getAllUsers(): Observable<AdminUser[]> {
    return this.http.get<AdminUser[]>(`${this.apiUrl}/users`);
  }

  getUserById(userId: number): Observable<AdminUser> {
    return this.http.get<AdminUser>(`${this.apiUrl}/users/${userId}`);
  }

  getReportSummary(): Observable<AdminReportSummary> {
    return this.http.get<AdminReportSummary>(`${this.apiUrl}/reports/summary`);
  }

  getReportDetails(): Observable<AdminReportDetails> {
    return this.http.get<AdminReportDetails>(`${this.apiUrl}/reports/details`);
  }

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

  convertEnquiryToCustomer(enquiryId: number): Observable<AdminCustomerProfile> {
    return this.http.post<AdminCustomerProfile>(
      `${this.enquiryApiUrl}/${enquiryId}/convert-to-customer`,
      {}
    );
  }

  getAllQuotations(): Observable<AdminQuotation[]> {
    return this.http.get<AdminQuotation[]>(`${this.apiUrl}/quotations`);
  }

  createQuotation(request: CreateAdminQuotationRequest): Observable<AdminQuotation> {
    return this.http.post<AdminQuotation>(`${this.apiUrl}/quotations`, request);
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

  createOrder(request: CreateAdminOrderRequest): Observable<AdminOrder> {
    return this.http.post<AdminOrder>(`${this.apiUrl}/orders`, request);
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

  getAllInvoices(): Observable<AdminInvoice[]> {
    return this.http.get<AdminInvoice[]>(`${this.apiUrl}/invoices`);
  }

  createInvoice(request: CreateAdminInvoiceRequest): Observable<AdminInvoice> {
    return this.http.post<AdminInvoice>(`${this.apiUrl}/invoices`, request);
  }

  getInvoiceById(invoiceId: number): Observable<AdminInvoice> {
    return this.http.get<AdminInvoice>(`${this.apiUrl}/invoices/${invoiceId}`);
  }

  updateInvoiceStatus(invoiceId: number, status: string): Observable<AdminInvoice> {
    return this.http.patch<AdminInvoice>(
      `${this.apiUrl}/invoices/${invoiceId}/status?status=${status}`,
      {}
    );
  }

  downloadInvoicePdf(invoiceId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/invoices/${invoiceId}/pdf`, {
      responseType: 'blob',
    });
  }

  sendInvoiceReminder(invoiceId: number): Observable<AdminSupportMessage> {
    return this.http.post<AdminSupportMessage>(
      `${this.apiUrl}/invoices/${invoiceId}/reminder`,
      {}
    );
  }

  getAllSupportMessages(): Observable<AdminSupportMessage[]> {
    return this.http.get<AdminSupportMessage[]>(`${this.apiUrl}/support-messages`);
  }

  updateSupportMessageStatus(
    messageId: number,
    status: string
  ): Observable<AdminSupportMessage> {
    return this.http.patch<AdminSupportMessage>(
      `${this.apiUrl}/support-messages/${messageId}/status?status=${status}`,
      {}
    );
  }
}
