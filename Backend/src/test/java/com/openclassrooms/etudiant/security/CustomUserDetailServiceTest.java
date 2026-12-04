package com.openclassrooms.etudiant.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.etudiant.configuration.security.CustomUserDetailService;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailServiceTest {

	
	@Mock
    private UserRepository userRepository;

    private CustomUserDetailService customUserDetailService;
    private User user;

    @BeforeEach
    void setUp() {
        customUserDetailService = new CustomUserDetailService(userRepository);

        user = new User();
        user.setId(1L);
        user.setLogin("alice");
        user.setPassword("$2a$10$hashedPassword");
    }

    @Test
    void test_load_user_by_username_returns_user_details_when_login_exists() {
        when(userRepository.findByLogin("alice")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailService.loadUserByUsername("alice");

        assertThat(result).isSameAs(user);
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getPassword()).isEqualTo("$2a$10$hashedPassword");
        verify(userRepository).findByLogin("alice");
    }

    @Test
    void test_load_user_by_username_throws_username_not_found_exception_when_login_does_not_exist() {
        when(userRepository.findByLogin("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customUserDetailService.loadUserByUsername("unknown"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User Not Found with username: unknown");

        verify(userRepository).findByLogin("unknown");
    }
}
