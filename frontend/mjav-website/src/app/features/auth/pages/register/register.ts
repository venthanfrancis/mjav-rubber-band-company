import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/services/auth';
import { getApiErrorMessage } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-register',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  message = '';
  errorMessage = '';
  isSubmitting = false;

  registerForm;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService
  ) {
    this.registerForm = this.formBuilder.group({
      companyName: ['', [Validators.required, Validators.maxLength(160)]],
      fullName: ['', [Validators.required, Validators.maxLength(120)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(160)]],
      phoneNumber: ['', [Validators.required, Validators.maxLength(40)]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
      confirmPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    });
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const formValue = this.registerForm.value;
    const password = formValue.password ?? '';
    const confirmPassword = formValue.confirmPassword ?? '';

    if (password !== confirmPassword) {
      this.errorMessage = 'Passwords do not match.';
      return;
    }

    this.message = '';
    this.errorMessage = '';
    this.isSubmitting = true;

    this.authService.registerCustomer({
      companyName: (formValue.companyName ?? '').trim(),
      fullName: (formValue.fullName ?? '').trim(),
      email: (formValue.email ?? '').trim().toLowerCase(),
      phoneNumber: (formValue.phoneNumber ?? '').trim(),
      password,
      confirmPassword,
    }).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.message = response.message || 'Your account has been created successfully and is waiting for admin approval. You can close this page. We will notify you after your account is approved.';
        this.registerForm.reset();
      },
      error: (error) => {
        this.isSubmitting = false;
        this.errorMessage = getApiErrorMessage(error, 'Unable to create account.');
      },
    });
  }

  isInvalid(controlName: keyof typeof this.registerForm.controls): boolean {
    const control = this.registerForm.controls[controlName];
    return control.invalid && control.touched;
  }

  getErrorMessage(controlName: keyof typeof this.registerForm.controls): string {
    const control = this.registerForm.controls[controlName];

    if (control.hasError('required')) {
      return 'This field is required.';
    }

    if (control.hasError('email')) {
      return 'Enter a valid email address.';
    }

    if (control.hasError('minlength')) {
      return 'Password must be at least 8 characters.';
    }

    if (control.hasError('maxlength')) {
      return 'This field is too long.';
    }

    return '';
  }
}
