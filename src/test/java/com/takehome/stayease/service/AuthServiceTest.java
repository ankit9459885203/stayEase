package com.takehome.stayease.service;

import com.takehome.stayease.dto.UserRegisterRequestDto;
import com.takehome.stayease.dto.AuthResponseDto;
import com.takehome.stayease.entity.Role;
import com.takehome.stayease.entity.User;
import com.takehome.stayease.repository.UserRepository;
import com.takehome.stayease.security.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtTokenUtil jwtTokenUtil = mock(JwtTokenUtil.class);

    private final AuthService authService = new AuthService(userRepository, passwordEncoder, jwtTokenUtil);

    @Test
    public void testRegister_Successfully() {
        UserRegisterRequestDto dto = new UserRegisterRequestDto(
                "test@example.com", "Password1!", "John", "Doe", "CUSTOMER"
        );

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1!")).thenReturn("encodedPassword");
        when(jwtTokenUtil.generateToken(any(User.class))).thenReturn("mocked-jwt");

        AuthResponseDto response = authService.register(dto);

        assertEquals("mocked-jwt", response.getToken());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testRegister_FailsWithExistingEmail() {
        UserRegisterRequestDto dto = new UserRegisterRequestDto(
                "existing@example.com", "Password1!", "Jane", "Doe", "CUSTOMER"
        );

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register(dto));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
