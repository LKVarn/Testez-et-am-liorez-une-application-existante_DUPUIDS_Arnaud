import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
 
import { RegisterComponent } from './register.component';
import { UserService } from '../../core/service/user.service';
import { UserMockService } from '../../core/service/user-mock.service';
 
describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let userService: UserService;
 
  const validForm = {
    firstName: 'Jean',
    lastName: 'Dupont',
    login: 'jean',
    password: 'motdepasse',
  };
 
  beforeEach(async () => {
    jest.spyOn(console, 'error').mockImplementation(() => {});

    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        { provide: UserService, useClass: UserMockService },
      ],
    }).compileComponents();
 
    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    userService = TestBed.inject(UserService);
    fixture.detectChanges();
  });
 
  it('should create', () => {
    expect(component).toBeTruthy();
  });
 
  it('should mark form as invalid when empty', () => {
    expect(component.registerForm.invalid).toBe(true);
  });
 
  it('should not call register when form is invalid', () => {
    const registerSpy = jest.spyOn(userService, 'register');
 
    component.onSubmit();
 
    expect(component.submitted).toBe(true);
    expect(registerSpy).not.toHaveBeenCalled();
  });
 
  it('should reset the form', () => {
    component.registerForm.patchValue(validForm);
    component.submitted = true;
 
    component.onReset();
 
    expect(component.submitted).toBe(false);
    expect(component.registerForm.value.firstName).toBeNull();
  });
 
  it('should call register when the form is valid', () => {
    const registerSpy = jest.spyOn(userService, 'register').mockReturnValue(of({}));
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(registerSpy).toHaveBeenCalledWith(validForm);
  });
 
  it('should go to login page after successful registration', () => {
    jest.spyOn(userService, 'register').mockReturnValue(of({}));
    const router = TestBed.inject(Router);
    const navigateSpy = jest.spyOn(router, 'navigate');
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });
 
  it('should display message when login already exists (409)', () => {
    jest.spyOn(userService, 'register').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 409 }))
    );
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('409');
    expect(component.errorMessage).toContain('déjà utilisé');
  });
 
  it('should display message when too many requests (429)', () => {
    jest.spyOn(userService, 'register').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 429 }))
    );
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('429');
  });
 
  it('should display message when data is invalid (400)', () => {
    jest.spyOn(userService, 'register').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 400 }))
    );
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('400');
  });
 
  it('should display message on server error (500)', () => {
    jest.spyOn(userService, 'register').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500 }))
    );
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('500');
  });
 
  it('should display generic message on other errors', () => {
    jest.spyOn(userService, 'register').mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 418 }))
    );
 
    component.registerForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('inscription a échoué');
  });
});