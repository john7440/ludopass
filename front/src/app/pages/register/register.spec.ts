import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { throwError } from 'rxjs';
import { Session } from '../../account/session';
import { Register } from './register';

describe('Register', () => {
  let fixture: ComponentFixture<Register>;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [Register], providers: [provideRouter([])] });
    fixture = TestBed.createComponent(Register);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  function send(username: string, password: string): void {
    for (const [id, value] of Object.entries({ username, password })) {
      const input = page.querySelector<HTMLInputElement>(`#${id}`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    fixture.detectChanges();
  }

  //-----------------------------------------------------------------------------
  it('shows the errors under the fields and sends nothing', () => {
    const register = vi.spyOn(TestBed.inject(Session), 'register');

    send('jo', 'trop-court');

    expect(page.querySelector('#username-error')?.textContent).toContain('De 3 à 30 caractères');
    expect(page.querySelector('#password-error')?.textContent).toContain('12 caractères');
    expect(register).not.toHaveBeenCalled();
  });

  //-------------------------------------------------------
  it('shows that the name is taken', () => {
    vi.spyOn(TestBed.inject(Session), 'register').mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 409,
            error: { errors: { username: 'Ce nom est déjà pris' } },
          }),
      ),
    );

    send('jonathan', 'une-phrase-assez-longue');

    expect(page.querySelector('#username-error')?.textContent).toBe('Ce nom est déjà pris');
  });
});
