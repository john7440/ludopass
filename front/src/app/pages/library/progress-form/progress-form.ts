import {
  afterNextRender,
  Component,
  ElementRef,
  inject,
  input,
  OnInit,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LibraryApi } from '../../../library/library-api';
import { LibraryEntry, Status, STATUSES } from '../../../library/library-entry';

/** Edits one line of the library, in place */
@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-progress-form',
  templateUrl: './progress-form.html',
})
export class ProgressForm implements OnInit {
  private readonly libraryApi = inject(LibraryApi);
  private readonly firstField = viewChild.required<ElementRef<HTMLSelectElement>>('firstField');

  readonly entry = input.required<LibraryEntry>();
  readonly saved = output<LibraryEntry>();
  readonly cancelled = output<void>();

  protected readonly statuses = Object.entries(STATUSES);
  protected readonly ratings = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];

  /** Empty text means no value. Same limits as ProgressRequest in the API */
  protected readonly form = inject(NonNullableFormBuilder).group({
    status: ['TO_PLAY' as Status],
    rating: [''],
    hoursPlayed: ['', Validators.pattern(/^\d{1,5}$/)],
  });

  protected readonly saving = signal(false);
  protected readonly failed = signal(false);

  constructor() {
    afterNextRender(() => this.firstField().nativeElement.focus());
  }

  ngOnInit(): void {
    const { status, rating, hoursPlayed } = this.entry();
    this.form.setValue({
      status,
      rating: rating?.toString() ?? '',
      hoursPlayed: hoursPlayed?.toString() ?? '',
    });
  }

  protected save(hoursField: HTMLInputElement): void {
    if (this.saving()) {
      return;
    }
    this.failed.set(false);
    if (this.form.invalid) {
      hoursField.focus();
      return;
    }

    this.saving.set(true);
    const { status, rating, hoursPlayed } = this.form.getRawValue();
    this.libraryApi
      .updateProgress(this.entry().id, {
        status,
        rating: rating ? Number(rating) : null,
        hoursPlayed: hoursPlayed ? Number(hoursPlayed) : null,
      })
      .subscribe({
        next: (entry) => this.saved.emit(entry),
        error: () => {
          this.saving.set(false);
          this.failed.set(true);
        },
      });
  }
}
