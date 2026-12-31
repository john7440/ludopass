import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap } from 'rxjs';

interface Account {
  username: string;
}

/** Who is signed in: the session itself is in a cookie that JavaScript cannot read */
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly http = inject(HttpClient);
  private readonly current = signal<string | null>(null);

  /** Name of the signed-in player, or null */
  readonly username = this.current.asReadonly();

  /** Asks the API who is signed in. Its answer also brings the CSRF cookie, even on a 401 */
  load(): Observable<string | null> {
    return this.http.get<Account>('/api/me').pipe(
      map((account) => account.username),
      catchError(() => of(null)),
      tap((username) => this.current.set(username)),
    );
  }

  register(username: string, password: string): Observable<string | null> {
    return this.load().pipe(
      switchMap(() => this.http.post<Account>('/api/accounts', { username, password })),
      switchMap(() => this.login(username, password)),
    );
  }

  login(username: string, password: string): Observable<string | null> {
    // Spring Security reads a classic form here, not JSON
    const form = new HttpParams({ fromObject: { username, password } });
    return this.load().pipe(
      switchMap(() => this.http.post<void>('/api/login', form)),
      switchMap(() => this.load()),
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/logout', null).pipe(tap(() => this.forget()));
  }

  forget(): void {
    this.current.set(null);
  }
}
