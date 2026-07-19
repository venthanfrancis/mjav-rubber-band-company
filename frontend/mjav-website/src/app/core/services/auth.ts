import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

export type UserRole = 'CUSTOMER' | 'ADMIN' | 'STAFF';

export interface LoginRequest {
    email: string;
    password: string;
}

export interface LoginResponse {
    userId: number;
    fullName: string;
    email: string;
    role: UserRole;
    message: string;
    token: string;
}

export interface ForgotPasswordRequest {
    email: string;
}

export interface ResetPasswordRequest {
    token: string;
    newPassword: string;
    confirmPassword: string;
}

export interface RegisterCustomerRequest {
    companyName: string;
    fullName: string;
    email: string;
    phoneNumber: string;
    password: string;
    confirmPassword: string;
}

export interface AuthMessageResponse {
    message: string;
}

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private readonly apiUrl = '/api/auth';
    private readonly storageKey = 'mjav_logged_in_user';

    constructor(private http: HttpClient) { }

    login(request: LoginRequest): Observable<LoginResponse> {
        return this.http.post<LoginResponse>(`${this.apiUrl}/login`, request).pipe(
            tap((response) => {
                localStorage.setItem(this.storageKey, JSON.stringify(response));
            })
        );
    }

    forgotPassword(request: ForgotPasswordRequest): Observable<AuthMessageResponse> {
        return this.http.post<AuthMessageResponse>(`${this.apiUrl}/forgot-password`, request);
    }

    resetPassword(request: ResetPasswordRequest): Observable<AuthMessageResponse> {
        return this.http.post<AuthMessageResponse>(`${this.apiUrl}/reset-password`, request);
    }

    registerCustomer(request: RegisterCustomerRequest): Observable<AuthMessageResponse> {
        return this.http.post<AuthMessageResponse>(`${this.apiUrl}/register`, request);
    }

    logout(): void {
        localStorage.removeItem(this.storageKey);
    }

    isLoggedIn(): boolean {
        return this.getCurrentUser() !== null;
    }

    getCurrentUser(): LoginResponse | null {
        const userJson = localStorage.getItem(this.storageKey);

        if (!userJson) {
            return null;
        }

        try {
            const user = JSON.parse(userJson) as LoginResponse;

            if (this.isValidLoginResponse(user)) {
                return user;
            }
        } catch {
            localStorage.removeItem(this.storageKey);
            return null;
        }

        localStorage.removeItem(this.storageKey);
        return null;
    }

    getUserRole(): UserRole | null {
        return this.getCurrentUser()?.role ?? null;
    }

    getToken(): string | null {
        return this.getCurrentUser()?.token ?? null;
    }

    hasRole(allowedRoles: string[]): boolean {
        const role = this.getUserRole();
        return role !== null && allowedRoles.includes(role);
    }

    private isValidLoginResponse(user: LoginResponse): boolean {
        return Boolean(
            user &&
            typeof user.userId === 'number' &&
            typeof user.fullName === 'string' &&
            typeof user.email === 'string' &&
            typeof user.token === 'string' &&
            ['CUSTOMER', 'ADMIN', 'STAFF'].includes(user.role)
        );
    }
}
