import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {
  AdminService,
  AdminSupportMessage,
  CreateAdminSupportMessageRequest,
} from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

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
  actionErrorMessage = '';
  isMessageFormOpen = false;
  isSendingMessage = false;
  messageForm: CreateAdminSupportMessageRequest = this.createEmptyMessageForm();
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

  openMessageForm(): void {
    this.isMessageFormOpen = true;
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.messageForm = this.createEmptyMessageForm();
  }

  closeMessageForm(): void {
    this.isMessageFormOpen = false;
    this.isSendingMessage = false;
    this.messageForm = this.createEmptyMessageForm();
  }

  sendMessage(): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    if (
      this.messageForm.customerId <= 0 ||
      !this.messageForm.subject.trim() ||
      !this.messageForm.message.trim()
    ) {
      this.actionErrorMessage = 'Customer ID, subject, and message are required.';
      return;
    }

    this.isSendingMessage = true;

    const request = {
      customerId: this.messageForm.customerId,
      subject: this.messageForm.subject.trim(),
      message: this.messageForm.message.trim(),
    };

    this.adminService.createSupportMessage(request).subscribe({
      next: (createdMessage) => {
        this.messages = [createdMessage, ...this.messages];
        this.successMessage = `Support message sent to customer ${createdMessage.customerId}.`;
        this.closeMessageForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to send support message.');
        this.isSendingMessage = false;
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

  private createEmptyMessageForm(): CreateAdminSupportMessageRequest {
    return {
      customerId: 0,
      subject: '',
      message: '',
    };
  }
}
