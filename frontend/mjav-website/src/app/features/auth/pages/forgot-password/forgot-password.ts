import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/services/auth';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-forgot-password',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPassword {
  message = '';
  errorMessage = '';
  isSubmitting = false;

  forgotPasswordForm;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService
  ) {
    this.forgotPasswordForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
    });
  }

  onSubmit(): void {
    if (this.forgotPasswordForm.invalid) {
      this.forgotPasswordForm.markAllAsTouched();
      return;
    }

    const email = this.forgotPasswordForm.value.email ?? '';

    this.message = '';
    this.errorMessage = '';
    this.isSubmitting = true;

    this.authService.forgotPassword({ email }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.message = response.message || 'Password reset link sent.';
      },
      error: (error) => {
        this.isSubmitting = false;
        this.errorMessage = getApiErrorMessage(error, 'Unable to send password reset link.');
      },
    });
  }

  isEmailInvalid(): boolean {
    const emailControl = this.forgotPasswordForm.controls.email;
    return emailControl.invalid && emailControl.touched;
  }

  getEmailErrorMessage(): string {
    const emailControl = this.forgotPasswordForm.controls.email;

    if (emailControl.hasError('required')) {
      return 'Email address is required.';
    }

    if (emailControl.hasError('email')) {
      return 'Enter a valid email address.';
    }

    return '';
  }
}
