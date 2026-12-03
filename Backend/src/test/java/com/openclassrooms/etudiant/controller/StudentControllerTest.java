package com.openclassrooms.etudiant.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.etudiant.dto.StudentDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.service.StudentService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    @Mock
    private StudentDtoMapper studentDtoMapper;

    private StudentController studentController;
    private Student student;
    private StudentDTO studentDTO;

    @BeforeEach
    void setUp() {
        studentController = new StudentController(studentService, studentDtoMapper);

        student = new Student();
        student.setId(1L);
        student.setFirstName("Lucas");
        student.setLastName("Martin");
        student.setSection("INFO");

        studentDTO = new StudentDTO("Lucas", "Martin", "INFO");
    }

    @Test
    void test_register_returns_201_created() {
        when(studentDtoMapper.toEntity(studentDTO)).thenReturn(student);

        ResponseEntity<?> response = studentController.register(studentDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        verify(studentDtoMapper).toEntity(studentDTO);
        verify(studentService).createStudent(student);
    }

    @Test
    void test_get_all_students_returns_200_ok() {
        when(studentService.getAllStudent()).thenReturn(List.of(student));

        ResponseEntity<?> response = studentController.getAllStudent();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of(student));
        verify(studentService).getAllStudent();
    }

    @Test
    void test_get_student_by_id_returns_200_ok() {
        when(studentService.getStudentById(1L)).thenReturn(student);

        ResponseEntity<Student> response = studentController.getStudentById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(student);
        verify(studentService).getStudentById(1L);
    }

    @Test
    void test_update_student_returns_204_no_content() {
        ResponseEntity<Void> response = studentController.updateStudent(1L, studentDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(studentService).updateStudent(1L, "Lucas", "Martin", "INFO");
    }

    @Test
    void test_delete_student_returns_204_no_content() {
        ResponseEntity<Void> response = studentController.deleteStudent(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(studentService).deleteStudent(1L);
    }
}