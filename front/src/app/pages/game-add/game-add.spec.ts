import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { GameAdd } from './game-add';

describe('GameAdd', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<GameAdd>;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [GameAdd],
      providers: [provideRouter([]), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(GameAdd);
    page = fixture.nativeElement;
    document.body.append(page);
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    page.remove();
  });

  function fill(id: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>(`#${id}`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function save(): void {
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    fixture.detectChanges();
  }

  //----------------------------------------------------------------------------
  it('shows the errors under the fields and sends nothing', () => {
    fill('title', '   ');
    fill('image-url', 'celeste.jpg');
    save();

    expect(page.querySelector('#title-error')?.textContent).toBe('Le titre est obligatoire');
    expect(page.querySelector('#image-url-error')?.textContent).toContain('http://');
    expect(page.querySelector('#title')?.getAttribute('aria-invalid')).toBe('true');
    expect(document.activeElement?.id).toBe('title');
  });

  //-------------------------------------------------------------------
  it('saves the game, then goes back to the list', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fill('title', 'Celeste');
    fill('release-date', '2018-01-25');
    save();

    const request = http.expectOne({ method: 'POST', url: '/api/games' });
    expect(request.request.body).toEqual({
      title: 'Celeste',
      releaseDate: '2018-01-25',
      imageUrl: null,
    });
    request.flush({ id: 1, title: 'Celeste', releaseDate: '2018-01-25', imageUrl: null });

    expect(navigate).toHaveBeenCalledWith('/', { info: { addedTitle: 'Celeste' } });
  });

  //-----------------------------------------------------------------------
  it('shows under the field the error sent by the API', () => {
    fill('title', 'Celeste');
    save();
    http
      .expectOne('/api/games')
      .flush({ errors: { title: 'Titre refusé' } }, { status: 400, statusText: 'Bad Request' });
    fixture.detectChanges();

    expect(page.querySelector('#title-error')?.textContent).toBe('Titre refusé');
  });

  //------------------------------------------------------------
  it('keeps the form when the API is down', () => {
    fill('title', 'Celeste');
    save();
    http.expectOne('/api/games').flush(null, { status: 504, statusText: 'Gateway Timeout' });
    fixture.detectChanges();

    expect(page.querySelector('[role=alert]')?.textContent).toContain("n'a pas été enregistré");
    expect(page.querySelector<HTMLInputElement>('#title')?.value).toBe('Celeste');
  });
});
