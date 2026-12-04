package com.openclassrooms.etudiant.entities;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VisiteTest {

    private Student student;
    private Date dateIn;
    private Date dateOut;
    private Visite visite;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setFirstName("Lucas");
        student.setLastName("Martin");
        student.setSection("INFO");

        dateIn = new Date(1700000000000L);
        dateOut = new Date(1700003600000L);
        visite = new Visite(10L, student, dateIn, dateOut);
    }

    @Test
    void test_all_args_constructor_and_getters() {
        assertThat(visite.getId()).isEqualTo(10L);
        assertThat(visite.getStudent()).isEqualTo(student);
        assertThat(visite.getIn()).isEqualTo(dateIn);
        assertThat(visite.getOut()).isEqualTo(dateOut);
    }

    @Test
    void test_no_args_constructor_and_setters() {
        Visite emptyVisite = new Visite();
        emptyVisite.setId(20L);
        emptyVisite.setStudent(student);
        emptyVisite.setIn(dateIn);
        emptyVisite.setOut(null);

        assertThat(emptyVisite.getId()).isEqualTo(20L);
        assertThat(emptyVisite.getStudent()).isEqualTo(student);
        assertThat(emptyVisite.getIn()).isEqualTo(dateIn);
        assertThat(emptyVisite.getOut()).isNull();
    }

    @Test
    void test_equals_hash_code_and_to_string() {
        Visite sameVisite = new Visite(10L, student, dateIn, dateOut);
        Visite otherVisite = new Visite(20L, student, dateIn, null);

        assertThat(visite).isEqualTo(sameVisite);
        assertThat(visite.hashCode()).isEqualTo(sameVisite.hashCode());
        assertThat(visite).isNotEqualTo(otherVisite);
        assertThat(visite.toString()).contains("10", "Lucas");
    }
}