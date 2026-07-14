import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService, UserRole } from '../../../../core/services/auth';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-login',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  loginError = '';
  loginMessage = '';
  isSubmitting = false;

  loginForm;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.loginForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });

    if (this.route.snapshot.queryParamMap.get('sessionExpired') === 'true') {
      this.loginMessage = 'Your session expired. Please sign in again to continue.';
    }
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const email = this.loginForm.value.email ?? '';
    const password = this.loginForm.value.password ?? '';

    this.loginError = '';
    this.loginMessage = '';
    this.isSubmitting = true;

    this.authService.login({ email, password }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.router.navigateByUrl(this.getRedirectUrl(response.role));
      },
      error: (error) => {
        this.isSubmitting = false;
        this.loginError = getApiErrorMessage(error, 'Invalid email or password.');
      }
    });
  }

  isEmailInvalid(): boolean {
    const emailControl = this.loginForm.controls.email;
    return emailControl.invalid && emailControl.touched;
  }

  isPasswordInvalid(): boolean {
    const passwordControl = this.loginForm.controls.password;
    return passwordControl.invalid && passwordControl.touched;
  }

  getEmailErrorMessage(): string {
    const emailControl = this.loginForm.controls.email;

    if (emailControl.hasError('required')) {
      return 'Email address is required.';
    }

    if (emailControl.hasError('email')) {
      return 'Enter a valid email address.';
    }

    return '';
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
