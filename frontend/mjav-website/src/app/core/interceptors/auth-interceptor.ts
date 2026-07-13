import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
    const authService = inject(AuthService);
    const router = inject(Router);
    const token = authService.getToken();

    if (!token) {
        return next(request).pipe(
            catchError((error) => handleUnauthorizedError(error, request.url, authService, router))
        );
    }

    const authenticatedRequest = request.clone({
        setHeaders: {
            Authorization: `Bearer ${token}`
        }
    });

    return next(authenticatedRequest).pipe(
        catchError((error) => handleUnauthorizedError(error, request.url, authService, router))
    );
};

function handleUnauthorizedError(
    error: unknown,
    requestUrl: string,
    authService: AuthService,
    router: Router
) {
    if (error instanceof HttpErrorResponse && error.status === 401 && !requestUrl.includes('/api/auth/login')) {
        authService.logout();
        router.navigateByUrl('/login?sessionExpired=true');
    }

    return throwError(() => error);
}
