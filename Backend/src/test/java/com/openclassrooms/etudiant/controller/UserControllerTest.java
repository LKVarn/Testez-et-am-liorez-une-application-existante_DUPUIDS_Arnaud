package com.openclassrooms.etudiant.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.etudiant.dto.LoginRequestDTO;
import com.openclassrooms.etudiant.dto.RegisterDTO;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.mapper.UserDtoMapper;
import com.openclassrooms.etudiant.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserDtoMapper userDtoMapper;

    private UserController userController;

    @BeforeEach
    void setUp() {
        userController = new UserController(userService, userDtoMapper);
    }

    @Test
    void test_register_maps_dto_calls_service_and_returns_201_created() {
        RegisterDTO registerDTO = new RegisterDTO();
        User mappedUser = new User();
        when(userDtoMapper.toEntity(registerDTO)).thenReturn(mappedUser);

        ResponseEntity<?> response = userController.register(registerDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        verify(userDtoMapper).toEntity(registerDTO);
        verify(userService).register(mappedUser);
    }

    @Test
    void test_login_authenticates_user_and_returns_200_ok_with_jwt_token() {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO();
        loginRequestDTO.setLogin("alice");
        loginRequestDTO.setPassword("secret");

        String expectedToken = "jwt-token-exemple";
        when(userService.login("alice", "secret")).thenReturn(expectedToken);

        ResponseEntity<?> response = userController.login(loginRequestDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expectedToken);
        verify(userService).login("alice", "secret");
    }
}