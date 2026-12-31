import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { LibraryAdd } from './library-add';

describe('LibraryAdd', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<LibraryAdd>;
  let page: HTMLElement;

  beforeEach(async () => {
    const route = { snapshot: { paramMap: convertToParamMap({ gameId: '7' }) } };
    TestBed.configureTestingModule({
      imports: [LibraryAdd],
      providers: [
        provideRouter([]),
        provideHttpClientTesting(),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(LibraryAdd);
    page = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne('/api/games/7').flush({ id: 7, title: 'Celeste' });
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function save(platform: string): void {
    const field = page.querySelector<HTMLSelectElement>('#platform')!;
    field.value = platform;
    field.dispatchEvent(new Event('change'));
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    fixture.detectChanges();
  }

  //--------------------------------------------------------------------
  it('asks for a platform before sending anything', () => {
    save('');

    expect(page.querySelector('#platform-error')?.textContent).toBe('Choisissez une plateforme');
  });

  //--------------------------------------------------------------------
  it('adds the game, then shows the library', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);

    save('PC');
    const request = http.expectOne({ method: 'POST', url: '/api/library' });
    expect(request.request.body).toEqual({ gameId: 7, platform: 'PC', status: 'TO_PLAY' });
    request.flush({});

    expect(navigate).toHaveBeenCalledWith('/', { info: { addedTitle: 'Celeste' } });
  });

  //--------------------------------------------------------------------
  it('shows that the game is already in the library', () => {
    save('PC');
    http
      .expectOne('/api/library')
      .flush({ errors: { platform: 'Déjà là' } }, { status: 409, statusText: 'Conflict' });
    fixture.detectChanges();

    expect(page.querySelector('#platform-error')?.textContent).toBe('Déjà là');
  });
});
