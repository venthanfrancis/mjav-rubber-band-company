import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminService, PendingAccount } from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-account-approvals',
  imports: [],
  templateUrl: './account-approvals.html',
  styleUrl: './account-approvals.css',
})
export class AccountApprovals implements OnInit {
  pendingAccounts: PendingAccount[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionUserId: number | null = null;

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadPendingAccounts();
  }

  approveAccount(account: PendingAccount): void {
    this.runAction(account.userId, 'approve');
  }

  rejectAccount(account: PendingAccount): void {
    this.runAction(account.userId, 'reject');
  }

  formatDate(value: string): string {
    return new Date(value).toLocaleDateString('en-CA', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  isActionRunning(account: PendingAccount): boolean {
    return this.actionUserId === account.userId;
  }

  private loadPendingAccounts(): void {
    this.adminService.getPendingAccounts().subscribe({
      next: (accounts) => {
        this.pendingAccounts = accounts;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.errorMessage = getApiErrorMessage(error, 'Unable to load pending accounts.');
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  private runAction(userId: number, action: 'approve' | 'reject'): void {
    this.actionUserId = userId;
    this.errorMessage = '';
    this.successMessage = '';

    const request = action === 'approve'
      ? this.adminService.approveAccount(userId)
      : this.adminService.rejectAccount(userId);

    request.subscribe({
      next: (account) => {
        this.pendingAccounts = this.pendingAccounts.filter((item) => item.userId !== userId);
        this.successMessage = action === 'approve'
          ? `${account.companyName} approved successfully.`
          : `${account.companyName} rejected.`;
        this.actionUserId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.errorMessage = getApiErrorMessage(error, `Unable to ${action} account.`);
        this.actionUserId = null;
        this.changeDetectorRef.detectChanges();
      },
    });
  }
}
