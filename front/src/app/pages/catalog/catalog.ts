import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { GameApi } from '../../games/game-api';

@Component({ imports: [DatePipe, RouterLink], selector: 'app-home', templateUrl: './home.html' })
export class Home {
  protected readonly page = signal(0);
  protected readonly games = inject(GameApi).list(this.page);

  /** Title given by the add page, just after a game was saved */
  protected readonly added = inject(Router).currentNavigation()?.extras.info as
    { addedTitle: string } | undefined;

  /** The buttons disappear while the page loads, so the keyboard focus moves to the title */
  protected goTo(page: number, title: HTMLElement): void {
    this.page.set(page);
    title.focus();
  }
}
