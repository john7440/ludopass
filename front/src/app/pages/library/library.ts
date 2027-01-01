import { DatePipe } from '@angular/common';
import { afterNextRender, Component, inject, Injector, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { LibraryApi } from '../../library/library-api';
import { LibraryEntry, PLATFORMS, STATUSES } from '../../library/library-entry';
import { Pager } from '../../shared/pager';
import { ProgressForm } from './progress-form/progress-form';

@Component({
  imports: [DatePipe, Pager, ProgressForm, RouterLink],
  selector: 'app-library',
  templateUrl: './library.html',
})
export class Library {
  private readonly libraryApi = inject(LibraryApi);
  private readonly injector = inject(Injector);

  protected readonly platforms = PLATFORMS;
  protected readonly statuses = STATUSES;
  protected readonly page = signal(0);
  protected readonly entries = this.libraryApi.list(this.page);
  protected readonly message = signal(this.addedMessage());
  protected readonly removeFailed = signal(false);

  /** Id of the line being edited, one at a time */
  protected readonly editedId = signal<number | null>(null);

  /** The buttons disappear while the page loads, so the keyboard focus moves to the title */
  protected goTo(page: number, title: HTMLElement): void {
    this.message.set(null);
    this.editedId.set(null);
    this.page.set(page);
    title.focus();
  }

  protected edit(entry: LibraryEntry): void {
    this.message.set(null);
    this.editedId.set(entry.id);
  }

  /** Replaces the line with the answer of the API, without loading the page again */
  protected showSaved(saved: LibraryEntry): void {
    this.entries.update(
      (result) =>
        result && {
          ...result,
          content: result.content.map((entry) => (entry.id === saved.id ? saved : entry)),
        },
    );
    this.message.set(`" ${saved.game.title} " a été mis à jour`);
    this.closeForm(saved.id);
  }

  /** The form disappears, so the keyboard focus goes back to the button that opened it */
  protected closeForm(id: number): void {
    this.editedId.set(null);
    afterNextRender(() => document.getElementById(`edit-${id}`)?.focus(), {
      injector: this.injector,
    });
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
