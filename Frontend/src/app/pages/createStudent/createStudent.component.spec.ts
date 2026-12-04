import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
 
import { CreateStudentComponent } from './createStudent.component';
import { StudentService } from '../../core/service/student.service';
import { StudentMockService } from '../../core/service/student-mock.service';
 
describe('CreateStudentComponent', () => {
  let component: CreateStudentComponent;
  let fixture: ComponentFixture<CreateStudentComponent>;
  let studentService: StudentService;
 
  const validForm = {
    firstName: 'Marie',
    lastName: 'Martin',
    section: '6ème A',
  };
 
  beforeEach(async () => {
    jest.spyOn(console, 'error').mockImplementation(() => {});
 
    await TestBed.configureTestingModule({
      imports: [CreateStudentComponent],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        { provide: StudentService, useClass: StudentMockService },
      ],
    }).compileComponents();
 
    fixture = TestBed.createComponent(CreateStudentComponent);
    component = fixture.componentInstance;
    studentService = TestBed.inject(StudentService);
    fixture.detectChanges();
  });
 
  it('should create', () => {
    expect(component).toBeTruthy();
  });
 
  it('should mark form as invalid when empty', () => {
    expect(component.createStudentForm.invalid).toBe(true);
  });
 
  it('should not call createStudent when form is invalid', () => {
    const createSpy = jest.spyOn(studentService, 'createStudent');
 
    component.onSubmit();
 
    expect(component.submitted).toBe(true);
    expect(createSpy).not.toHaveBeenCalled();
  });
 
  it('should reset the form', () => {
    component.createStudentForm.patchValue(validForm);
    component.submitted = true;
    component.errorMessage = 'erreur';
 
    component.onReset();
 
    expect(component.submitted).toBe(false);
    expect(component.errorMessage).toBe('');
    expect(component.createStudentForm.value.firstName).toBe('');
  });
 
  it('should call createStudent when the form is valid', () => {
    const createSpy = jest.spyOn(studentService, 'createStudent').mockReturnValue(of({}));
 
    component.createStudentForm.setValue(validForm);
    component.onSubmit();
 
    expect(createSpy).toHaveBeenCalledWith(validForm);
  });
 
  it('should go to user list after successful creation', () => {
    jest.spyOn(studentService, 'createStudent').mockReturnValue(of({}));
    const router = TestBed.inject(Router);
    const navigateSpy = jest.spyOn(router, 'navigate');
 
    component.createStudentForm.setValue(validForm);
    component.onSubmit();
 
    expect(navigateSpy).toHaveBeenCalledWith(['/dashboard/userList']);
  });
 
  it('should display an error message when creation fails', () => {
    jest.spyOn(studentService, 'createStudent').mockReturnValue(
      throwError(() => new Error('API error'))
    );
 
    component.createStudentForm.setValue(validForm);
    component.onSubmit();
 
    expect(component.errorMessage).toContain('échoué');
  });
});