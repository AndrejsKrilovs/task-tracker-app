package krilovs.andrejs.app.service.user;

import java.time.Instant;
import krilovs.andrejs.app.repository.RevokedTokenRepository;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LogoutCommandTest {
  @InjectMocks LogoutCommand logoutCommand;

  @Mock RevokedTokenRepository revokedTokenRepository;

  @Mock JsonWebToken jwt;

  @Test
  void shouldRevokeTokenUntilItsExpiration() {
    Mockito.when(jwt.getTokenID()).thenReturn("jti-1");
    Mockito.when(jwt.getExpirationTime()).thenReturn(1000L);

    logoutCommand.execute(jwt);
    Mockito.verify(revokedTokenRepository).revoke("jti-1", Instant.ofEpochSecond(1000L));
  }
}
