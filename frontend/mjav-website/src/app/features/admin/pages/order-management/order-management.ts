import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminOrder,
  AdminService,
  CreateAdminInvoiceRequest,
  CreateAdminOrderLineItemRequest,
  CreateAdminOrderRequest,
} from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-order-management',
  imports: [],
  templateUrl: './order-management.html',
  styleUrl: './order-management.css',
})
export class OrderManagement implements OnInit {
  orders: AdminOrder[] = [];
  expandedOrderIds = new Set<number>();
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  editFormOrder: AdminOrder | null = null;
  isSavingOrder = false;
  orderForm: CreateAdminOrderRequest = this.createEmptyOrderForm();
  invoiceFormOrder: AdminOrder | null = null;
  isCreatingInvoice = false;
  invoiceForm = {
    invoiceNumber: '',
    totalAmount: 0,
    currency: 'INR',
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

  openEditForm(order: AdminOrder): void {
    this.editFormOrder = order;
    this.invoiceFormOrder = null;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.orderForm = {
      customerId: order.customerId,
      quotationId: order.quotationId,
      orderNumber: order.orderNumber,
      productsOrdered: order.productsOrdered,
      totalAmount: order.totalAmount,
      currency: order.currency,
      status: order.status,
      deliveryNotes: order.deliveryNotes || '',
      lineItems: order.lineItems?.map((item) => ({
        productName: item.productName,
        color: item.color,
        size: item.size,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        lineTotal: item.lineTotal,
      })),
    };
  }

  closeEditForm(): void {
    this.editFormOrder = null;
    this.isSavingOrder = false;
    this.orderForm = this.createEmptyOrderForm();
  }

  get orderLineItems(): CreateAdminOrderLineItemRequest[] {
    return this.orderForm.lineItems ?? [];
  }

  updateOrderLineItemAmount(index: number, field: 'unitPrice' | 'lineTotal', value: number): void {
    const lineItem = this.orderLineItems[index];

    if (!lineItem) {
      return;
    }

    lineItem[field] = value;

    const totalAmount = this.orderLineItems.reduce(
      (total, item) => total + Number(item.lineTotal || 0),
      0
    );

    if (totalAmount > 0) {
      this.orderForm.totalAmount = totalAmount;
    }
  }

  saveOrder(): void {
    if (!this.editFormOrder) {
      this.actionErrorMessage = 'Order is required before saving.';
      return;
    }

    if (!this.orderForm.orderNumber || !this.orderForm.productsOrdered || this.orderForm.totalAmount <= 0) {
      this.actionErrorMessage = 'Order number, products ordered, and total amount are required.';
      return;
    }

    this.isSavingOrder = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.updateOrder(this.editFormOrder.id, this.orderForm).subscribe({
      next: (updatedOrder) => {
        this.upsertOrder(updatedOrder);
        this.successMessage = `Order ${updatedOrder.orderNumber} updated successfully.`;
        this.closeEditForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update order.');
        this.isSavingOrder = false;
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
    this.editFormOrder = null;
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
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to create invoice.');
        this.isCreatingInvoice = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  formatQuotationNumber(quotationId: number): string {
    return `MJAV-QT-${quotationId.toString().padStart(4, '0')}`;
  }

  formatAmount(amount: number, currency: string): string {
    return `${currency} ${amount.toLocaleString('en-IN')}`;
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

  toggleOrderDetails(order: AdminOrder): void {
    if (this.expandedOrderIds.has(order.id)) {
      this.expandedOrderIds.delete(order.id);
      return;
    }

    this.expandedOrderIds.add(order.id);
  }

  isOrderExpanded(order: AdminOrder): boolean {
    return this.expandedOrderIds.has(order.id);
  }

  exportOrdersCsv(): void {
    if (this.orders.length === 0) {
      return;
    }

    const rows = [
      ['Order Number', 'Customer ID', 'Quotation Number', 'Status', 'Products Ordered', 'Total Amount', 'Currency', 'Delivery Notes', 'Order Date'],
      ...this.orders.map((order) => [
        order.orderNumber,
        order.customerId,
        this.formatQuotationNumber(order.quotationId),
        this.formatStatus(order.status),
        order.productsOrdered,
        order.totalAmount,
        order.currency,
        order.deliveryNotes || '',
        this.formatDate(order.createdAt),
      ]),
    ];

    this.downloadCsv(rows, `mjav-orders-${this.getTodayFilePart()}.csv`);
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

  private downloadCsv(rows: (string | number)[][], fileName: string): void {
    const csvContent = rows
      .map((row) => row.map((value) => this.escapeCsvValue(value)).join(','))
      .join('\r\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const downloadUrl = URL.createObjectURL(blob);
    const link = document.createElement('a');

    link.href = downloadUrl;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(downloadUrl);
  }

  private escapeCsvValue(value: string | number): string {
    const text = String(value);

    if (text.includes(',') || text.includes('"') || text.includes('\n')) {
      return `"${text.replace(/"/g, '""')}"`;
    }

    return text;
  }

  private getTodayFilePart(): string {
    return new Date().toISOString().slice(0, 10);
  }

  private createEmptyOrderForm(): CreateAdminOrderRequest {
    return {
      customerId: 0,
      quotationId: 0,
      orderNumber: '',
      productsOrdered: '',
      totalAmount: 0,
      currency: 'INR',
      status: 'CONFIRMED',
      deliveryNotes: '',
      lineItems: [],
    };
  }

  private upsertOrder(updatedOrder: AdminOrder): void {
    const orderIndex = this.orders.findIndex((order) => order.id === updatedOrder.id);

    if (orderIndex >= 0) {
      this.orders[orderIndex] = updatedOrder;
      return;
    }

    this.orders = [updatedOrder, ...this.orders];
  }
}
