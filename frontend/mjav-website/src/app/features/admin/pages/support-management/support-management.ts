import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminService, AdminSupportMessage } from '../../../../core/services/admin';

@Component({
  selector: 'app-support-management',
  imports: [],
  templateUrl: './support-management.html',
  styleUrl: './support-management.css',
})
export class SupportManagement implements OnInit {
  messages: AdminSupportMessage[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  statusOptions = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadMessages();
  }

  loadMessages(): void {
    this.adminService.getAllSupportMessages().subscribe({
      next: (messages) => {
        this.messages = messages;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load support messages.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  updateStatus(message: AdminSupportMessage, status: string): void {
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.updateSupportMessageStatus(message.id, status).subscribe({
      next: (updatedMessage) => {
        message.status = updatedMessage.status;
        this.successMessage = `Support message ${message.id} updated.`;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to update support message status.';
        this.changeDetectorRef.detectChanges();
      },
    });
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
    if (status === 'OPEN') {
      return 'status-open';
    }

    if (status === 'IN_PROGRESS') {
      return 'status-progress';
    }

    if (status === 'RESOLVED') {
      return 'status-resolved';
    }

    return 'status-closed';
  }
}
