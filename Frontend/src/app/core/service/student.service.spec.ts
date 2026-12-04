import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
 
import { StudentService } from './student.service';
 
describe('StudentService', () => {
  let service: StudentService;
  let httpTestingController: HttpTestingController;
 
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(StudentService);
    httpTestingController = TestBed.inject(HttpTestingController);
    sessionStorage.setItem('token', 'test-token');
  });
 
  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });
 
  it('should be created', () => {
    expect(service).toBeTruthy();
  });
 
  it('should send a POST request to create a student', () => {
    const newStudent = {
      firstName: 'Marie',
      lastName: 'Martin',
      section: '6ème A',
    };
 
    service.createStudent(newStudent).subscribe();
 
    const request = httpTestingController.expectOne('/api/student');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(newStudent);
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush({});
  });
 
  it('should send a GET request to fetch all students', () => {
    const students = [
      {
        id: 1,
        firstName: 'Marie',
        lastName: 'Martin',
        section: '6ème A',
        firstVisit: new Date(),
      },
    ];
 
    service.getStudents().subscribe((result) => {
      expect(result).toEqual(students);
    });
 
    const request = httpTestingController.expectOne('/api/students');
    expect(request.request.method).toBe('GET');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush(students);
  });
 
  it('should send a GET request to fetch one student by id', () => {
    const student = {
      id: '42',
      firstName: 'Paul',
      lastName: 'Durand',
      section: '5ème B',
      firstVisit: new Date(),
    };
 
    service.getStudentById('42').subscribe((result) => {
      expect(result).toEqual(student);
    });
 
    const request = httpTestingController.expectOne('/api/students/42');
    expect(request.request.method).toBe('GET');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush(student);
  });
 
  it('should send a PUT request to update a student', () => {
    const updatedStudent = {
      firstName: 'Paul',
      lastName: 'Durand',
      section: '5ème B',
    };
 
    service.updateStudent('42', updatedStudent).subscribe();
 
    const request = httpTestingController.expectOne('/api/students/42');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(updatedStudent);
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush({});
  });
 
  it('should send a DELETE request to remove a student', () => {
    service.deleteStudent(42).subscribe();
 
    const request = httpTestingController.expectOne('/api/students/42');
    expect(request.request.method).toBe('DELETE');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush(null);
  });
});