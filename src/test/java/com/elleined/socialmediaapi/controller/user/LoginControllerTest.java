package com.elleined.socialmediaapi.controller.user;

import com.elleined.socialmediaapi.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private LoginController loginController;

    @Test
    void login_validRequest_delegatesToUserServiceAndReturnsToken() {
        // Arrange
        String email = "alice@example.com";
        String password = "secret-password";
        String expectedToken = "signed.jwt.token";
        when(userService.login(anyString(), anyString())).thenReturn(expectedToken);

        // Act
        String actualToken = loginController.login(email, password);

        // Assert
        assertThat(actualToken).isEqualTo(expectedToken);
        verify(userService).login(eq(email), eq(password));
    }

    @Test
    void login_invalidCredentials_propagatesBadCredentialsException() {
        // Arrange
        String email = "alice@example.com";
        String password = "wrong-password";
        when(userService.login(anyString(), anyString()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act
        Throwable thrown = catchThrowable(() -> loginController.login(email, password));

        // Assert
        assertThat(thrown).isInstanceOf(BadCredentialsException.class);
        verify(userService).login(eq(email), eq(password));
    }
}
