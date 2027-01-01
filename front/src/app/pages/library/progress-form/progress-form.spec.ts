import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LibraryEntry } from '../../../library/library-entry';
import { ProgressForm } from './progress-form';

describe('ProgressForm', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<ProgressForm>;
  let page: HTMLElement;
  const entry: LibraryEntry = {
    id: 7,
    game: { id: 1, title: 'Celeste', releaseDate: null, imageUrl: null },
    platform: 'PC',
    status: 'PLAYING',
    rating: 8,
    hoursPlayed: 5,
    finishedOn: null,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ProgressForm],
      providers: [provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProgressForm);
    fixture.componentRef.setInput('entry', entry);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function saveWithHours(hours: string): void {
    const field = page.querySelector<HTMLInputElement>('#progress-hours')!;
    field.value = hours;
    field.dispatchEvent(new Event('input'));
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    fixture.detectChanges();
  }

  it('starts with the current values and sends empty hours as null', () => {
    expect(page.querySelector<HTMLSelectElement>('#progress-status')?.value).toBe('PLAYING');
    expect(page.querySelector<HTMLSelectElement>('#progress-rating')?.value).toBe('8');

    saveWithHours('');

    const request = http.expectOne({ method: 'PUT', url: '/api/library/7/progress' });
    expect(request.request.body).toEqual({ status: 'PLAYING', rating: 8, hoursPlayed: null });
  });

  //---------------------------------------------------------------------------------------------------------
  it.each(['-1', '1,5', 'abc', '100000'])('refuses %s hours and sends nothing', (hours) => {
    saveWithHours(hours);

    expect(page.querySelector('#progress-hours-error')?.textContent).toContain('nombre entier');
  });

  //------------------------------------------------------------
  it('keeps the form when the API is down', () => {
    saveWithHours('12');
    http.expectOne('/api/library/7/progress').flush(null, { status: 504, statusText: 'Timeout' });
    fixture.detectChanges();

    expect(page.querySelector('[role=alert]')?.textContent).toContain("n'ont pas été enregistrés");
    expect(page.querySelector<HTMLInputElement>('#progress-hours')?.value).toBe('12');
  });
});
