import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { GameSearch } from './game-search';

describe('GameSearch', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<GameSearch>;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [GameSearch],
      providers: [provideRouter([]), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(GameSearch);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  async function search(title: string): Promise<void> {
    const input = page.querySelector<HTMLInputElement>('#igdb-title')!;
    input.value = title;
    input.dispatchEvent(new Event('input'));
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await new Promise((resolve) => setTimeout(resolve));
    fixture.detectChanges();
  }

  //--------------------------------------------------------------------
  it('sends nothing for an empty title', async () => {
    await search('   ');

    http.expectNone(() => true);
  });

  //--------------------------------------------------------------------
  it('shows the results, then copies the chosen game', async () => {
    await search(' celeste ');
    expect(TestBed.inject(Router).url).toBe('/?titre=celeste');
    http
      .expectOne('/api/igdb/games?title=celeste')
      .flush([{ igdbId: 26226, title: 'Celeste', releaseDate: '2018-01-25', imageUrl: null }]);
    await fixture.whenStable();
    expect(page.querySelector('[role=status]')?.textContent).toContain('1 jeu trouvé');

    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    page.querySelector<HTMLButtonElement>('li button')!.click();
    http.expectOne({ method: 'POST', url: '/api/igdb/games/26226' }).flush({ id: 7 });

    expect(navigate).toHaveBeenCalledWith('/catalogue/7/ranger');
  });

  //--------------------------------------------------------------------
  it('still offers to add the game by hand when IGDB is down', async () => {
    await search('celeste');
    http
      .expectOne('/api/igdb/games?title=celeste')
      .flush(null, { status: 503, statusText: 'Service Unavailable' });
    await fixture.whenStable();

    expect(page.querySelector('[role=alert]')?.textContent).toContain('indisponible');
    expect(page.querySelector('a[href="/catalogue/ajouter"]')).not.toBeNull();
  });
});
