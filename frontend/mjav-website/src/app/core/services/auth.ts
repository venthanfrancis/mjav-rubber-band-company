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

        return JSON.parse(userJson) as LoginResponse;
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
}
