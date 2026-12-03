package com.openclassrooms.etudiant.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.openclassrooms.etudiant.dto.RegisterDTO;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.mapper.UserDtoMapper;
import com.openclassrooms.etudiant.mapper.UserDtoMapperImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserDtoMapperTest {

    private UserDtoMapper userDtoMapper;

    @BeforeEach
    void setUp() {
        userDtoMapper = new UserDtoMapperImpl();
    }

    @Test
    void test_to_entity_maps_fields_and_ignores_managed_fields() {
        RegisterDTO dto = new RegisterDTO();
        dto.setLogin("alice");
        dto.setPassword("secret");

        User entity = userDtoMapper.toEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getLogin()).isEqualTo("alice");
        assertThat(entity.getPassword()).isEqualTo("secret");

        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreated_at()).isNull();
        assertThat(entity.getUpdated_at()).isNull();
    }

    @Test
    void test_to_entity_returns_null_when_dto_is_null() {
        User entity = userDtoMapper.toEntity(null);

        assertThat(entity).isNull();
    }
}