import { Injectable } from '@angular/core';

export type UserRole = 'CUSTOMER' | 'ADMIN' | 'STAFF';

export interface LoggedInUser {
    email: string;
    role: UserRole;
    name: string;
}

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private readonly storageKey = 'mjav_logged_in_user';

    login(email: string, password: string): boolean {
        if (password !== 'Password@123') {
            return false;
        }

        const user = this.getFakeUser(email);

        if (!user) {
            return false;
        }

        localStorage.setItem(this.storageKey, JSON.stringify(user));
        return true;
    }

    logout(): void {
        localStorage.removeItem(this.storageKey);
    }

    isLoggedIn(): boolean {
        return this.getCurrentUser() !== null;
    }

    getCurrentUser(): LoggedInUser | null {
        const userJson = localStorage.getItem(this.storageKey);

        if (!userJson) {
            return null;
        }

        return JSON.parse(userJson) as LoggedInUser;
    }

    getUserRole(): UserRole | null {
        return this.getCurrentUser()?.role ?? null;
    }

    hasRole(allowedRoles: string[]): boolean {
        const role = this.getUserRole();
        return role !== null && allowedRoles.includes(role);
    }

    private getFakeUser(email: string): LoggedInUser | null {
        const users: LoggedInUser[] = [
            {
                email: 'customer@mjav.ca',
                role: 'CUSTOMER',
                name: 'MJAV Customer'
            },
            {
                email: 'admin@mjav.ca',
                role: 'ADMIN',
                name: 'MJAV Admin'
            },
            {
                email: 'staff@mjav.ca',
                role: 'STAFF',
                name: 'MJAV Staff'
            }
        ];

        return users.find((user) => user.email === email) ?? null;
    }
}