import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, UserRole } from '../services/auth';

export const guestGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isLoggedIn()) {
    return true;
  }

  return router.createUrlTree([getRedirectUrl(authService.getUserRole())]);
};

function getRedirectUrl(role: UserRole | null): string {
  if (role === 'CUSTOMER') {
    return '/customer/dashboard';
  }

  if (role === 'ADMIN' || role === 'STAFF') {
    return '/admin/dashboard';
  }

  return '/home';
}
