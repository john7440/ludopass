import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Session } from './account/session';

@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  private readonly session = inject(Session);
  private readonly router = inject(Router);

  protected readonly username = this.session.username;
  protected readonly logoutFailed = signal(false);

  private readonly main = viewChild.required<ElementRef<HTMLElement>>('contenu');
  private path: string | null = null;

  constructor() {
    this.router.events.pipe(takeUntilDestroyed()).subscribe((event) => {
      if (event instanceof NavigationEnd) {
        this.startFromContent(event.urlAfterRedirects.split('?')[0]);
      }
    });
  }

  /** On a new page, the keyboard and the screen readers start from the content. A filter is not a new page */
  private startFromContent(path: string): void {
    if (this.path !== null && this.path !== path) {
      this.main().nativeElement.focus();
    }
    this.path = path;
  }

  protected logout(): void {
    this.logoutFailed.set(false);
    this.session.logout().subscribe({
      next: () => this.router.navigateByUrl('/connexion'),
      error: () => this.logoutFailed.set(this.username() !== null),
    });
  }
}
