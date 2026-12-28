import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  async function open(url: string): Promise<HTMLElement> {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl(url);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  it('shows the navigation and the home page', async () => {
    const page = await open('/');

    expect(page.querySelector('nav a')?.textContent).toContain('Accueil');
    expect(page.querySelector('nav a')?.getAttribute('aria-current')).toBe('page');
    expect(page.querySelector('h1')?.textContent).toContain('Ma ludothèque');
  });

  it('shows the not found page for an unknown address', async () => {
    const page = await open('/nowhere');

    expect(page.querySelector('h1')?.textContent).toContain('Page introuvable');
    expect(page.querySelector('main a')?.getAttribute('href')).toBe('/');
  });
});
