package com.elleined.socialmediaapi.service.user;

import com.elleined.socialmediaapi.exception.resource.ResourceNotFoundException;
import com.elleined.socialmediaapi.jwt.JWTService;
import com.elleined.socialmediaapi.mapper.user.UserMapper;
import com.elleined.socialmediaapi.model.user.User;
import com.elleined.socialmediaapi.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void login_validCredentials_returnsJwtToken() {
        // Arrange
        String email = "alice@example.com";
        String password = "secret-password";
        String expectedToken = "jwt-token";
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(anyString())).thenReturn(expectedToken);

        // Act
        String actualToken = userService.login(email, password);

        // Assert
        assertThat(actualToken).isEqualTo(expectedToken);
        verify(authenticationManager).authenticate(argThat(auth ->
                email.equals(auth.getPrincipal()) && password.equals(auth.getCredentials())));
        verify(jwtService).generateToken(eq(email));
    }

    @Test
    void login_unauthenticatedResult_throwsUsernameNotFoundException() {
        // Arrange
        String email = "alice@example.com";
        String password = "wrong-password";
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Act
        Throwable thrown = catchThrowable(() -> userService.login(email, password));

        // Assert
        assertThat(thrown).isInstanceOf(UsernameNotFoundException.class);
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void register_validUserData_encodesPasswordAndSavesUser() {
        // Arrange
        String name = "Alice";
        String email = "alice@example.com";
        String rawPassword = "plain-password";
        String hashedPassword = "hashed-password";
        String picture = "https://example.com/alice.png";
        User mappedUser = User.builder()
                .id(1)
                .name(name)
                .email(email)
                .password(hashedPassword)
                .picture(picture)
                .UUID("uuid-1")
                .build();
        when(passwordEncoder.encode(anyString())).thenReturn(hashedPassword);
        when(userMapper.toEntity(anyString(), anyString(), anyString(), anyString())).thenReturn(mappedUser);
        when(userRepository.save(any(User.class))).thenReturn(mappedUser);

        // Act
        User saved = userService.register(name, email, rawPassword, picture);

        // Assert
        assertThat(saved).isSameAs(mappedUser);
        verify(passwordEncoder).encode(eq(rawPassword));
        verify(userMapper).toEntity(eq(name), eq(email), eq(hashedPassword), eq(picture));
        verify(userRepository).save(eq(mappedUser));
    }

    @Test
    void getByJWT_existingUser_returnsUser() {
        // Arrange
        String jwt = "Bearer valid.jwt.token";
        String email = "alice@example.com";
        User user = User.builder().id(1).email(email).name("Alice").UUID("uuid-1").build();
        when(jwtService.getEmail(anyString())).thenReturn(email);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        // Act
        User actual = userService.getByJWT(jwt);

        // Assert
        assertThat(actual).isSameAs(user);
        verify(jwtService).getEmail(eq(jwt));
        verify(userRepository).findByEmail(eq(email));
    }

    @Test
    void getByJWT_missingUser_throwsResourceNotFoundException() {
        // Arrange
        String jwt = "Bearer missing.jwt.token";
        String email = "missing@example.com";
        when(jwtService.getEmail(anyString())).thenReturn(email);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> userService.getByJWT(jwt));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(email);
    }

    @Test
    void getById_existingId_returnsUser() {
        // Arrange
        User user = User.builder().id(42).email("bob@example.com").name("Bob").UUID("uuid-42").build();
        when(userRepository.findById(eq(42))).thenReturn(Optional.of(user));

        // Act
        User actual = userService.getById(42);

        // Assert
        assertThat(actual).isSameAs(user);
    }

    @Test
    void getById_missingId_throwsResourceNotFoundException() {
        // Arrange
        when(userRepository.findById(eq(99))).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> userService.getById(99));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void isEmailAlreadyExists_matchingEmailDifferentCase_returnsTrue() {
        // Arrange
        when(userRepository.existsByEmailIgnoreCase(eq("alice@example.com"))).thenReturn(true);

        // Act
        boolean exists = userService.isEmailAlreadyExists("alice@example.com");

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void isEmailAlreadyExists_noMatchingEmail_returnsFalse() {
        // Arrange
        when(userRepository.existsByEmailIgnoreCase(eq("other@example.com"))).thenReturn(false);

        // Act
        boolean exists = userService.isEmailAlreadyExists("other@example.com");

        // Assert
        assertThat(exists).isFalse();
    }

    @Test
    void getAllById_multipleIds_returnsDistinctSet() {
        // Arrange
        User u1 = User.builder().id(1).email("a@example.com").name("A").UUID("u1").build();
        User u2 = User.builder().id(2).email("b@example.com").name("B").UUID("u2").build();
        Set<Integer> ids = Set.of(1, 2);
        when(userRepository.findAllById(eq(ids))).thenReturn(List.of(u1, u2));

        // Act
        Set<User> result = userService.getAllById(ids);

        // Assert
        assertThat(result).containsExactlyInAnyOrder(u1, u2);
    }
}
