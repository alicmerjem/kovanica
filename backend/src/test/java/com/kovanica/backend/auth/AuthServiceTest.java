package com.kovanica.backend.auth;

import com.kovanica.backend.auth.dto.AuthResponse;
import com.kovanica.backend.auth.dto.LoginRequest;
import com.kovanica.backend.auth.dto.RegisterRequest;
import com.kovanica.backend.user.Role;
import com.kovanica.backend.user.User;
import com.kovanica.backend.user.UserRepository;
import com.kovanica.backend.user.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    TokenService tokenService;

    @InjectMocks
    AuthService authService;

    @Test
    void register_savesUserWithHashedPasswordAndNormalizedEmail() {
        RegisterRequest request = new RegisterRequest("  Adela@Kovanica.BA ", "supersecret123", "Adela", "Test");
        when(userRepository.existsByEmail("adela@kovanica.ba")).thenReturn(false);
        when(passwordEncoder.encode("supersecret123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getEmail()).isEqualTo("adela@kovanica.ba");
        assertThat(saved.getPasswordHash()).isEqualTo("hashed-password");
        assertThat(saved.getRole()).isEqualTo(Role.USER);
        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void register_throwsWhenEmailIsTaken() {
        RegisterRequest request = new RegisterRequest("adela@kovanica.ba", "supersecret123", "Adela", "Test");
        when(userRepository.existsByEmail("adela@kovanica.ba")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyTakenException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsTokenWhenPasswordMatches() {
        User user = existingUser();
        AuthResponse expected = new AuthResponse("token", "Bearer", 3600);
        when(userRepository.findByEmail("adela@kovanica.ba")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("supersecret123", "hashed-password")).thenReturn(true);
        when(tokenService.issueToken(user)).thenReturn(expected);

        AuthResponse response = authService.login(new LoginRequest("adela@kovanica.ba", "supersecret123"));

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void login_throwsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("nobody@kovanica.com")).thenReturn(Optional.empty());


        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@kovanica.com", "whatever123")))
                .isInstanceOf(InvalidCredentialsException.class);


        verifyNoInteractions(tokenService);
    }

    @Test
    void login_throwsWhenPasswordIsWrong() {
        User user = existingUser();
        when(userRepository.findByEmail("adela@kovanica.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("adela@kovanica.com", "wrong-password")))
                .isInstanceOf(InvalidCredentialsException.class);

        verifyNoInteractions(tokenService);
    }

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("adela@kovanica.ba");
        user.setPasswordHash("hashed-password");
        user.setFirstName("Adela");
        user.setLastName("Test");
        return user;
    }
}
