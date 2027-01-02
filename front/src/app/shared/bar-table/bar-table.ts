import { Component, computed, input } from '@angular/core';
import { Params, RouterLink } from '@angular/router';

export interface Bar {
  label: string;
  value: number;
  /** Filters of the library to open from this line */
  query?: Params;
}

/** A bar chart that is also a table: the numbers are always written, the bars only help to compare */
@Component({
  imports: [RouterLink],
  selector: 'app-bar-table',
  templateUrl: './bar-table.html',
  styleUrl: './bar-table.css',
})
export class BarTable {
  readonly caption = input.required<string>();
  readonly labelTitle = input.required<string>();
  readonly bars = input.required<Bar[]>();

  /** The longest bar takes the whole width */
  protected readonly max = computed(() => Math.max(1, ...this.bars().map((bar) => bar.value)));
}
