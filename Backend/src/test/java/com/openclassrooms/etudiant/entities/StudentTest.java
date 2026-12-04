package com.openclassrooms.etudiant.entities;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentTest {

    private Date firstVisit;
    private LocalDateTime timestamp;
    private Student student;

    @BeforeEach
    void setUp() {
        firstVisit = new Date(1700000000000L);
        timestamp = LocalDateTime.of(2026, 12, 4, 8, 50);
        student = new Student(1L, "Lucas", "Martin", "INFO", firstVisit, timestamp, timestamp);
    }

    @Test
    void test_all_args_constructor_and_getters() {
        assertThat(student.getId()).isEqualTo(1L);
        assertThat(student.getFirstName()).isEqualTo("Lucas");
        assertThat(student.getLastName()).isEqualTo("Martin");
        assertThat(student.getSection()).isEqualTo("INFO");
        assertThat(student.getFirstVisit()).isEqualTo(firstVisit);
        assertThat(student.getCreated_at()).isEqualTo(timestamp);
        assertThat(student.getUpdated_at()).isEqualTo(timestamp);
    }

    @Test
    void test_no_args_constructor_and_setters() {
        Student emptyStudent = new Student();
        emptyStudent.setId(2L);
        emptyStudent.setFirstName("Emma");
        emptyStudent.setLastName("Dubois");
        emptyStudent.setSection("MATHS");
        emptyStudent.setFirstVisit(firstVisit);
        emptyStudent.setCreated_at(timestamp);
        emptyStudent.setUpdated_at(timestamp);

        assertThat(emptyStudent.getId()).isEqualTo(2L);
        assertThat(emptyStudent.getFirstName()).isEqualTo("Emma");
        assertThat(emptyStudent.getLastName()).isEqualTo("Dubois");
        assertThat(emptyStudent.getSection()).isEqualTo("MATHS");
        assertThat(emptyStudent.getFirstVisit()).isEqualTo(firstVisit);
        assertThat(emptyStudent.getCreated_at()).isEqualTo(timestamp);
        assertThat(emptyStudent.getUpdated_at()).isEqualTo(timestamp);
    }

    @Test
    void test_equals_hash_code_and_to_string() {
        Student sameStudent = new Student(1L, "Lucas", "Martin", "INFO", firstVisit, timestamp, timestamp);
        Student otherStudent = new Student(2L, "Emma", "Dubois", "MATHS", firstVisit, timestamp, timestamp);

        assertThat(student).isEqualTo(sameStudent);
        assertThat(student.hashCode()).isEqualTo(sameStudent.hashCode());
        assertThat(student).isNotEqualTo(otherStudent);
        assertThat(student.toString()).contains("Lucas", "Martin", "INFO");
    }
}