import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth';
import { roleGuard } from './role-guard';

describe('roleGuard', () => {
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;
  let fakeUrlTree: UrlTree;

  beforeEach(() => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['hasRole']);
    routerSpy = jasmine.createSpyObj('Router', ['createUrlTree']);
    fakeUrlTree = {} as UrlTree;
    routerSpy.createUrlTree.and.returnValue(fakeUrlTree);

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    });
  });

  function runGuard(roles: string[]) {
    const route = { data: { roles } } as unknown as ActivatedRouteSnapshot;
    return TestBed.runInInjectionContext(() => roleGuard(route, {} as never));
  }

  it('allows access when the current role is in the allowed list', () => {
    authServiceSpy.hasRole.and.returnValue(true);

    expect(runGuard(['ADMIN', 'STAFF'])).toBeTrue();
    expect(authServiceSpy.hasRole).toHaveBeenCalledWith(['ADMIN', 'STAFF']);
  });

  it('redirects to /unauthorized when the current role is not allowed', () => {
    authServiceSpy.hasRole.and.returnValue(false);

    expect(runGuard(['ADMIN'])).toBe(fakeUrlTree);
    expect(routerSpy.createUrlTree).toHaveBeenCalledWith(['/unauthorized']);
  });
});
