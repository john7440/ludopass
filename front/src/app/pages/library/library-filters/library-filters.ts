import { Component, effect, inject, input, output } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Platform, PLATFORMS, Status, STATUSES } from '../../../library/library-entry';
import { LibraryQuery, LibrarySort, SORTS } from '../../../library/library-query';

/** Search, filters and sort of the library */
@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-library-filters',
  templateUrl: './library-filters.html',
})
export class LibraryFilters {
  readonly query = input.required<LibraryQuery>();
  readonly queryChange = output<LibraryQuery>();

  protected readonly statuses = Object.entries(STATUSES);
  protected readonly platforms = Object.entries(PLATFORMS);
  protected readonly sorts = Object.entries(SORTS);

  protected readonly form = inject(NonNullableFormBuilder).group({
    title: [''],
    status: ['' as Status | ''],
    platform: ['' as Platform | ''],
    sort: ['TITLE' as LibrarySort],
  });

  constructor() {
    // The address decides: the form also follows the Back button of the browser
    effect(() => {
      const { title, status, platform, sort } = this.query();
      this.form.setValue({ title, status, platform, sort });
    });
  }

  /** Every change goes back to the first page */
  protected apply(): void {
    const values = this.form.getRawValue();
    this.queryChange.emit({ ...values, title: values.title.trim(), page: 0 });
  }
}
