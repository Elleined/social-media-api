package com.elleined.socialmediaapi.controller.user;

import com.elleined.socialmediaapi.config.ApplicationConfiguration;
import com.elleined.socialmediaapi.config.SecurityConfiguration;
import com.elleined.socialmediaapi.jwt.JWTFilter;
import com.elleined.socialmediaapi.jwt.JWTService;
import com.elleined.socialmediaapi.mapper.user.UserMapper;
import com.elleined.socialmediaapi.model.user.User;
import com.elleined.socialmediaapi.repository.user.UserRepository;
import com.elleined.socialmediaapi.service.block.BlockService;
import com.elleined.socialmediaapi.service.user.UserServiceImpl;
import com.elleined.socialmediaapi.validator.EmailValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = LoginController.class)
@Import({
        SecurityConfiguration.class,
        ApplicationConfiguration.class,
        JWTFilter.class,
        JWTService.class,
        UserServiceImpl.class
})
@TestPropertySource(properties = {
        "application.security.jwt.secret=dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdW5pdC10ZXN0cy0zMi1ieXRlcyE=",
        "application.security.jwt.expiration=3600000",
        "application.security.jwt.refresh-token.expiration=7200000"
})
class LoginFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private BlockService blockService;

    @MockitoBean
    private EmailValidator emailValidator;

    @MockitoBean
    private PlatformTransactionManager transactionManager;

    @Test
    void loginFlow_validCredentials_returnsOkWithValidJwt() throws Exception {
        // Arrange
        String email = "alice@example.com";
        String rawPassword = "strong-password";
        User user = User.builder()
                .id(1)
                .name("Alice")
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .UUID("uuid-alice")
                .build();
        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.of(user));

        // Act
        MvcResult result = mockMvc.perform(
                post("/login")
                        .param("email", email)
                        .param("password", rawPassword)
        ).andExpect(status().isOk()).andReturn();

        // Assert
        String token = result.getResponse().getContentAsString();
        assertThat(token).isNotBlank();
        assertThat(jwtService.getEmail("Bearer " + token)).isEqualTo(email);
    }

    @Test
    void loginFlow_wrongPassword_rejectsAuthentication() throws Exception {
        // Arrange
        String email = "alice@example.com";
        User user = User.builder()
                .id(1)
                .name("Alice")
                .email(email)
                .password(passwordEncoder.encode("correct-password"))
                .UUID("uuid-alice")
                .build();
        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.of(user));

        // Act
        var resultActions = mockMvc.perform(
                post("/login")
                        .param("email", email)
                        .param("password", "wrong-password")
        );

        // Assert
        resultActions.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
