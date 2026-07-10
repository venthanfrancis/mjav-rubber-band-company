import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminOrder, AdminService } from '../../../../core/services/admin';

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
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to update order status.';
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
