import { HttpClient, httpResource, HttpResourceRef } from '@angular/common/http';
import { inject, Injectable, Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { Game, GamePage, GameRequest } from './game';

@Injectable({ providedIn: 'root' })
export class GameApi {
  private readonly http = inject(HttpClient);

  /** Loads the page again each time its number changes */
  list(page: Signal<number>): HttpResourceRef<GamePage | undefined> {
    return httpResource<GamePage>(() => ({ url: '/api/games', params: { page: page() } }));
  }

  get(id: string): HttpResourceRef<Game | undefined> {
    return httpResource<Game>(() => `/api/games/${id}`);
  }

  create(game: GameRequest): Observable<Game> {
    return this.http.post<Game>('/api/games', game);
  }
}
