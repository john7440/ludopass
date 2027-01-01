import { HttpClient, httpResource, HttpResourceRef } from '@angular/common/http';
import { inject, Injectable, Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { LibraryEntry, LibraryEntryRequest, LibraryPage, Progress } from './library-entry';
import { LibraryQuery } from './library-query';

@Injectable({ providedIn: 'root' })
export class LibraryApi {
  private readonly http = inject(HttpClient);

  /** Loads the list again each time the query changes */
  list(query: Signal<LibraryQuery>): HttpResourceRef<LibraryPage | undefined> {
    return httpResource<LibraryPage>(() => ({ url: '/api/library', params: { ...query() } }));
  }

  add(entry: LibraryEntryRequest): Observable<LibraryEntry> {
    return this.http.post<LibraryEntry>('/api/library', entry);
  }

  updateProgress(id: number, progress: Progress): Observable<LibraryEntry> {
    return this.http.put<LibraryEntry>(`/api/library/${id}/progress`, progress);
  }

  remove(id: number): Observable<void> {
    return this.http.delete<void>(`/api/library/${id}`);
  }
}
