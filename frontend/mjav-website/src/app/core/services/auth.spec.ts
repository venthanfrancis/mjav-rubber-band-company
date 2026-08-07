import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService, LoginResponse } from './auth';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const validUser: LoginResponse = {
    userId: 1,
    fullName: 'Test Customer',
    email: 'customer@example.com',
    role: 'CUSTOMER',
    message: 'Login successful',
    token: 'fake-jwt-token'
  };

  beforeEach(() => {
    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('reports logged out when nothing is stored', () => {
    expect(service.isLoggedIn()).toBeFalse();
    expect(service.getCurrentUser()).toBeNull();
    expect(service.getUserRole()).toBeNull();
    expect(service.getToken()).toBeNull();
  });

  it('stores the logged-in user after a successful login', () => {
    service.login({ email: validUser.email, password: 'secret' }).subscribe();

    const request = httpMock.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush(validUser);

    expect(service.isLoggedIn()).toBeTrue();
    expect(service.getCurrentUser()).toEqual(validUser);
    expect(service.getUserRole()).toBe('CUSTOMER');
    expect(service.getToken()).toBe('fake-jwt-token');
  });

  it('clears the stored user on logout', () => {
    localStorage.setItem('mjav_logged_in_user', JSON.stringify(validUser));

    service.logout();

    expect(service.isLoggedIn()).toBeFalse();
    expect(service.getCurrentUser()).toBeNull();
  });

  it('treats malformed JSON in storage as logged out and clears it', () => {
    localStorage.setItem('mjav_logged_in_user', '{not-json');

    expect(service.getCurrentUser()).toBeNull();
    expect(localStorage.getItem('mjav_logged_in_user')).toBeNull();
  });

  it('treats an incomplete stored user as logged out and clears it', () => {
    localStorage.setItem('mjav_logged_in_user', JSON.stringify({ email: 'no-token@example.com' }));

    expect(service.getCurrentUser()).toBeNull();
    expect(localStorage.getItem('mjav_logged_in_user')).toBeNull();
  });

  it('rejects a stored user with an unrecognized role', () => {
    localStorage.setItem('mjav_logged_in_user', JSON.stringify({ ...validUser, role: 'SUPERUSER' }));

    expect(service.getCurrentUser()).toBeNull();
  });

  it('hasRole returns true only when the current role is in the allowed list', () => {
    localStorage.setItem('mjav_logged_in_user', JSON.stringify(validUser));

    expect(service.hasRole(['CUSTOMER'])).toBeTrue();
    expect(service.hasRole(['ADMIN', 'STAFF'])).toBeFalse();
  });

  it('hasRole returns false when nobody is logged in', () => {
    expect(service.hasRole(['CUSTOMER', 'ADMIN', 'STAFF'])).toBeFalse();
  });
});
