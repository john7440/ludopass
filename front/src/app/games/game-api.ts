import { HttpClient, httpResource, HttpResourceRef } from '@angular/common/http';
import { inject, Injectable, Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { Game, GamePage, GameRequest, IgdbGame } from './game';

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

  /** Asks IGDB through our API, which keeps the secret. An empty title sends nothing */
  search(title: Signal<string>): HttpResourceRef<IgdbGame[] | undefined> {
    return httpResource<IgdbGame[]>(() =>
      title() ? { url: '/api/igdb/games', params: { title: title() } } : undefined,
    );
  }

  /** Copies a game of IGDB in the catalogue, and answers the copy */
  copy(igdbId: number): Observable<Game> {
    return this.http.post<Game>(`/api/igdb/games/${igdbId}`, null);
  }
}
