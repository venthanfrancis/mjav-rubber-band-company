import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AdminService, AdminUser, CreateAdminUserRequest } from '../../../../core/services/admin';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-user-management',
  imports: [],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css',
})
export class UserManagement implements OnInit {
  users: AdminUser[] = [];
  expandedUserIds = new Set<number>();
  isLoading = true;
  errorMessage = '';
  successMessage = '';
  actionErrorMessage = '';
  roleOptions = ['CUSTOMER', 'STAFF', 'ADMIN'];
  isUserFormOpen = false;
  isSavingUser = false;
  roleFormUser: AdminUser | null = null;
  isUpdatingRole = false;
  updatingStatusUserId: number | null = null;
  userForm: CreateAdminUserRequest = this.createEmptyUserForm();
  roleForm = {
    role: 'CUSTOMER',
  };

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

  toggleUserDetails(user: AdminUser): void {
    if (this.expandedUserIds.has(user.userId)) {
      this.expandedUserIds.delete(user.userId);
      return;
    }

    this.expandedUserIds.add(user.userId);
  }

  isUserExpanded(user: AdminUser): boolean {
    return this.expandedUserIds.has(user.userId);
  }

  openCreateUserForm(): void {
    this.isUserFormOpen = true;
    this.roleFormUser = null;
    this.userForm = this.createEmptyUserForm();
    this.successMessage = '';
    this.actionErrorMessage = '';
  }

  closeCreateUserForm(): void {
    this.isUserFormOpen = false;
    this.isSavingUser = false;
    this.userForm = this.createEmptyUserForm();
  }

  createUser(): void {
    this.successMessage = '';
    this.actionErrorMessage = '';

    if (
      !this.userForm.fullName.trim() ||
      !this.userForm.email.trim() ||
      !this.userForm.password.trim()
    ) {
      this.actionErrorMessage = 'Full name, email, and password are required.';
      return;
    }

    if (!this.isValidEmail(this.userForm.email)) {
      this.actionErrorMessage = 'Enter a valid email address.';
      return;
    }

    if (this.userForm.password.length < 8) {
      this.actionErrorMessage = 'Password must be at least 8 characters.';
      return;
    }

    this.isSavingUser = true;

    this.adminService.createUser({
      ...this.userForm,
      email: this.userForm.email.trim().toLowerCase(),
    }).subscribe({
      next: (user) => {
        this.users = [user, ...this.users];
        this.successMessage = `${user.fullName} created successfully.`;
        this.closeCreateUserForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to create user.');
        this.isSavingUser = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  openRoleForm(user: AdminUser): void {
    this.roleFormUser = user;
    this.isUserFormOpen = false;
    this.roleForm = {
      role: user.role,
    };
    this.successMessage = '';
    this.actionErrorMessage = '';
  }

  closeRoleForm(): void {
    this.roleFormUser = null;
    this.isUpdatingRole = false;
  }

  updateUserRole(): void {
    if (!this.roleFormUser) {
      this.actionErrorMessage = 'Select a user before changing role.';
      return;
    }

    this.isUpdatingRole = true;
    this.successMessage = '';
    this.actionErrorMessage = '';

    this.adminService.updateUserRole(this.roleFormUser.userId, this.roleForm.role).subscribe({
      next: (user) => {
        this.upsertUser(user);
        this.successMessage = `${user.fullName} role updated to ${user.role}.`;
        this.closeRoleForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update user role.');
        this.isUpdatingRole = false;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  toggleUserStatus(user: AdminUser): void {
    this.successMessage = '';
    this.actionErrorMessage = '';
    this.updatingStatusUserId = user.userId;

    this.adminService.updateUserStatus(user.userId, !user.active).subscribe({
      next: (updatedUser) => {
        this.upsertUser(updatedUser);
        this.successMessage = `${updatedUser.fullName} marked as ${this.getStatusLabel(updatedUser.active)}.`;
        this.updatingStatusUserId = null;
        this.changeDetectorRef.detectChanges();
      },
      error: (error) => {
        this.actionErrorMessage = getApiErrorMessage(error, 'Unable to update user status.');
        this.updatingStatusUserId = null;
        this.changeDetectorRef.detectChanges();
      },
    });
  }

  isUpdatingStatus(user: AdminUser): boolean {
    return this.updatingStatusUserId === user.userId;
  }

  private createEmptyUserForm(): CreateAdminUserRequest {
    return {
      fullName: '',
      email: '',
      password: '',
      role: 'CUSTOMER',
    };
  }

  private isValidEmail(email: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
  }

  private upsertUser(user: AdminUser): void {
    const existingIndex = this.users.findIndex((existingUser) => existingUser.userId === user.userId);

    if (existingIndex >= 0) {
      this.users[existingIndex] = user;
      return;
    }

    this.users = [user, ...this.users];
  }
}
