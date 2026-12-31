import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { Session } from './session';
import { sessionExpired } from './session-expired';

describe('Session', () => {
  let http: HttpTestingController;
  let session: Session;
  const refused = { status: 401, statusText: 'Unauthorized' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([sessionExpired])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    session = TestBed.inject(Session);
  });

  afterEach(() => http.verify());

  //------------------------------------------------------------------------------------
  it('gets the CSRF cookie before signing in, then reads the name', () => {
    session.login('Jonathan', 'a+b&c=d é').subscribe();

    http.expectOne('/api/me').flush(null, refused);
    const login = http.expectOne({ method: 'POST', url: '/api/login' });
    expect(login.request.detectContentTypeHeader()).toContain('x-www-form-urlencoded');
    expect(login.request.serializeBody()).toBe('username=Jonathan&password=a%2Bb%26c=d%20%C3%A9');
    login.flush(null);
    http.expectOne('/api/me').flush({ username: 'jonathan' });

    expect(session.username()).toBe('jonathan');
  });

  //------------------------------------------------------------------------------------
  it('goes back to the login page when the API has closed the session', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    session.load().subscribe();
    http.expectOne('/api/me').flush({ username: 'jonathan' });

    TestBed.inject(HttpClient)
      .get('/api/games')
      .subscribe({ error: () => undefined });
    http.expectOne('/api/games').flush(null, refused);

    expect(session.username()).toBeNull();
    expect(navigate).toHaveBeenCalledWith('/connexion');
  });
});
