package com.openclassrooms.etudiant.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.openclassrooms.etudiant.dto.StudentDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.mapper.StudentDtoMapperImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentDtoMapperTest {

    private StudentDtoMapper studentDtoMapper;

    @BeforeEach
    void setUp() {
        studentDtoMapper = new StudentDtoMapperImpl();
    }

    @Test
    void test_to_entity_maps_fields_and_ignores_managed_fields() {
        StudentDTO dto = new StudentDTO("Lucas", "Martin", "INFO");

        Student entity = studentDtoMapper.toEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getFirstName()).isEqualTo("Lucas");
        assertThat(entity.getLastName()).isEqualTo("Martin");
        assertThat(entity.getSection()).isEqualTo("INFO");

        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreated_at()).isNull();
        assertThat(entity.getUpdated_at()).isNull();
        assertThat(entity.getFirstVisit()).isNull();
    }

    @Test
    void test_to_entity_returns_null_when_dto_is_null() {
        Student entity = studentDtoMapper.toEntity(null);

        assertThat(entity).isNull();
    }
}