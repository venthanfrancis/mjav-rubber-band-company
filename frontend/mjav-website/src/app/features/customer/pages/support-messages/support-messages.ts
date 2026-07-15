import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  CustomerService,
  CustomerSupportMessage,
} from '../../../../core/services/customer';

@Component({
  selector: 'app-support-messages',
  imports: [FormsModule],
  templateUrl: './support-messages.html',
  styleUrl: './support-messages.css',
})
export class SupportMessages implements OnInit {
  messages: CustomerSupportMessage[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';

  newMessage = {
    subject: '',
    message: '',
  };

  constructor(
    private customerService: CustomerService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadMessages();
  }

  loadMessages(): void {
    this.customerService.getMyMessages().subscribe({
      next: (messages) => {
        this.messages = messages;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load support messages right now.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  sendMessage(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.newMessage.subject.trim() || !this.newMessage.message.trim()) {
      this.errorMessage = 'Subject and message are required.';
      return;
    }

    this.customerService.createMessage(this.newMessage).subscribe({
      next: (message) => {
        this.messages = [message, ...this.messages];
        this.newMessage = {
          subject: '',
          message: '',
        };
        this.successMessage = 'Support message sent successfully.';
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to send support message right now.';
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

  getStatusClass(status: string): string {
    const normalizedStatus = status.toLowerCase();

    if (normalizedStatus.includes('resolved') || normalizedStatus.includes('closed')) {
      return 'status-closed';
    }

    if (normalizedStatus.includes('progress')) {
      return 'status-replied';
    }

    return 'status-open';
  }
}
