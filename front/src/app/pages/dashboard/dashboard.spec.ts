import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Dashboard } from './dashboard';

const empty = {
  byStatus: { WISHLIST: 0, TO_PLAY: 0, PLAYING: 0, FINISHED: 0, DROPPED: 0 },
  hoursPlayed: 0,
  averageRating: null,
  finishedByMonth: [{ month: '2027-01', count: 0 }],
};

describe('Dashboard', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<Dashboard>;
  let page: HTMLElement;

  beforeEach(() => {
    registerLocaleData(localeFr);
    TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideRouter([]),
        provideHttpClientTesting(),
        { provide: LOCALE_ID, useValue: 'fr' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Dashboard);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  async function answer(data: object): Promise<void> {
    http.expectOne('/api/dashboard').flush({ ...empty, ...data });
    await fixture.whenStable();
  }

  /** The label and the number of each line, as a screen reader finds them */
  function lines(table: Element): string[] {
    return [...table.querySelectorAll('tbody tr')].map((line) =>
      [...line.querySelectorAll('th, td:not([aria-hidden])')]
        .map((cell) => cell.textContent!.trim())
        .join(' '),
    );
  }

  //-------------------------------------------------------------------------------
  it('writes every number, next to its bar', async () => {
    await answer({
      byStatus: { ...empty.byStatus, PLAYING: 1, FINISHED: 4 },
      hoursPlayed: 1250,
      averageRating: 8.333,
      finishedByMonth: [
        { month: '2026-12', count: 3 },
        { month: '2027-01', count: 0 },
      ],
    });

    const [byStatus, byMonth] = page.querySelectorAll('table');
    expect(lines(byStatus)).toEqual([
      'Envie 0',
      'À jouer 0',
      'En cours 1',
      'Terminé 4',
      'Abandonné 0',
    ]);
    expect(lines(byMonth)).toEqual(['décembre 2026 3', 'janvier 2027 0']);
    expect(page.querySelector('dl')?.textContent).toContain('8,3/10');
    expect(byStatus.querySelector('a')?.getAttribute('href')).toBe('/?statut=WISHLIST');
  });

  //-------------------------------------------------------------------------------
  it('offers to add a first game when the library is empty', async () => {
    await answer({});

    expect(page.textContent).toContain('Votre collection est vide');
    expect(page.querySelector('table')).toBeNull();
  });

  //-------------------------------------------------------------------------------
  it('shows the failure of the API', async () => {
    http.expectOne('/api/dashboard').flush(null, { status: 500, statusText: 'Error' });
    await fixture.whenStable();

    expect(page.querySelector('[role=alert]')?.textContent).toContain('Impossible de charger');
  });
});
