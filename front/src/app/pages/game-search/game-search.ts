import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { IgdbGame } from '../../games/game';
import { GameApi } from '../../games/game-api';

/** Finds a game in IGDB. The title is in the address, so the Back button finds the results again */
@Component({
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  selector: 'app-game-search',
  templateUrl: './game-search.html',
})
export class GameSearch {
  private readonly gameApi = inject(GameApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly params = toSignal(this.route.queryParamMap, { requireSync: true });

  protected readonly title = computed(() =>
    (this.params().get('titre') ?? '').trim().slice(0, 100),
  );
  protected readonly games = this.gameApi.search(this.title);
  protected readonly form = inject(NonNullableFormBuilder).group({ title: [''] });

  /** Id of the game being copied, one at a time */
  protected readonly copiedId = signal<number | null>(null);
  protected readonly copyFailed = signal(false);

  constructor() {
    effect(() => this.form.setValue({ title: this.title() }));
  }

  protected search(): void {
    this.copyFailed.set(false);
    const titre = this.form.getRawValue().title.trim() || null;
    this.router.navigate([], { relativeTo: this.route, queryParams: { titre } });
  }

  protected choose(game: IgdbGame): void {
    if (this.copiedId() !== null) {
      return;
    }
    this.copyFailed.set(false);
    this.copiedId.set(game.igdbId);
    this.gameApi.copy(game.igdbId).subscribe({
      next: (copy) => this.router.navigateByUrl(`/catalogue/${copy.id}/ranger`),
      error: () => {
        this.copiedId.set(null);
        this.copyFailed.set(true);
      },
    });
  }
}
