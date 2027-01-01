import {
  HttpTestingController,
  provideHttpClientTesting,
  TestRequest,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Library } from './library';
import { provideRouter, Router } from '@angular/router';
import { LibraryQuery } from '../../library/library-query';

describe('Library', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<Library>;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Library],
      providers: [provideRouter([]), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Library);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  /** Lets the router change the address, without waiting for the answer of the API */
  async function settle(): Promise<void> {
    await new Promise((resolve) => setTimeout(resolve));
    fixture.detectChanges();
  }

  function expectList(query: Partial<LibraryQuery>): TestRequest {
    const all = { title: '', status: '', platform: '', sort: 'TITLE', page: 0, ...query };
    return http.expectOne(`/api/library?${new URLSearchParams(all as never)}`);
  }

  async function answer(pageNumber: number, titles: string[], totalPages = 1): Promise<void> {
    await settle();
    expectList({ page: pageNumber }).flush({
      content: titles.map((title, id) => ({
        id,
        game: { id, title, releaseDate: null, imageUrl: null },
        platform: 'PLAYSTATION',
        status: 'TO_PLAY',
        rating: null,
        hoursPlayed: null,
        finishedOn: null,
      })),
      page: { size: 20, number: pageNumber, totalElements: titles.length, totalPages },
    });
    await fixture.whenStable();
  }

  function click(text: string): void {
    const buttons = [...page.querySelectorAll('button')];
    buttons.find((button) => button.textContent?.includes(text))!.click();
    fixture.detectChanges();
  }

  //--------------------------------------------------------------------------------
  it('shows the platform and the status in French', async () => {
    await answer(0, ['Celeste']);

    expect(page.querySelector('li h2')?.textContent).toBe('Celeste');
    expect(page.querySelector('li p')?.textContent).toContain('PlayStation, à jouer');
  });

  //-----------------------------------------------------------------------------
  it('shows a message when the library is empty', async () => {
    await answer(0, [], 0);

    expect(page.textContent).toContain('Votre collection est vide');
  });

  //-------------------------------------------------------------------------
  it('removes a game after a confirmation', async () => {
    const confirm = vi.spyOn(window, 'confirm').mockReturnValue(false);
    await answer(0, ['Celeste', 'Hades']);

    click('Retirer Celeste');
    http.expectNone({ method: 'DELETE' });

    confirm.mockReturnValue(true);
    click('Retirer Celeste');
    http.expectOne({ method: 'DELETE', url: '/api/library/0' }).flush(null);
    fixture.detectChanges();
    await answer(0, ['Hades']);

    expect(page.querySelector('[role=status]')?.textContent).toContain('" Celeste " a été retiré');
  });

  //-------------------------------------------------------------------------------------------------
  it('goes back one page after removing the last game of a page', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await answer(0, ['Celeste'], 2);
    click('Suivant');
    await answer(1, ['Hades'], 2);

    click('Retirer Hades');
    http.expectOne({ method: 'DELETE' }).flush(null);
    fixture.detectChanges();

    await answer(0, ['Celeste']);
    expect(page.querySelector('li h2')?.textContent).toBe('Celeste');
  });

  //------------------------------------------------------------------------------------------------------------
  it('updates the line with the answer of the API, without loading the page again', async () => {
    await answer(0, ['Celeste']);

    click('Modifier Celeste');
    page.querySelector<HTMLSelectElement>('#progress-status')!.value = 'FINISHED';
    page.querySelector('#progress-status')!.dispatchEvent(new Event('change'));
    click('Enregistrer');
    http.expectOne({ method: 'PUT', url: '/api/library/0/progress' }).flush({
      id: 0,
      game: { id: 0, title: 'Celeste', releaseDate: null, imageUrl: null },
      platform: 'PLAYSTATION',
      status: 'FINISHED',
      rating: 9,
      hoursPlayed: 12,
      finishedOn: '2027-01-01',
    });
    fixture.detectChanges();

    expect(page.querySelector('app-progress-form')).toBeNull();
    expect(page.querySelector('li')?.textContent).toContain('terminé');
    expect(page.querySelector('li')?.textContent).toContain('9/10');
    expect(page.querySelector('li')?.textContent).toContain('12 h');
  });

  //-------------------------------------------------------------------------------
  it('puts the filters in the address, and goes back to the first page', async () => {
    await answer(0, ['Celeste'], 2);
    click('Suivant');
    await answer(1, ['Hades'], 2);

    page.querySelector<HTMLSelectElement>('#filter-status')!.value = 'PLAYING';
    page.querySelector('#filter-status')!.dispatchEvent(new Event('change', { bubbles: true }));
    await settle();

    expect(TestBed.inject(Router).url).toBe('/?statut=PLAYING');
    expectList({ status: 'PLAYING', page: 0 }).flush({ content: [], page: { totalElements: 0 } });
    await fixture.whenStable();
    expect(page.textContent).toContain('Aucun jeu ne correspond');
  });

  //-------------------------------------------------------------------------------
  it('reads the filters from the address', async () => {
    await answer(0, ['Celeste']);

    await TestBed.inject(Router).navigateByUrl('/?titre=zelda&tri=RATING&page=3');
    await settle();

    expectList({ title: 'zelda', sort: 'RATING', page: 2 });
    expect(page.querySelector<HTMLInputElement>('#filter-title')!.value).toBe('zelda');
    expect(page.querySelector<HTMLSelectElement>('#filter-sort')!.value).toBe('RATING');
  });
});
