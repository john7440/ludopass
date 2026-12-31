import { Component, input, output } from '@angular/core';

/** Previous and next buttons, hidden when there is only one page */
@Component({ selector: 'app-pager', templateUrl: './pager.html' })
export class Pager {
  readonly page = input.required<number>();
  readonly totalPages = input.required<number>();
  readonly pageChange = output<number>();
}
