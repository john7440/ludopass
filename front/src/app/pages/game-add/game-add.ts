import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { GameApi } from '../../games/game-api';

type FieldName = 'title' | 'releaseDate' | 'imageUrl';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-game-add',
  templateUrl: './game-add.html',
})
export class GameAdd {
  private readonly gameApi = inject(GameApi);
  private readonly router = inject(Router);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  /** Same rules as GameRequest in the API */
  protected readonly form = inject(NonNullableFormBuilder).group({
    title: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(200)]],
    releaseDate: [''],
    imageUrl: ['', [Validators.pattern(/^https?:\/\/\S+$/), Validators.maxLength(500)]],
  });

  protected readonly saving = signal(false);
  protected readonly failed = signal(false);

  protected errorOf(name: FieldName): string | null {
    const field = this.form.controls[name];
    if (!field.errors || !field.touched) {
      return null;
    }
    if (field.errors['server']) {
      return field.errors['server'];
    }
    if (field.errors['maxlength']) {
      return `${field.errors['maxlength'].requiredLength} caractères au maximum`;
    }
    return name === 'title'
      ? 'Le titre est obligatoire'
      : "L'adresse doit commencer par http:// ou https://";
  }

  protected save(): void {
    if (this.saving()) {
      return;
    }
    this.failed.set(false);
    if (this.form.invalid) {
      this.showErrors();
      return;
    }

    this.saving.set(true);
    const { title, releaseDate, imageUrl } = this.form.getRawValue();
    this.gameApi
      .create({ title, releaseDate: releaseDate || null, imageUrl: imageUrl || null })
      .subscribe({
        next: (game) => this.router.navigateByUrl('/', { info: { addedTitle: game.title } }),
        error: (response: HttpErrorResponse) => this.showFailure(response),
      });
  }

  private showFailure(response: HttpErrorResponse): void {
    this.saving.set(false);
    const errors: Partial<Record<FieldName, string>> | undefined = response.error?.errors;
    if (response.status !== 400 || !errors) {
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
