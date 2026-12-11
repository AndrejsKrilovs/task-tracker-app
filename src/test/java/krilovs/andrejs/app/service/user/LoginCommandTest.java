package krilovs.andrejs.app.service.user;

import java.time.Instant;
import java.util.Optional;

import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.mapper.exception.TooManyAttemptsException;
import krilovs.andrejs.app.mapper.exception.UserAuthenticationException;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.TokenService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoginCommandTest {

  @InjectMocks
  LoginCommand loginCommand;

  @Mock
  UserRepository userRepository;

  @Mock
  PasswordService passwordService;

  @Mock
  TokenService tokenService;

  @Spy
  LoginAttemptLimiter limiter = new LoginAttemptLimiter();

  User user;

  UserLoginRequest request;

  @BeforeEach
  void setUp() {
    request = new UserLoginRequest("username", "password");
    user = new User();
    user.setUsername("username");
    user.setPassword("hashed");
  }

  @Test
  void shouldReturnTokenForValidCredentials() {
    Mockito.when(userRepository.findByUsername("username")).thenReturn(Optional.of(user));
    Mockito.when(passwordService.verifyPassword("password", "hashed")).thenReturn(true);
    Mockito.when(tokenService.generateAuthToken(user)).thenReturn("token");

    Assertions.assertEquals("token", loginCommand.execute(request));
  }

  @Test
  void shouldRejectWrongPassword() {
    Mockito.when(userRepository.findByUsername("username")).thenReturn(Optional.of(user));
    Mockito.when(passwordService.verifyPassword("password", "hashed")).thenReturn(false);

    Assertions.assertThrows(UserAuthenticationException.class, () -> loginCommand.execute(request));
    Mockito.verifyNoInteractions(tokenService);
  }

  @Test
  void shouldRejectUserBlockedByFailedAttempts() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
      limiter.recordFailure("username", Instant.now());
    }

    Assertions.assertThrows(TooManyAttemptsException.class, () -> loginCommand.execute(request));
    Mockito.verifyNoInteractions(userRepository);
  }
}
