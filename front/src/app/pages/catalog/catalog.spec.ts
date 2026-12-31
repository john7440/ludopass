import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Catalog } from './catalog';

describe('Catalog', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<Catalog>;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Catalog],
      providers: [provideRouter([]), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Catalog);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  async function answer(pageNumber: number, titles: string[], totalPages = 1): Promise<void> {
    http.expectOne(`/api/games?page=${pageNumber}`).flush({
      content: titles.map((title, id) => ({ id, title, releaseDate: null, imageUrl: null })),
      page: { size: 20, number: pageNumber, totalElements: titles.length, totalPages },
    });
    await fixture.whenStable();
  }

  function button(text: string): HTMLButtonElement {
    return [...page.querySelectorAll('button')].find((item) => item.textContent?.includes(text))!;
  }

  //-------------------------------------------------------------------------------
  it('shows the loading message, then the games', async () => {
    expect(page.textContent).toContain('Chargement des jeux');

    await answer(0, ['Celeste', 'Hades']);

    const titles = [...page.querySelectorAll('li h2')].map((title) => title.textContent);
    expect(titles).toEqual(['Celeste', 'Hades']);
    expect(page.textContent).not.toContain('Chargement des jeux');
  });

  //--------------------------------------------------------------------------
  it('shows a message when there is no game', async () => {
    await answer(0, [], 0);

    expect(page.textContent).toContain("Aucun jeu pour l'instant");
  });

  //-----------------------------------------------------------------------------------
  it('shows the failure of the API and tries again', async () => {
    http.expectOne('/api/games?page=0').flush(null, { status: 500, statusText: 'Error' });
    await fixture.whenStable();
    expect(page.querySelector('[role=alert]')?.textContent).toContain('Impossible de charger');

    button('Réessayer').click();
    fixture.detectChanges();
    await answer(0, ['Celeste']);

    expect(page.querySelector('[role=alert]')).toBeNull();
    expect(page.querySelector('li h2')?.textContent).toBe('Celeste');
  });

  //----------------------------------------------------------
  it('loads the next page', async () => {
    await answer(0, ['Celeste'], 2);

    button('Suivant').click();
    fixture.detectChanges();
    await answer(1, ['Hades'], 2);

    expect(page.querySelector('li h2')?.textContent).toBe('Hades');
    expect(button('Suivant').disabled).toBe(true);
  });
});
