import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminService, AdminUser } from '../../../../core/services/admin';

@Component({
  selector: 'app-user-management',
  imports: [],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css',
})
export class UserManagement implements OnInit {
  users: AdminUser[] = [];
  isLoading = true;
  errorMessage = '';

  constructor(
    private adminService: AdminService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.adminService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users;
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load users.';
        this.isLoading = false;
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

  getStatusLabel(active: boolean): string {
    return active ? 'Active' : 'Inactive';
  }

  getStatusClass(active: boolean): string {
    return active ? 'status-active' : 'status-inactive';
  }

  getLinkedAccount(role: string): string {
    if (role === 'ADMIN') {
      return 'Internal admin account';
    }

    if (role === 'STAFF') {
      return 'Operations team';
    }

    return 'Customer portal account';
  }
}
