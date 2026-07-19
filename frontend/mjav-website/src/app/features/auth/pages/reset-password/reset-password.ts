import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/services/auth';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-reset-password',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css',
})
export class ResetPassword {
  message = '';
  errorMessage = '';
  isSubmitting = false;
  token = '';

  resetPasswordForm;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private route: ActivatedRoute
  ) {
    this.token = this.route.snapshot.queryParamMap.get('token') ?? '';
    this.errorMessage = this.token ? '' : 'Invalid or expired reset link.';

    this.resetPasswordForm = this.formBuilder.group({
      newPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
      confirmPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    });
  }

  onSubmit(): void {
    if (!this.token) {
      this.errorMessage = 'Invalid or expired reset link.';
      return;
    }

    if (this.resetPasswordForm.invalid) {
      this.resetPasswordForm.markAllAsTouched();
      return;
    }

    const newPassword = this.resetPasswordForm.value.newPassword ?? '';
    const confirmPassword = this.resetPasswordForm.value.confirmPassword ?? '';

    if (newPassword !== confirmPassword) {
      this.errorMessage = 'Passwords do not match.';
      return;
    }

    this.message = '';
    this.errorMessage = '';
    this.isSubmitting = true;

    this.authService.resetPassword({ token: this.token, newPassword, confirmPassword }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.message = response.message || 'Password changed successfully.';
        this.resetPasswordForm.reset();
      },
      error: (error) => {
        this.isSubmitting = false;
        this.errorMessage = getApiErrorMessage(error, 'Invalid or expired reset link.');
      },
    });
  }

  isNewPasswordInvalid(): boolean {
    const passwordControl = this.resetPasswordForm.controls.newPassword;
    return passwordControl.invalid && passwordControl.touched;
  }

  isConfirmPasswordInvalid(): boolean {
    const passwordControl = this.resetPasswordForm.controls.confirmPassword;
    return passwordControl.invalid && passwordControl.touched;
  }

  getPasswordErrorMessage(controlName: 'newPassword' | 'confirmPassword'): string {
    const passwordControl = this.resetPasswordForm.controls[controlName];

    if (passwordControl.hasError('required')) {
      return controlName === 'newPassword' ? 'New password is required.' : 'Confirm password is required.';
    }

    if (passwordControl.hasError('minlength')) {
      return 'Password must be at least 8 characters.';
    }

    if (passwordControl.hasError('maxlength')) {
      return 'Password must be 72 characters or less.';
    }

    return '';
  }
}
