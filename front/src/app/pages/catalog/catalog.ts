import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GameApi } from '../../games/game-api';
import { Pager } from '../../shared/pager';

@Component({
  imports: [DatePipe, Pager, RouterLink],
  selector: 'app-catalog',
  templateUrl: './catalog.html',
})
export class Catalog {
  protected readonly page = signal(0);
  protected readonly games = inject(GameApi).list(this.page);

  /** The buttons disappear while the page loads, so the keyboard focus moves to the title */
  protected goTo(page: number, title: HTMLElement): void {
    this.page.set(page);
    title.focus();
  }
}
