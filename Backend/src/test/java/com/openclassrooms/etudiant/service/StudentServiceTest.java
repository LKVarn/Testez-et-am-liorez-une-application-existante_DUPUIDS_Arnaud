package com.openclassrooms.etudiant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.repository.StudentRepository;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private VisiteService visiteService;

    private StudentService studentService;
    private Student student;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(studentRepository, visiteService);

        student = new Student();
        student.setId(1L);
        student.setFirstName("Lucas");
        student.setLastName("Martin");
        student.setSection("INFO");
    }

    // --- createStudent ---

    @Test
    void test_sets_first_visit_when_null_and_saves_student() {
        Date beforeCall = new Date();
        student.setFirstVisit(null);

        Student result = studentService.createStudent(student);

        Date afterCall = new Date();

        assertThat(result).isEqualTo("200");
        assertThat(student.getFirstVisit()).isBetween(beforeCall, afterCall, true, true);
        verify(studentRepository).save(student);
    }

    @Test
    void test_keeps_existing_first_visit_and_saves_student() {
        Date existingDate = new Date(1700000000000L);
        student.setFirstVisit(existingDate);

        Student result = studentService.createStudent(student);

        assertThat(result).isEqualTo("200");
        assertThat(student.getFirstVisit()).isEqualTo(existingDate);
        verify(studentRepository).save(student);
    }

    // --- getAllStudent ---

    @Test
    void test_returns_all_students() {
        Student secondStudent = new Student();
        secondStudent.setId(2L);
        when(studentRepository.findAll()).thenReturn(List.of(student, secondStudent));

        List<Student> result = studentService.getAllStudent();

        assertThat(result).hasSize(2).containsExactly(student, secondStudent);
        verify(studentRepository).findAll();
    }

    // --- deleteStudent ---

    @Test
    void test_deletes_visites_then_deletes_student_when_found() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(1L);

        verify(studentRepository).findById(1L);
        verify(visiteService).deleteAllVisitesByStudent(student);
        verify(studentRepository).delete(student);
    }

    @Test
    void test_throws_exception_when_deleting_unknown_student() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteStudent(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Student not found with id: 99");

        verify(visiteService, never()).deleteAllVisitesByStudent(any());
        verify(studentRepository, never()).delete(any());
    }

    // --- getStudentById ---

    @Test
    void test_returns_student_when_id_exists() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertThat(result).isEqualTo(student);
        verify(studentRepository).findById(1L);
    }

    @Test
    void test_throws_exception_when_getting_unknown_student_by_id() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Student not found with id: 99");
    }

    // --- updateStudent ---

    @Test
    void test_updates_student_fields_and_saves() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.updateStudent(1L, "Emma", "Dubois", "MATHS");

        assertThat(student.getFirstName()).isEqualTo("Emma");
        assertThat(student.getLastName()).isEqualTo("Dubois");
        assertThat(student.getSection()).isEqualTo("MATHS");
        verify(studentRepository).save(student);
    }

    @Test
    void test_throws_exception_when_updating_unknown_student() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStudent(99L, "Emma", "Dubois", "MATHS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Student not found with id: 99");

        verify(studentRepository, never()).save(any());
    }
}