import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { throwError } from 'rxjs';
import { Session } from '../../account/session';
import { Login } from './login';

describe('Login', () => {
  function sendWithAnswer(status: number): string | null | undefined {
    TestBed.configureTestingModule({ imports: [Login], providers: [provideRouter([])] });
    vi.spyOn(TestBed.inject(Session), 'login').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status })),
    );
    const fixture = TestBed.createComponent(Login);
    const page: HTMLElement = fixture.nativeElement;
    fixture.detectChanges();
    for (const input of page.querySelectorAll<HTMLInputElement>('input.form-control')) {
      input.value = 'jonathan';
      input.dispatchEvent(new Event('input'));
    }
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    fixture.detectChanges();
    return page.querySelector('[role=alert]')?.textContent;
  }

  //---------------------------------------------------------------------------
  it('does not say if the name or the password is wrong', () => {
    expect(sendWithAnswer(401)).toBe('Nom ou mot de passe incorrect');
  });

  //----------------------------------------------------------
  it('tells to wait after too many tries', () => {
    expect(sendWithAnswer(429)).toContain('15 minutes');
  });

  //----------------------------------------------------------
  it('tells that the API is down', () => {
    expect(sendWithAnswer(504)).toContain('Connexion impossible');
  });
});
