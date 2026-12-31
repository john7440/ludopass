import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { LibraryApi } from '../../library/library-api';
import { LibraryEntry, PLATFORMS, STATUSES } from '../../library/library-entry';
import { Pager } from '../../shared/pager';

@Component({ imports: [Pager, RouterLink], selector: 'app-library', templateUrl: './library.html' })
export class Library {
  private readonly libraryApi = inject(LibraryApi);

  protected readonly platforms = PLATFORMS;
  protected readonly statuses = STATUSES;
  protected readonly page = signal(0);
  protected readonly entries = this.libraryApi.list(this.page);
  protected readonly message = signal(this.addedMessage());
  protected readonly removeFailed = signal(false);

  /** The buttons disappear while the page loads, so the keyboard focus moves to the title */
  protected goTo(page: number, title: HTMLElement): void {
    this.message.set(null);
    this.page.set(page);
    title.focus();
  }

  protected remove(entry: LibraryEntry, isLastOfPage: boolean, title: HTMLElement): void {
    if (!confirm(`Retirer " ${entry.game.title} " de votre collection ?`)) {
      return;
    }
    this.message.set(null);
    this.removeFailed.set(false);
    this.libraryApi.remove(entry.id).subscribe({
      next: () => {
        this.message.set(`" ${entry.game.title} " a été retiré`);
        if (isLastOfPage && this.page() > 0) {
          this.page.update((page) => page - 1);
        } else {
          this.entries.reload();
        }
        title.focus();
      },
      error: () => this.removeFailed.set(true),
    });
  }

  /** The add page gives the title of the game it has just saved */
  private addedMessage(): string | null {
    const info = inject(Router).currentNavigation()?.extras.info as
      { addedTitle: string } | undefined;
    return info ? `" ${info.addedTitle} " est dans votre collection` : null;
  }
}
