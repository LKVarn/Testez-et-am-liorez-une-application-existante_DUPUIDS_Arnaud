package com.openclassrooms.etudiant.entities;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UserTest {
	private static Validator validator;
    private User user;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 4, 8, 30);
        user = new User(1L, "Alice", "Dupont", "alice", "motDePasse", now, now);
    }

    @Test
    void test_getters_setters_and_user_details_methods() {
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getFirstName()).isEqualTo("Alice");
        assertThat(user.getLastName()).isEqualTo("Dupont");
        assertThat(user.getLogin()).isEqualTo("alice");
        assertThat(user.getPassword()).isEqualTo("motDePasse");
        assertThat(user.getUsername()).isEqualTo("alice");
        assertThat(user.getAuthorities()).isEmpty();
        assertThat(user.isAccountNonExpired()).isTrue();
        assertThat(user.isAccountNonLocked()).isTrue();
        assertThat(user.isCredentialsNonExpired()).isTrue();
        assertThat(user.isEnabled()).isTrue();

        user.setLogin("alice2");
        assertThat(user.getUsername()).isEqualTo("alice2");
    }

    @Test
    void test_no_args_constructor_and_setters() {
        User emptyUser = new User();
        emptyUser.setFirstName("Bob");
        emptyUser.setLastName("Martin");
        emptyUser.setLogin("bob");
        emptyUser.setPassword("secret");

        assertThat(emptyUser.getId()).isNull();
        assertThat(emptyUser.getFirstName()).isEqualTo("Bob");
        assertThat(emptyUser.getUsername()).isEqualTo("bob");
    }

    @Test
    void test_validation_passes_when_all_required_fields_are_valid() {
        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertThat(violations).isEmpty();
    }

    @Test
    void test_validation_fails_when_not_blank_fields_are_blank() {
        User invalidUser = new User();
        invalidUser.setFirstName(" ");
        invalidUser.setLastName("");
        invalidUser.setLogin(null);
        invalidUser.setPassword("   ");

        Set<ConstraintViolation<User>> violations = validator.validate(invalidUser);

        assertThat(violations).hasSize(4);
    }
}
