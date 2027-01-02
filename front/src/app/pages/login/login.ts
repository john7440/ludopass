import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Session } from '../../account/session';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-login',
  templateUrl: './login.html',
})
export class Login {
  private readonly session = inject(Session);
  private readonly router = inject(Router);

  protected readonly form = inject(NonNullableFormBuilder).group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  protected readonly passwordShown = signal(false);
  protected readonly sending = signal(false);
  protected readonly error = signal<string | null>(null);

  protected send(): void {
    if (this.sending()) {
      return;
    }
    this.error.set(null);
    if (this.form.invalid) {
      this.error.set('Saisissez votre nom et votre mot de passe');
      return;
    }

    this.sending.set(true);
    const { username, password } = this.form.getRawValue();
    this.session.login(username, password).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (response: HttpErrorResponse) => {
        this.sending.set(false);
        this.error.set(this.messageOf(response.status));
      },
    });
  }

  //------------------helper-------------------
  private messageOf(status: number): string {
    switch (status) {
      case 401:
        return 'Nom ou mot de passe incorrect';
      case 429:
        return "Trop d'essais. Réessayez dans 15 minutes";
      default:
        return "Connexion impossible. L'API est peut-être arrêtée, réessayez dans un instant";
    }
  }
}
