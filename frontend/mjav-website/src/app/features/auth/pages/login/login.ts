import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, UserRole } from '../../../../core/services/auth';

@Component({
  selector: 'app-login',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  loginError = '';
  isSubmitting = false;

  loginForm;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.loginForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const email = this.loginForm.value.email ?? '';
    const password = this.loginForm.value.password ?? '';

    this.loginError = '';
    this.isSubmitting = true;

    this.authService.login({ email, password }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.router.navigateByUrl(this.getRedirectUrl(response.role));
      },
      error: () => {
        this.isSubmitting = false;
        this.loginError = 'Invalid email or password.';
      }
    });
  }

  private getRedirectUrl(role: UserRole | null): string {
    if (role === 'CUSTOMER') {
      return '/customer/dashboard';
    }

    if (role === 'ADMIN' || role === 'STAFF') {
      return '/admin/dashboard';
    }

    return '/home';
  }
}
