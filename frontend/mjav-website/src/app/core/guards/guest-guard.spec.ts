import { TestBed } from '@angular/core/testing';
import { Router, UrlTree } from '@angular/router';
import { AuthService, UserRole } from '../services/auth';
import { guestGuard } from './guest-guard';

describe('guestGuard', () => {
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;
  let fakeUrlTree: UrlTree;

  beforeEach(() => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['isLoggedIn', 'getUserRole']);
    routerSpy = jasmine.createSpyObj('Router', ['createUrlTree']);
    fakeUrlTree = {} as UrlTree;
    routerSpy.createUrlTree.and.returnValue(fakeUrlTree);

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    });
  });

  function runGuard() {
    return TestBed.runInInjectionContext(() => guestGuard({} as never, {} as never));
  }

  it('allows access when nobody is logged in', () => {
    authServiceSpy.isLoggedIn.and.returnValue(false);

    expect(runGuard()).toBeTrue();
  });

  it('redirects a logged-in customer to the customer dashboard', () => {
    authServiceSpy.isLoggedIn.and.returnValue(true);
    authServiceSpy.getUserRole.and.returnValue('CUSTOMER' as UserRole);

    expect(runGuard()).toBe(fakeUrlTree);
    expect(routerSpy.createUrlTree).toHaveBeenCalledWith(['/customer/dashboard']);
  });

  it('redirects a logged-in admin to the admin dashboard', () => {
    authServiceSpy.isLoggedIn.and.returnValue(true);
    authServiceSpy.getUserRole.and.returnValue('ADMIN' as UserRole);

    expect(runGuard()).toBe(fakeUrlTree);
    expect(routerSpy.createUrlTree).toHaveBeenCalledWith(['/admin/dashboard']);
  });

  it('redirects a logged-in staff member to the admin dashboard', () => {
    authServiceSpy.isLoggedIn.and.returnValue(true);
    authServiceSpy.getUserRole.and.returnValue('STAFF' as UserRole);

    expect(runGuard()).toBe(fakeUrlTree);
    expect(routerSpy.createUrlTree).toHaveBeenCalledWith(['/admin/dashboard']);
  });

  it('falls back to /home when a logged-in user has no recognized role', () => {
    authServiceSpy.isLoggedIn.and.returnValue(true);
    authServiceSpy.getUserRole.and.returnValue(null);

    expect(runGuard()).toBe(fakeUrlTree);
    expect(routerSpy.createUrlTree).toHaveBeenCalledWith(['/home']);
  });
});
