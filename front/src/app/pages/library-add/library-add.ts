import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  FormControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Game } from '../../games/game';
import { GameApi } from '../../games/game-api';
import { LibraryApi } from '../../library/library-api';
import { Platform, PLATFORMS, Status, STATUSES } from '../../library/library-entry';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-library-add',
  templateUrl: './library-add.html',
})
export class LibraryAdd {
  private readonly libraryApi = inject(LibraryApi);
  private readonly router = inject(Router);

  protected readonly game = inject(GameApi).get(
    inject(ActivatedRoute).snapshot.paramMap.get('gameId')!,
  );
  protected readonly platforms = Object.entries(PLATFORMS);
  protected readonly statuses = Object.entries(STATUSES);

  protected readonly form = inject(NonNullableFormBuilder).group({
    platform: new FormControl<Platform | ''>('', {
      nonNullable: true,
      validators: Validators.required,
    }),
    status: new FormControl<Status>('TO_PLAY', { nonNullable: true }),
  });

  protected readonly saving = signal(false);
  protected readonly failed = signal(false);
  protected readonly platformError = signal<string | null>(null);

  protected save(game: Game, platformField: HTMLSelectElement): void {
    if (this.saving()) {
      return;
    }
    this.failed.set(false);
    this.platformError.set(null);
    const { platform, status } = this.form.getRawValue();
    if (!platform) {
      this.platformError.set('Choisissez une plateforme');
      platformField.focus();
      return;
    }

    this.saving.set(true);
    this.libraryApi.add({ gameId: game.id, platform, status }).subscribe({
      next: () => this.router.navigateByUrl('/', { info: { addedTitle: game.title } }),
      error: (response: HttpErrorResponse) => {
        this.saving.set(false);
        const message: string | undefined = response.error?.errors?.platform;
        if (message) {
          this.platformError.set(message);
          platformField.focus();
        } else {
          this.failed.set(true);
        }
      },
    });
  }
}
