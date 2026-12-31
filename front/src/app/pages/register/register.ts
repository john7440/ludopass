import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Session } from '../../account/session';

type FieldName = 'username' | 'password';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-register',
  templateUrl: './register.html',
})
export class Register {
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  /** Same rules as RegisterRequest in the API, which also checks the size in bytes */
  protected readonly form = inject(NonNullableFormBuilder).group({
    username: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9_-]{3,30}$/)]],
    password: ['', [Validators.required, Validators.minLength(12)]],
  });

  protected readonly passwordShown = signal(false);
  protected readonly sending = signal(false);
  protected readonly failed = signal(false);

  protected errorOf(name: FieldName): string | null {
    const field = this.form.controls[name];
    if (!field.errors || !field.touched) {
      return null;
    }
    if (field.errors['server']) {
      return field.errors['server'];
    }
    return name === 'username'
      ? 'De 3 à 30 caractères : lettres sans accent, chiffres, - ou _'
      : 'Trop court : 12 caractères au minimum';
  }

  protected send(): void {
    if (this.sending()) {
      return;
    }
    this.failed.set(false);
    if (this.form.invalid) {
      this.showErrors();
      return;
    }

    this.sending.set(true);
    const { username, password } = this.form.getRawValue();
    this.session.register(username, password).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (response: HttpErrorResponse) => this.showFailure(response),
    });
  }

  private showFailure(response: HttpErrorResponse): void {
    this.sending.set(false);
    const errors: Partial<Record<FieldName, string>> | undefined = response.error?.errors;
    if (!errors) {
      this.failed.set(true);
      return;
    }
    for (const [name, message] of Object.entries(errors)) {
      this.form.get(name)?.setErrors({ server: message });
    }
    this.showErrors();
  }

  private showErrors(): void {
    this.form.markAllAsTouched();
    this.host.nativeElement.querySelector<HTMLElement>('input.ng-invalid')?.focus();
  }
}
