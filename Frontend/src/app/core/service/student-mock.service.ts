import { Observable, of } from 'rxjs';
import { NewStudent } from './student.service';

export class StudentMockService {
    createStudent(student: NewStudent): Observable<unknown> {
        return of({});
    }
}