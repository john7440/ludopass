import { DatePipe } from '@angular/common';
import { afterNextRender, Component, computed, inject, Injector, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { LibraryQuery, readQuery, writeQuery } from '../../library/library-query';
import { LibraryFilters } from './library-filters/library-filters';
import { LibraryApi } from '../../library/library-api';
import { LibraryEntry, PLATFORMS, STATUSES } from '../../library/library-entry';
import { Pager } from '../../shared/pager';
import { ProgressForm } from './progress-form/progress-form';

@Component({
  imports: [DatePipe, LibraryFilters, Pager, ProgressForm, RouterLink],
  selector: 'app-library',
  templateUrl: './library.html',
})
export class Library {
  private readonly libraryApi = inject(LibraryApi);
  private readonly injector = inject(Injector);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly params = toSignal(this.route.queryParamMap, { requireSync: true });

  protected readonly platforms = PLATFORMS;
  protected readonly statuses = STATUSES;
  protected readonly query = computed(() => readQuery(this.params()));
  protected readonly filtered = computed(() => {
    const { title, status, platform } = this.query();
    return !!(title || status || platform);
  });
  protected readonly entries = this.libraryApi.list(this.query);
  protected readonly message = signal(this.addedMessage());
  protected readonly removeFailed = signal(false);

  /** Id of the line being edited, one at a time */
  protected readonly editedId = signal<number | null>(null);

  /** Changes the address, and the list follows */
  protected search(query: LibraryQuery): void {
    this.message.set(null);
    this.editedId.set(null);
    this.router.navigate([], { relativeTo: this.route, queryParams: writeQuery(query) });
  }

  /** The buttons disappear while the page loads, so the keyboard focus moves to the title */
  protected goTo(page: number, title: HTMLElement): void {
    this.search({ ...this.query(), page });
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
        const query = this.query();
        if (isLastOfPage && query.page > 0) {
          this.search({ ...query, page: query.page - 1 });
        } else {
          this.entries.reload();
        }
        this.message.set(`" ${entry.game.title} " a été retiré`);
        title.focus();
      },
      error: () => this.removeFailed.set(true),
    });
  }

  /** The add page gives the title of the game it has just saved */
  private addedMessage(): string | null {
    const info = this.router.currentNavigation()?.extras.info as { addedTitle: string } | undefined;
    return info ? `" ${info.addedTitle} " est dans votre collection` : null;
  }
}
