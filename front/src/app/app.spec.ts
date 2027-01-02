import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Session } from './account/session';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  async function open(url: string, username: string | null = 'jonathan') {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClientTesting()],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(Session).load().subscribe();
    const answer = username ? { status: 200, statusText: 'OK' } : { status: 401, statusText: 'No' };
    http.expectOne('/api/me').flush({ username }, answer);

    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl(url);
    fixture.detectChanges();
    return { fixture, http, page: fixture.nativeElement as HTMLElement };
  }

  //-----------------------------------------------------------------------------
  it('shows the navigation and the home page', async () => {
    const { page } = await open('/');

    expect(page.querySelector('nav a')?.textContent).toContain('Ma collection');
    expect(page.querySelector('nav a')?.getAttribute('aria-current')).toBe('page');
    expect(page.querySelector('h1')?.textContent).toContain('Ma collection');
  });

  //--------------------------------------------------------------------------------------
  it('shows the not found page for an unknown address', async () => {
    const { page } = await open('/nowhere');

    expect(page.querySelector('h1')?.textContent).toContain('Page introuvable');
    expect(page.querySelector('main a')?.getAttribute('href')).toBe('/');
  });

  //-----------------------------------------------------------------------
  it('sends a visitor to the login page', async () => {
    const { page } = await open('/catalogue/ajouter', null);

    expect(TestBed.inject(Router).url).toBe('/connexion');
    expect(page.querySelector('h1')?.textContent).toBe('Se connecter');
  });

  //-------------------------------------------------------------------------
  it('signs out, then shows the login page', async () => {
    const { fixture, http, page } = await open('/nowhere');
    expect(page.querySelector('header')?.textContent).toContain('jonathan');

    page.querySelector<HTMLButtonElement>('header button')!.click();
    http.expectOne({ method: 'POST', url: '/api/logout' }).flush(null);
    await fixture.whenStable();

    expect(TestBed.inject(Router).url).toBe('/connexion');
    expect(page.querySelector('header')?.textContent).not.toContain('jonathan');
  });


  //-------------------------------------------------------------------------
  it('moves the focus to the content of a new page, not after a filter', async () => {
    const { page } = await open('/nowhere');
    const link = page.querySelector<HTMLElement>('nav a')!;

    link.focus();
    await TestBed.inject(Router).navigateByUrl('/nowhere?page=2');
    expect(document.activeElement).toBe(link);

    await TestBed.inject(Router).navigateByUrl('/elsewhere');
    expect(document.activeElement).toBe(page.querySelector('main'));
  });
});
