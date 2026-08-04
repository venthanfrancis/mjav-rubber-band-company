import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CustomerOrder, CustomerService } from '../../../../core/services/customer';

@Component({
  selector: 'app-my-orders',
  imports: [],
  templateUrl: './my-orders.html',
  styleUrl: './my-orders.css',
})
export class MyOrders implements OnInit {
  orders: CustomerOrder[] = [];
  isLoading = true;
  errorMessage = '';
  expandedOrderIds = new Set<number>();

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.customerService.getMyOrders().subscribe({
      next: (orders) => {
        this.orders = orders;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load orders right now.';
        this.isLoading = false;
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

  hasLineItems(order: CustomerOrder): boolean {
    return order.lineItems?.length > 0;
  }

  hasTimeline(order: CustomerOrder): boolean {
    return order.statusHistory?.length > 0;
  }

  toggleOrderDetails(order: CustomerOrder): void {
    if (this.expandedOrderIds.has(order.id)) {
      this.expandedOrderIds.delete(order.id);
      return;
    }

    this.expandedOrderIds.add(order.id);
  }

  isOrderExpanded(order: CustomerOrder): boolean {
    return this.expandedOrderIds.has(order.id);
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }

  getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('processing') || normalizedStatus.includes('confirmed')) {
      return 'status-processing';
    }

    if (normalizedStatus.includes('shipped') || normalizedStatus.includes('packed')) {
      return 'status-shipped';
    }

    return 'status-delivered';
  }
}
