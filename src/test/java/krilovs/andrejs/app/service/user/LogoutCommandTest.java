package krilovs.andrejs.app.service.user;

import java.time.Instant;

import org.eclipse.microprofile.jwt.JsonWebToken;

import krilovs.andrejs.app.repository.RevokedTokenRepository;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LogoutCommandTest {

  @InjectMocks
  LogoutCommand logoutCommand;

  @Mock
  RevokedTokenRepository revokedTokenRepository;

  @Mock
  UserRepository userRepository;

  @Mock
  JsonWebToken jwt;

  @Test
  void shouldRevokeTokenUntilItsExpirationAndTouchUser() {
    Mockito.when(jwt.getName()).thenReturn("username");
    Mockito.when(jwt.getTokenID()).thenReturn("jti-1");
    Mockito.when(jwt.getExpirationTime()).thenReturn(1000L);

    logoutCommand.execute(jwt);
    Mockito.verify(revokedTokenRepository).revoke("jti-1", Instant.ofEpochSecond(1000L));
    Mockito.verify(userRepository).touchUpdatedAt("username");
  }
}
