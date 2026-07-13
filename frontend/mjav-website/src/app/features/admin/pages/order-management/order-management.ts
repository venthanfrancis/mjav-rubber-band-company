import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminOrder,
  AdminService,
  CreateAdminInvoiceRequest,
} from '../../../../core/services/admin';

@Component({
  selector: 'app-order-management',
  imports: [],
  templateUrl: './order-management.html',
  styleUrl: './order-management.css',
})
export class OrderManagement implements OnInit {
  orders: AdminOrder[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  invoiceFormOrder: AdminOrder | null = null;
  isCreatingInvoice = false;
  invoiceForm = {
    invoiceNumber: '',
    totalAmount: 0,
    currency: 'CAD',
    invoiceDate: '',
    dueDate: '',
    notes: '',
  };
  statusOptions = ['CONFIRMED', 'PROCESSING', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED'];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getAllOrders().subscribe({
      next: (orders) => {
        this.orders = orders;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load orders.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  updateStatus(order: AdminOrder, status: string): void {
    this.adminService.updateOrderStatus(order.id, status).subscribe({
      next: (updatedOrder) => {
        order.status = updatedOrder.status;
        order.statusHistory = updatedOrder.statusHistory;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to update order status.';
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  openInvoiceForm(order: AdminOrder): void {
    if (!order.customerId) {
      this.actionErrorMessage = 'Customer is required before creating an invoice.';
      return;
    }

    const today = new Date();
    const invoiceDate = today.toISOString().slice(0, 10);
    const dueDateValue = new Date(today);
    dueDateValue.setDate(today.getDate() + 30);
    const dueDate = dueDateValue.toISOString().slice(0, 10);
    const datePart = invoiceDate.replaceAll('-', '');

    this.invoiceFormOrder = order;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.invoiceForm = {
      invoiceNumber: `INV-${datePart}-${order.id}`,
      totalAmount: order.totalAmount,
      currency: order.currency,
      invoiceDate,
      dueDate,
      notes: '',
    };
  }

  closeInvoiceForm(): void {
    this.invoiceFormOrder = null;
    this.isCreatingInvoice = false;
  }

  createInvoice(): void {
    if (!this.invoiceFormOrder) {
      this.actionErrorMessage = 'Order is required before creating an invoice.';
      return;
    }

    if (!this.invoiceForm.invoiceNumber || this.invoiceForm.totalAmount <= 0) {
      this.actionErrorMessage = 'Invoice number and total amount are required.';
      return;
    }

    const request: CreateAdminInvoiceRequest = {
      customerId: this.invoiceFormOrder.customerId,
      orderId: this.invoiceFormOrder.id,
      invoiceNumber: this.invoiceForm.invoiceNumber,
      totalAmount: this.invoiceForm.totalAmount,
      currency: this.invoiceForm.currency,
      status: 'ISSUED',
      invoiceDate: this.invoiceForm.invoiceDate,
      dueDate: this.invoiceForm.dueDate,
      notes: this.invoiceForm.notes,
      lineItems: this.invoiceFormOrder.lineItems?.map((item) => ({
        productName: item.productName,
        color: item.color,
        size: item.size,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        lineTotal: item.lineTotal,
      })),
    };

    this.isCreatingInvoice = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.createInvoice(request).subscribe({
      next: (invoice) => {
        this.successMessage = `Invoice ${invoice.invoiceNumber} created successfully.`;
        this.closeInvoiceForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = error.error?.message || 'Unable to create invoice.';
        this.isCreatingInvoice = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatQuotationNumber(quotationId: number): string {
    return `MJAV-QT-${quotationId.toString().padStart(4, '0')}`;
  }

  formatAmount(amount: number, currency: string): string {
    return `${currency} ${amount.toLocaleString('en-CA')}`;
  }

  formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  hasLineItems(order: AdminOrder): boolean {
    return order.lineItems?.length > 0;
  }

  hasTimeline(order: AdminOrder): boolean {
    return order.statusHistory?.length > 0;
  }

  getStatusClass(status: string): string {
    if (status === 'CONFIRMED') {
      return 'status-confirmed';
    }

    if (status === 'PROCESSING' || status === 'PACKED') {
      return 'status-processing';
    }

    if (status === 'SHIPPED') {
      return 'status-shipped';
    }

    if (status === 'DELIVERED') {
      return 'status-delivered';
    }

    return 'status-cancelled';
  }
}
